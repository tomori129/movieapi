package com.example.movieapi.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CommentDTO {
    private Long id;
    private String content;
    private LocalDateTime createdAt;
    private int likeCount;
    private UserDTO user;

    @Data
    public static class UserDTO {
        private Long id;
        private String username;
    }
}