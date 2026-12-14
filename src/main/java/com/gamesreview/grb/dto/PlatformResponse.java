package com.gamesreview.grb.dto;

import java.time.Instant;

public record PlatformResponse(
        Long id,
        String name,
        String slug,
        Instant createdAt
) {}
