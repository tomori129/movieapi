// src/main/java/com/example/movieapi/repository/MovieRepository.java
package com.example.movieapi.repository;

import com.example.movieapi.entity.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MovieRepository extends JpaRepository<Movie, Long> {
    Page<Movie> findByTitleContainingIgnoreCase(String title, Pageable pageable);
    
    @Query("SELECT DISTINCT m.genre FROM Movie m WHERE m.genre IS NOT NULL AND m.genre != ''")
    List<String> findAllGenres();
    
    @Query("SELECT DISTINCT m.director FROM Movie m WHERE m.director IS NOT NULL AND m.director != ''")
    List<String> findAllDirectors();
    
    @Query("SELECT DISTINCT m.releaseDate FROM Movie m WHERE m.releaseDate IS NOT NULL AND m.releaseDate != ''")
    List<String> findAllYears();
    
    Page<Movie> findAll(Specification<Movie> spec, Pageable pageable);
}