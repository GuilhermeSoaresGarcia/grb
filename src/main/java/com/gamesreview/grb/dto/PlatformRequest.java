package com.gamesreview.grb.dto;

import jakarta.validation.constraints.NotBlank;

public record PlatformRequest(
        @NotBlank(message = "Platform name is required")
        String name
) {}
