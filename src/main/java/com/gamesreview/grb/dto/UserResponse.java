package com.gamesreview.grb.dto;

import com.gamesreview.grb.entity.AccountStatus;
import com.gamesreview.grb.entity.UserRole;

import java.time.Instant;

public record UserResponse(
        Long id,
        String email,
        String username,
        String bio,
        String avatarUrl,
        String avatarContentType,
        UserRole role,
        AccountStatus status,
        Instant expiresAt,
        Instant createdAt
) {}
