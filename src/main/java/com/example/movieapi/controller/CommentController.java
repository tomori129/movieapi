package com.example.movieapi.controller;

import com.example.movieapi.dto.CommentDTO;
import com.example.movieapi.entity.Comment;
import com.example.movieapi.entity.User;
import com.example.movieapi.repository.CommentRepository;
import com.example.movieapi.repository.MovieRepository;
import com.example.movieapi.repository.UserRepository;
import com.example.movieapi.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/comments")
public class CommentController {
    @Autowired CommentRepository commentRepo;
    @Autowired UserRepository userRepo;
    @Autowired MovieRepository movieRepo;

    @PostMapping
    public CommentDTO comment(@RequestParam Long movieId, 
                              @RequestBody String content,
                              @AuthenticationPrincipal UserPrincipal userPrincipal) {
        // 从认证信息中获取用户ID
        Long userId = userPrincipal.getId();
        
        Comment c = new Comment();
        c.setUser(userRepo.findById(userId).orElseThrow());
        c.setMovie(movieRepo.findById(movieId).orElseThrow());
        c.setContent(content != null ? content.trim() : "");
        c.setCreatedAt(java.time.LocalDateTime.now());
        c.setLikeCount(0);
        
        Comment savedComment = commentRepo.save(c);
        
        // 转换为DTO
        CommentDTO responseComment = new CommentDTO();
        responseComment.setId(savedComment.getId());
        responseComment.setContent(savedComment.getContent());
        responseComment.setCreatedAt(savedComment.getCreatedAt());
        responseComment.setLikeCount(savedComment.getLikeCount());
        
        // 设置简化版的用户信息
        if (savedComment.getUser() != null) {
            CommentDTO.UserDTO userDTO = new CommentDTO.UserDTO();
            userDTO.setId(savedComment.getUser().getId());
            userDTO.setUsername(savedComment.getUser().getUsername());
            responseComment.setUser(userDTO);
        }
        
        return responseComment;
    }

    @GetMapping("/movie/{movieId}")
    public List<CommentDTO> getComments(@PathVariable Long movieId) {
        List<Comment> comments = commentRepo.findByMovieId(movieId);
        
        return comments.stream().map(comment -> {
            CommentDTO dto = new CommentDTO();
            dto.setId(comment.getId());
            dto.setContent(comment.getContent() != null ? comment.getContent() : "");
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
    }
    
    // 添加删除评论功能
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteComment(@PathVariable Long id, 
                                          @AuthenticationPrincipal UserPrincipal userPrincipal) {
        Long userId = userPrincipal.getId();
        Comment comment = commentRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("评论未找到"));
        
        // 检查评论是否属于当前用户
        if (!comment.getUser().getId().equals(userId)) {
            return ResponseEntity.status(403).body("无权限删除此评论");
        }
        
        commentRepo.deleteById(id);
        return ResponseEntity.ok().body("评论删除成功");
    }
}
