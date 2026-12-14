package com.gamesreview.grb.repository;

import com.gamesreview.grb.entity.PlayEnvironment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PlayEnvironmentRepository extends JpaRepository<PlayEnvironment, Long> {
    Optional<PlayEnvironment> findBySlug(String slug);
    boolean existsBySlug(String slug);
    boolean existsByName(String name);
}
