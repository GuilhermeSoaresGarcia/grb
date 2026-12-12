package com.gamesreview.grb.repository;

import com.gamesreview.grb.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByPublishedTrueOrderByCreatedAtDesc();

    List<Review> findByGameIdAndPublishedTrue(Long gameId);
}
