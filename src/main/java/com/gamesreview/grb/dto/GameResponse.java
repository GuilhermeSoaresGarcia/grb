package com.gamesreview.grb.dto;

import java.time.Instant;
import java.util.List;

public record GameResponse(
        Long id,
        String title,
        String slug,
        Integer releaseYear,
        PublisherResponse publisher,
        List<GenreResponse> genres,
        List<PlatformResponse> originalPlatforms,
        String coverImageUrl,
        Instant createdAt
) {}
