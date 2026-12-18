package com.gamesreview.grb.service;

import com.gamesreview.grb.dto.ReviewRequest;
import com.gamesreview.grb.dto.ReviewResponse;
import com.gamesreview.grb.entity.AppUser;
import com.gamesreview.grb.entity.Game;
import com.gamesreview.grb.entity.PlayEnvironment;
import com.gamesreview.grb.entity.Review;
import com.gamesreview.grb.exception.ResourceNotFoundException;
import com.gamesreview.grb.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.Jwt;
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
    private final AppUserService appUserService;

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
    public ReviewResponse createReview(ReviewRequest request, Jwt jwt) {
        Game game = request.gameId() != null
                ? gameService.getGameEntityById(request.gameId())
                : null;
        PlayEnvironment playedIn = request.playedInId() != null
                ? playEnvironmentService.getPlayEnvironmentEntityById(request.playedInId())
                : null;
        AppUser author = jwt != null ? appUserService.getCurrentUserEntity(jwt) : null;

        Review review = Review.builder()
                .game(game)
                .author(author)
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
    public ReviewResponse updateReview(Long id, ReviewRequest request, Jwt jwt) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with id: " + id));

        Game game = request.gameId() != null
                ? gameService.getGameEntityById(request.gameId())
                : null;
        PlayEnvironment playedIn = request.playedInId() != null
                ? playEnvironmentService.getPlayEnvironmentEntityById(request.playedInId())
                : null;

        if (review.getAuthor() == null && jwt != null) {
            review.setAuthor(appUserService.getCurrentUserEntity(jwt));
        }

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
        AppUser author = review.getAuthor();
        Long authorId = author != null ? author.getId() : null;
        String authorUsername = author != null ? author.getUsername() : null;
        String authorBio = author != null ? author.getBio() : null;
        String authorAvatarUrl = author != null && author.getAvatarBase64() != null ? "/api/users/" + author.getId() + "/avatar" : null;

        Game game = review.getGame();
        Long gameId = game != null ? game.getId() : null;
        String gameTitle = game != null ? game.getTitle() : null;
        String gameSlug = game != null ? game.getSlug() : null;

        return new ReviewResponse(
                review.getId(),
                gameId,
                gameTitle,
                gameSlug,
                authorId,
                authorUsername,
                authorBio,
                authorAvatarUrl,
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



