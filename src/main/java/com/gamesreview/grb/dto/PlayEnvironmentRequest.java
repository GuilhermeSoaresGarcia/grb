package com.gamesreview.grb.dto;

import jakarta.validation.constraints.NotBlank;

public record PlayEnvironmentRequest(
        @NotBlank(message = "Play environment name is required")
        String name,

        String url
) {}
