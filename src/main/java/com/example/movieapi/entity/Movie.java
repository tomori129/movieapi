package com.example.movieapi.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
public class Movie {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String description;
    private String releaseDate;
    private String posterUrl;
    private String genre;
    private String director;
    private Integer duration;
}

