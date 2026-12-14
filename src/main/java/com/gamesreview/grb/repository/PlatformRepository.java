package com.gamesreview.grb.repository;

import com.gamesreview.grb.entity.Platform;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PlatformRepository extends JpaRepository<Platform, Long> {
    Optional<Platform> findBySlug(String slug);
    boolean existsBySlug(String slug);
    boolean existsByName(String name);
}
