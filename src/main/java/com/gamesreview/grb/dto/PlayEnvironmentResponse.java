package com.gamesreview.grb.dto;

import java.time.Instant;

public record PlayEnvironmentResponse(
        Long id,
        String name,
        String slug,
        String url,
        Instant createdAt
) {}
