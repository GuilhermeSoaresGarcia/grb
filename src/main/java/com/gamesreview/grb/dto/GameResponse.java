package com.gamesreview.grb.dto;

import java.time.Instant;

public record GameResponse(
        Long id,
        String title,
        String slug,
        Integer releaseYear,
        String developer,
        String genre,
        String coverImageUrl,
        Instant createdAt
) {}
