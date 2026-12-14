package com.gamesreview.grb.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Set;

public record GameRequest(
        @NotBlank(message = "Title is required")
        String title,

        Integer releaseYear,

        @NotNull(message = "Publisher ID is required")
        Long publisherId,

        @NotNull(message = "Genre IDs are required")
        Set<Long> genreIds,

        Set<Long> originalPlatformIds,

        String coverImageUrl
) {}
