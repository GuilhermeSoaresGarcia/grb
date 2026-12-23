package com.gamesreview.grb.controller;

import com.gamesreview.grb.dto.ReviewRequest;
import com.gamesreview.grb.dto.ReviewResponse;
import com.gamesreview.grb.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping
    public ResponseEntity<List<ReviewResponse>> getAllPublishedReviews() {
        return ResponseEntity.ok(reviewService.getAllPublishedReviews());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReviewResponse> getPublishedReviewById(@PathVariable Long id) {
        return ResponseEntity.ok(reviewService.getPublishedReviewById(id));
    }

    @GetMapping("/game/{gameId}")
    public ResponseEntity<List<ReviewResponse>> getPublishedReviewsByGameId(@PathVariable Long gameId) {
        return ResponseEntity.ok(reviewService.getPublishedReviewsByGameId(gameId));
    }

    @GetMapping("/admin/all")
    public ResponseEntity<List<ReviewResponse>> getAllReviewsForAdmin(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(reviewService.getAllReviewsForAdmin(jwt));
    }

    @PostMapping
    public ResponseEntity<ReviewResponse> createReview(
            @Valid @RequestBody ReviewRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        ReviewResponse created = reviewService.createReview(request, jwt);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReviewResponse> updateReview(
            @PathVariable Long id,
            @Valid @RequestBody ReviewRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        ReviewResponse updated = reviewService.updateReview(id, request, jwt);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReview(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        reviewService.deleteReview(id, jwt);
        return ResponseEntity.noContent().build();
    }
}

