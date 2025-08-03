package com.example.movieapi.controller;

import com.example.movieapi.dto.RatingDTO;
import com.example.movieapi.entity.Rating;
import com.example.movieapi.entity.User;
import com.example.movieapi.repository.MovieRepository;
import com.example.movieapi.repository.RatingRepository;
import com.example.movieapi.repository.UserRepository;
import com.example.movieapi.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/ratings")
public class RatingController {
    @Autowired RatingRepository ratingRepo;
    @Autowired UserRepository userRepo;
    @Autowired MovieRepository movieRepo;

    @PostMapping
    public RatingDTO rateMovie(@RequestParam Long movieId, 
                               @RequestParam int score,
                               @AuthenticationPrincipal UserPrincipal userPrincipal) {
        // 从认证信息中获取用户ID
        Long userId = userPrincipal.getId();
        
        // 检查用户是否已经对这部电影进行了评分
        List<Rating> existingRatings = ratingRepo.findByUserIdAndMovieId(userId, movieId);
        Rating rating;
        
        if (!existingRatings.isEmpty()) {
            // 更新现有评分
            rating = existingRatings.get(0);
        } else {
            // 创建新评分
            rating = new Rating();
            rating.setUser(userRepo.findById(userId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "用户不存在，ID=" + userId)));
            rating.setMovie(movieRepo.findById(movieId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "电影不存在，ID=" + movieId)));
        }
        
        rating.setScore(score);
        Rating savedRating = ratingRepo.save(rating);
        
        // 转换为DTO
        RatingDTO responseRating = new RatingDTO();
        responseRating.setId(savedRating.getId());
        responseRating.setScore(savedRating.getScore());
        
        // 设置简化版的用户信息
        if (savedRating.getUser() != null) {
            RatingDTO.UserDTO userDTO = new RatingDTO.UserDTO();
            userDTO.setId(savedRating.getUser().getId());
            userDTO.setUsername(savedRating.getUser().getUsername());
            responseRating.setUser(userDTO);
        }
        
        return responseRating;
    }

    @GetMapping("/movie/{movieId}")
    public List<RatingDTO> getRatings(@PathVariable Long movieId) {
        List<Rating> ratings = ratingRepo.findByMovieId(movieId);
        
        return ratings.stream().map(rating -> {
            RatingDTO dto = new RatingDTO();
            dto.setId(rating.getId());
            dto.setScore(rating.getScore());
            
            if (rating.getUser() != null) {
                RatingDTO.UserDTO userDTO = new RatingDTO.UserDTO();
                userDTO.setId(rating.getUser().getId());
                userDTO.setUsername(rating.getUser().getUsername());
                dto.setUser(userDTO);
            }
            
            return dto;
        }).collect(Collectors.toList());
    }
    
    // 添加根据用户和电影ID查找评分的方法
    @GetMapping
    public List<RatingDTO> getUserRating(@RequestParam Long userId, @RequestParam Long movieId) {
        List<Rating> ratings = ratingRepo.findByUserIdAndMovieId(userId, movieId);
        
        return ratings.stream().map(rating -> {
            RatingDTO dto = new RatingDTO();
            dto.setId(rating.getId());
            dto.setScore(rating.getScore());
            
            if (rating.getUser() != null) {
                RatingDTO.UserDTO userDTO = new RatingDTO.UserDTO();
                userDTO.setId(rating.getUser().getId());
                userDTO.setUsername(rating.getUser().getUsername());
                dto.setUser(userDTO);
            }
            
            return dto;
        }).collect(Collectors.toList());
    }
}
