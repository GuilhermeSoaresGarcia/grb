package com.gamesreview.grb.repository;

import com.gamesreview.grb.entity.Genre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GenreRepository extends JpaRepository<Genre, Long> {
    Optional<Genre> findBySlug(String slug);
    boolean existsBySlug(String slug);
    boolean existsByName(String name);
}
