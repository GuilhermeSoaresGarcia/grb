package com.gamesreview.grb.dto;

import jakarta.validation.constraints.NotBlank;

public record GameRequest(
        @NotBlank(message = "Title is required")
        String title,

        Integer releaseYear,

        String developer,

        String genre,

        String coverImageUrl
) {}
