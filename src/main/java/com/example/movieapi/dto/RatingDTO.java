package com.example.movieapi.dto;

import lombok.Data;

@Data
public class RatingDTO {
    private Long id;
    private int score;
    private UserDTO user;

    @Data
    public static class UserDTO {
        private Long id;
        private String username;
    }
}