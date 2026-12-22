package com.gamesreview.grb.dto;

import com.gamesreview.grb.entity.Review;
import com.gamesreview.grb.entity.AppUser;
import com.gamesreview.grb.entity.Game;
import com.gamesreview.grb.service.PlayEnvironmentService;
import java.time.Instant;
import java.time.LocalDate;

public record ReviewResponse(
        Long id,
        Long gameId,
        String gameTitle,
        String gameSlug,
        Long authorId,
        String authorUsername,
        String authorBio,
        String authorAvatarUrl,
        String title,
        String summary,
        String content,
        Integer rating,
        PlayEnvironmentResponse playedIn,
        LocalDate completedDate,
        boolean published,
        Instant createdAt,
        Instant updatedAt
) {
    public static ReviewResponse from(Review review, PlayEnvironmentService playEnvironmentService) {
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
                review.getPlayedIn() != null && playEnvironmentService != null ? playEnvironmentService.mapToResponse(review.getPlayedIn()) : null,
                review.getCompletedDate(),
                review.isPublished(),
                review.getCreatedAt(),
                review.getUpdatedAt()
        );
    }
}

