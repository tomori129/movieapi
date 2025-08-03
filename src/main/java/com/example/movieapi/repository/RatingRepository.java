package com.example.movieapi.repository;

import com.example.movieapi.entity.Rating;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RatingRepository extends JpaRepository<Rating, Long> {
    List<Rating> findByMovieId(Long movieId);
    List<Rating> findByUserIdAndMovieId(Long userId, Long movieId);
}
