package com.gamesreview.grb.dto;

import com.gamesreview.grb.entity.AccountStatus;
import com.gamesreview.grb.entity.AppUser;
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
) {
    public static UserResponse from(AppUser user) {
        String avatarUrl = (user.getAvatarBase64() != null && !user.getAvatarBase64().isBlank())
                ? "/api/users/" + user.getId() + "/avatar"
                : null;
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getUsername(),
                user.getBio(),
                avatarUrl,
                user.getAvatarContentType(),
                user.getRole(),
                user.getStatus(),
                user.getExpiresAt(),
                user.getCreatedAt()
        );
    }
}
