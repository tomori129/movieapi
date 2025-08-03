package com.example.movieapi.dto;

import lombok.Data;
import java.util.List;

@Data
public class MovieDetailDTO {
    private Long id;
    private String title;
    private String description;
    private String releaseDate;
    private String posterUrl;
    private String genre;
    private String director;
    private Integer duration;
    private List<RatingDTO> ratings;
    private List<CommentDTO> comments;
}
