package com.gamesreview.grb.service;

import com.gamesreview.grb.dto.ReviewRequest;
import com.gamesreview.grb.dto.ReviewResponse;
import com.gamesreview.grb.entity.Game;
import com.gamesreview.grb.entity.PlayEnvironment;
import com.gamesreview.grb.entity.Review;
import com.gamesreview.grb.exception.ResourceNotFoundException;
import com.gamesreview.grb.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final GameService gameService;
    private final PlayEnvironmentService playEnvironmentService;

    @Transactional(readOnly = true)
    public List<ReviewResponse> getAllPublishedReviews() {
        return reviewRepository.findByPublishedTrueOrderByCreatedAtDesc().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getAllReviewsForAdmin() {
        return reviewRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ReviewResponse getPublishedReviewById(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with id: " + id));
        if (!review.isPublished()) {
            throw new ResourceNotFoundException("Review not found with id: " + id);
        }
        return mapToResponse(review);
    }

    @Transactional(readOnly = true)
    public ReviewResponse getReviewByIdForAdmin(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with id: " + id));
        return mapToResponse(review);
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getPublishedReviewsByGameId(Long gameId) {
        gameService.getGameEntityById(gameId);
        return reviewRepository.findByGameIdAndPublishedTrue(gameId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public ReviewResponse createReview(ReviewRequest request) {
        Game game = gameService.getGameEntityById(request.gameId());
        PlayEnvironment playedIn = request.playedInId() != null
                ? playEnvironmentService.getPlayEnvironmentEntityById(request.playedInId())
                : null;

        Review review = Review.builder()
                .game(game)
                .title(request.title())
                .summary(request.summary())
                .content(request.content())
                .rating(request.rating())
                .playedIn(playedIn)
                .published(request.published())
                .build();

        Review savedReview = reviewRepository.save(review);
        return mapToResponse(savedReview);
    }

    @Transactional
    public ReviewResponse updateReview(Long id, ReviewRequest request) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with id: " + id));

        Game game = gameService.getGameEntityById(request.gameId());
        PlayEnvironment playedIn = request.playedInId() != null
                ? playEnvironmentService.getPlayEnvironmentEntityById(request.playedInId())
                : null;

        review.setGame(game);
        review.setTitle(request.title());
        review.setSummary(request.summary());
        review.setContent(request.content());
        review.setRating(request.rating());
        review.setPlayedIn(playedIn);
        review.setPublished(request.published());

        Review updatedReview = reviewRepository.save(review);
        return mapToResponse(updatedReview);
    }

    @Transactional
    public void deleteReview(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with id: " + id));
        reviewRepository.delete(review);
    }

    public ReviewResponse mapToResponse(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getGame().getId(),
                review.getGame().getTitle(),
                review.getGame().getSlug(),
                review.getTitle(),
                review.getSummary(),
                review.getContent(),
                review.getRating(),
                review.getPlayedIn() != null ? playEnvironmentService.mapToResponse(review.getPlayedIn()) : null,
                review.isPublished(),
                review.getCreatedAt(),
                review.getUpdatedAt()
        );
    }
}


