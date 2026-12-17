package com.gamesreview.grb.dto;

import java.time.Instant;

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
        boolean published,
        Instant createdAt,
        Instant updatedAt
) {}

