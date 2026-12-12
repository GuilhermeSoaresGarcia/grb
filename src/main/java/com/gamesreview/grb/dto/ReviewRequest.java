package com.gamesreview.grb.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReviewRequest(
        @NotNull(message = "Game ID is required")
        Long gameId,

        @NotBlank(message = "Title is required")
        String title,

        @Size(max = 500, message = "Summary cannot exceed 500 characters")
        String summary,

        @NotBlank(message = "Content is required")
        String content,

        @NotNull(message = "Rating is required")
        @Min(value = 1, message = "Rating must be at least 1")
        @Max(value = 10, message = "Rating must be at most 10")
        Integer rating,

        @Size(max = 1000, message = "Pros cannot exceed 1000 characters")
        String pros,

        @Size(max = 1000, message = "Cons cannot exceed 1000 characters")
        String cons,

        boolean published
) {}
