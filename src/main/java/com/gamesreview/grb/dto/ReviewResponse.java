package com.gamesreview.grb.dto;

import java.time.Instant;

public record ReviewResponse(
        Long id,
        Long gameId,
        String gameTitle,
        String gameSlug,
        String title,
        String summary,
        String content,
        Integer rating,
        String pros,
        String cons,
        boolean published,
        Instant createdAt,
        Instant updatedAt
) {}
