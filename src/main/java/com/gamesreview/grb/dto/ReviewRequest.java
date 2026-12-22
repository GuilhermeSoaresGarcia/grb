package com.gamesreview.grb.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.time.LocalDate;

public record ReviewRequest(
        Long gameId,

        String title,

        String summary,

        String content,

        @Min(value = 1, message = "Rating must be at least 1")
        @Max(value = 10, message = "Rating must be at most 10")
        Integer rating,

        Long playedInId,

        LocalDate completedDate,

        boolean published
) {}

