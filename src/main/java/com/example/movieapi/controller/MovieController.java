// src/main/java/com/example/movieapi/controller/MovieController.java
package com.example.movieapi.controller;

import com.example.movieapi.dto.CommentDTO;
import com.example.movieapi.dto.MovieDetailDTO;
import com.example.movieapi.dto.RatingDTO;
import com.example.movieapi.entity.Comment;
import com.example.movieapi.entity.Movie;
import com.example.movieapi.entity.Rating;
import com.example.movieapi.repository.CommentRepository;
import com.example.movieapi.repository.MovieRepository;
import com.example.movieapi.repository.RatingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/movies")
public class MovieController {
    @Autowired MovieRepository movieRepo;
    @Autowired RatingRepository ratingRepo;
    @Autowired CommentRepository commentRepo;

    @GetMapping
    public Map<String, Object> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String search,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) String releaseDate,
            @RequestParam(required = false) String director,
            @RequestParam(defaultValue = "title") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection) {

        Sort sort = Sort.by(sortDirection.equals("desc") ? Sort.Direction.DESC : Sort.Direction.ASC, sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Movie> moviePage = movieRepo.findAll((root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            // 通用搜索条件
            if (!search.isEmpty()) {
                predicates.add(criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("title")), "%" + search.toLowerCase() + "%"),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("description")), "%" + search.toLowerCase() + "%")
                ));
            }
            
            // 类型筛选
            if (genre != null && !genre.isEmpty()) {
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("genre")), "%" + genre.toLowerCase() + "%"));
            }
            
            // 上映年份筛选
            if (releaseDate != null && !releaseDate.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("releaseDate"), releaseDate));
            }
            
            // 导演筛选
            if (director != null && !director.isEmpty()) {
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("director")), "%" + director.toLowerCase() + "%"));
            }
            
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        }, pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("items", moviePage.getContent());
        response.put("total", moviePage.getTotalElements());
        response.put("currentPage", moviePage.getNumber());
        response.put("totalPages", moviePage.getTotalPages());
        response.put("size", moviePage.getSize());

        return response;
    }
    
    // 添加搜索建议接口
    @GetMapping("/suggest")
    public List<Map<String, Object>> getSuggestions(@RequestParam String keyword) {
        List<Movie> movies = movieRepo.findByTitleContainingIgnoreCase(keyword, PageRequest.of(0, 10)).getContent();
        return movies.stream().map(movie -> {
            Map<String, Object> suggestion = new HashMap<>();
            suggestion.put("id", movie.getId());
            suggestion.put("title", movie.getTitle());
            return suggestion;
        }).collect(Collectors.toList());
    }
    
    // 获取所有唯一类型
    @GetMapping("/genres")
    public List<String> getAllGenres() {
        return movieRepo.findAllGenres();
    }
    
    // 获取所有唯一导演
    @GetMapping("/directors")
    public List<String> getAllDirectors() {
        return movieRepo.findAllDirectors();
    }
    
    // 获取所有唯一年份
    @GetMapping("/years")
    public List<String> getAllYears() {
        return movieRepo.findAllYears();
    }
    
    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> createMovie(@RequestBody Movie movie) {
        try {
            Movie savedMovie = movieRepo.save(movie);
            return new ResponseEntity<>(savedMovie, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(Map.of("error", "创建电影失败: " + e.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getMovieById(@PathVariable Long id) {
        Optional<Movie> movie = movieRepo.findById(id);
        if (movie.isPresent()) {
            Movie movieEntity = movie.get();
            
            // 创建MovieDetailDTO对象
            MovieDetailDTO movieDetail = new MovieDetailDTO();
            movieDetail.setId(movieEntity.getId());
            movieDetail.setTitle(movieEntity.getTitle());
            movieDetail.setDescription(movieEntity.getDescription());
            movieDetail.setReleaseDate(movieEntity.getReleaseDate());
            movieDetail.setPosterUrl(movieEntity.getPosterUrl());
            movieDetail.setGenre(movieEntity.getGenre());
            movieDetail.setDirector(movieEntity.getDirector());
            movieDetail.setDuration(movieEntity.getDuration());
            
            // 获取评分和评论并转换为DTO
            List<Rating> ratings = ratingRepo.findByMovieId(id);
            List<Comment> comments = commentRepo.findByMovieId(id);
            
            List<RatingDTO> ratingDTOs = ratings.stream().map(rating -> {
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
            
            List<CommentDTO> commentDTOs = comments.stream().map(comment -> {
                CommentDTO dto = new CommentDTO();
                dto.setId(comment.getId());
                dto.setContent(comment.getContent());
                dto.setCreatedAt(comment.getCreatedAt());
                dto.setLikeCount(comment.getLikeCount());
                
                if (comment.getUser() != null) {
                    CommentDTO.UserDTO userDTO = new CommentDTO.UserDTO();
                    userDTO.setId(comment.getUser().getId());
                    userDTO.setUsername(comment.getUser().getUsername());
                    dto.setUser(userDTO);
                }
                
                return dto;
            }).collect(Collectors.toList());
            
            movieDetail.setRatings(ratingDTOs);
            movieDetail.setComments(commentDTOs);
            
            return new ResponseEntity<>(movieDetail, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(Map.of("error", "电影未找到"), HttpStatus.NOT_FOUND);
        }
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> updateMovie(@PathVariable Long id, @RequestBody Movie movieDetails) {
        Optional<Movie> optionalMovie = movieRepo.findById(id);
        
        if (optionalMovie.isPresent()) {
            Movie movie = optionalMovie.get();
            movie.setTitle(movieDetails.getTitle());
            movie.setDescription(movieDetails.getDescription());
            movie.setReleaseDate(movieDetails.getReleaseDate());
            movie.setPosterUrl(movieDetails.getPosterUrl());
            movie.setGenre(movieDetails.getGenre());
            movie.setDirector(movieDetails.getDirector());
            if (movieDetails.getDuration() != null) {
                movie.setDuration(movieDetails.getDuration());
            }
            
            try {
                Movie updatedMovie = movieRepo.save(movie);
                return new ResponseEntity<>(updatedMovie, HttpStatus.OK);
            } catch (Exception e) {
                return new ResponseEntity<>(Map.of("error", "更新电影失败: " + e.getMessage()), HttpStatus.BAD_REQUEST);
            }
        } else {
            return new ResponseEntity<>(Map.of("error", "电影未找到"), HttpStatus.NOT_FOUND);
        }
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> deleteMovie(@PathVariable Long id) {
        try {
            if (movieRepo.existsById(id)) {
                movieRepo.deleteById(id);
                return new ResponseEntity<>(Map.of("message", "电影删除成功"), HttpStatus.NO_CONTENT);
            } else {
                return new ResponseEntity<>(Map.of("error", "电影未找到"), HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>(Map.of("error", "删除电影失败: " + e.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}