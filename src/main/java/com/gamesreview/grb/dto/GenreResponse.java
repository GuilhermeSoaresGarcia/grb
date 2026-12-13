package com.gamesreview.grb.dto;

import java.time.Instant;

public record GenreResponse(
        Long id,
        String name,
        String slug,
        Instant createdAt
) {}
