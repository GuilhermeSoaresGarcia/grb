package com.gamesreview.grb.dto;

import jakarta.validation.constraints.Size;

public record UserProfileUpdateRequest(
        String username,
        @Size(max = 500, message = "Bio must not exceed 500 characters")
        String bio,
        String avatarBase64,
        String avatarContentType
) {}
