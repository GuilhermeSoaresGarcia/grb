package com.gamesreview.grb.service;

import com.gamesreview.grb.dto.UserProfileUpdateRequest;
import com.gamesreview.grb.dto.UserResponse;
import com.gamesreview.grb.entity.AccountStatus;
import com.gamesreview.grb.entity.AppUser;
import com.gamesreview.grb.entity.UserRole;
import com.gamesreview.grb.exception.BadRequestException;
import com.gamesreview.grb.exception.ResourceNotFoundException;
import com.gamesreview.grb.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppUserService {

    private final AppUserRepository appUserRepository;

    @Value("${app.admin.email:admin@gamesreview.com}")
    private String adminEmail;

    @Value("${app.approval.expiration-hours:72}")
    private long expirationHours;

    @Transactional
    public void checkAndRejectExpiredPendingUsers() {
        Instant now = Instant.now();
        List<AppUser> expiredUsers = appUserRepository.findByStatusAndExpiresAtBefore(AccountStatus.PENDING, now);
        if (!expiredUsers.isEmpty()) {
            for (AppUser user : expiredUsers) {
                user.setStatus(AccountStatus.REJECTED);
                user.setExpiresAt(null);
                log.info("Automatically rejected expired pending user: {}", user.getEmail());
            }
            appUserRepository.saveAll(expiredUsers);
        }
    }

    @Scheduled(fixedRate = 3600000)
    public void scheduledExpirationCheck() {
        try {
            checkAndRejectExpiredPendingUsers();
        } catch (Exception e) {
            log.error("Error during scheduled pending user expiration check", e);
        }
    }

    @Transactional
    public UserResponse registerOrResolveUser(Jwt jwt) {
        checkAndRejectExpiredPendingUsers();

        String email = jwt.getClaimAsString("email");
        if (email == null || email.isBlank()) {
            throw new BadRequestException("JWT token does not contain a valid email claim");
        }

        String usernameFromJwt = jwt.getClaimAsString("preferred_username");
        if (usernameFromJwt == null || usernameFromJwt.isBlank()) {
            usernameFromJwt = jwt.getClaimAsString("name");
        }
        if (usernameFromJwt == null || usernameFromJwt.isBlank()) {
            usernameFromJwt = email.substring(0, email.indexOf('@'));
        }
        final String baseUsername = usernameFromJwt;

        AppUser user = appUserRepository.findByEmail(email).orElseGet(() -> {
            boolean isAdmin = email.equalsIgnoreCase(adminEmail);
            UserRole role = isAdmin ? UserRole.ADMIN : UserRole.REVIEWER;
            AccountStatus status = isAdmin ? AccountStatus.APPROVED : AccountStatus.PENDING;
            Instant expiresAt = isAdmin ? null : Instant.now().plus(expirationHours, ChronoUnit.HOURS);

            String uniqueUsername = baseUsername;
            int counter = 1;
            while (appUserRepository.existsByUsername(uniqueUsername)) {
                uniqueUsername = baseUsername + counter++;
            }

            AppUser newUser = AppUser.builder()
                    .email(email)
                    .username(uniqueUsername)
                    .role(role)
                    .status(status)
                    .expiresAt(expiresAt)
                    .build();
            return appUserRepository.save(newUser);
        });

        if (email.equalsIgnoreCase(adminEmail) && (user.getRole() != UserRole.ADMIN || user.getStatus() != AccountStatus.APPROVED)) {
            user.setRole(UserRole.ADMIN);
            user.setStatus(AccountStatus.APPROVED);
            user.setExpiresAt(null);
            user = appUserRepository.save(user);
        }

        return mapToResponse(user);
    }


    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers(AccountStatus status) {
        checkAndRejectExpiredPendingUsers();
        List<AppUser> users = status != null ? appUserRepository.findByStatus(status) : appUserRepository.findAll();
        return users.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Transactional
    public UserResponse approveUser(Long id) {
        checkAndRejectExpiredPendingUsers();
        AppUser user = appUserRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        user.setStatus(AccountStatus.APPROVED);
        user.setExpiresAt(null);
        AppUser saved = appUserRepository.save(user);
        return mapToResponse(saved);
    }

    @Transactional
    public UserResponse rejectUser(Long id) {
        checkAndRejectExpiredPendingUsers();
        AppUser user = appUserRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        user.setStatus(AccountStatus.REJECTED);
        user.setExpiresAt(null);
        AppUser saved = appUserRepository.save(user);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUserResponse(Jwt jwt) {
        registerOrResolveUser(jwt);
        String email = jwt.getClaimAsString("email");
        AppUser user = appUserRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found for email: " + email));
        return mapToResponse(user);
    }

    @Transactional(readOnly = true)
    public AppUser getCurrentUserEntity(Jwt jwt) {
        registerOrResolveUser(jwt);
        String email = jwt.getClaimAsString("email");
        return appUserRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found for email: " + email));
    }

    @Transactional
    public UserResponse updateCurrentUser(Jwt jwt, UserProfileUpdateRequest request) {
        AppUser user = getCurrentUserEntity(jwt);

        if (request.username() != null && !request.username().isBlank()) {
            if (!user.getUsername().equals(request.username()) && appUserRepository.existsByUsername(request.username())) {
                throw new BadRequestException("Username is already taken: " + request.username());
            }
            user.setUsername(request.username());
        }

        if (request.bio() != null) {
            user.setBio(request.bio());
        }

        if (request.avatarBase64() != null) {
            user.setAvatarBase64(request.avatarBase64());
            user.setAvatarContentType(request.avatarContentType() != null ? request.avatarContentType() : "image/png");
        }

        AppUser saved = appUserRepository.save(user);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public AppUser getUserEntityById(Long id) {
        return appUserRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    public UserResponse mapToResponse(AppUser user) {
        String avatarUrl = user.getAvatarBase64() != null ? "/api/users/" + user.getId() + "/avatar" : null;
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
