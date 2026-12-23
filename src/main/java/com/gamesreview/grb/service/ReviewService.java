package com.gamesreview.grb.service;

import com.gamesreview.grb.dto.ReviewRequest;
import com.gamesreview.grb.dto.ReviewResponse;
import com.gamesreview.grb.entity.AppUser;
import com.gamesreview.grb.entity.Game;
import com.gamesreview.grb.entity.PlayEnvironment;
import com.gamesreview.grb.entity.Review;
import com.gamesreview.grb.entity.UserRole;
import com.gamesreview.grb.exception.AccessDeniedException;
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
    public List<ReviewResponse> getAllReviewsForAdmin(Jwt jwt) {
        AppUser currentUser = appUserService.getCurrentUserEntity(jwt);
        List<Review> reviews;
        if (currentUser.getRole() == UserRole.ADMIN) {
            reviews = reviewRepository.findAll();
        } else {
            reviews = reviewRepository.findAll().stream()
                    .filter(r -> r.getAuthor() != null && r.getAuthor().getId().equals(currentUser.getId()))
                    .collect(Collectors.toList());
        }
        return reviews.stream()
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
                .completedDate(request.completedDate())
                .published(request.published())
                .build();

        Review savedReview = reviewRepository.save(review);
        return mapToResponse(savedReview);
    }

    @Transactional
    public ReviewResponse updateReview(Long id, ReviewRequest request, Jwt jwt) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with id: " + id));

        AppUser currentUser = jwt != null ? appUserService.getCurrentUserEntity(jwt) : null;
        if (currentUser == null || (currentUser.getRole() != UserRole.ADMIN && (review.getAuthor() == null || !review.getAuthor().getId().equals(currentUser.getId())))) {
            throw new AccessDeniedException("Você só pode editar ou excluir suas próprias análises.");
        }

        Game game = request.gameId() != null
                ? gameService.getGameEntityById(request.gameId())
                : null;
        PlayEnvironment playedIn = request.playedInId() != null
                ? playEnvironmentService.getPlayEnvironmentEntityById(request.playedInId())
                : null;

        if (review.getAuthor() == null && jwt != null) {
            review.setAuthor(currentUser);
        }

        review.setGame(game);
        review.setTitle(request.title());
        review.setSummary(request.summary());
        review.setContent(request.content());
        review.setRating(request.rating());
        review.setPlayedIn(playedIn);
        review.setCompletedDate(request.completedDate());
        review.setPublished(request.published());

        Review updatedReview = reviewRepository.save(review);
        return mapToResponse(updatedReview);
    }

    @Transactional
    public void deleteReview(Long id, Jwt jwt) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with id: " + id));

        AppUser currentUser = jwt != null ? appUserService.getCurrentUserEntity(jwt) : null;
        if (currentUser == null || (currentUser.getRole() != UserRole.ADMIN && (review.getAuthor() == null || !review.getAuthor().getId().equals(currentUser.getId())))) {
            throw new AccessDeniedException("Você só pode editar ou excluir suas próprias análises.");
        }

        reviewRepository.delete(review);
    }

    public ReviewResponse mapToResponse(Review review) {
        return ReviewResponse.from(review, playEnvironmentService);
    }
}



