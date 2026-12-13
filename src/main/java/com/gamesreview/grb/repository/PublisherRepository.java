package com.gamesreview.grb.repository;

import com.gamesreview.grb.entity.Publisher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PublisherRepository extends JpaRepository<Publisher, Long> {
    Optional<Publisher> findBySlug(String slug);
    boolean existsBySlug(String slug);
    boolean existsByName(String name);
}
