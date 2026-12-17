package com.gamesreview.grb.controller;

import com.gamesreview.grb.dto.UserProfileUpdateRequest;
import com.gamesreview.grb.dto.UserResponse;
import com.gamesreview.grb.entity.AccountStatus;
import com.gamesreview.grb.service.AppUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Base64;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final AppUserService appUserService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> registerOrResolve(@AuthenticationPrincipal Jwt jwt) {
        UserResponse response = appUserService.registerOrResolveUser(jwt);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers(@RequestParam(required = false) AccountStatus status) {
        List<UserResponse> users = appUserService.getAllUsers(status);
        return ResponseEntity.ok(users);
    }

    @PatchMapping("/{id}/approve")
    public ResponseEntity<UserResponse> approveUser(@PathVariable Long id) {
        UserResponse response = appUserService.approveUser(id);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/reject")
    public ResponseEntity<UserResponse> rejectUser(@PathVariable Long id) {
        UserResponse response = appUserService.rejectUser(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(@AuthenticationPrincipal Jwt jwt) {
        UserResponse response = appUserService.getCurrentUserResponse(jwt);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateCurrentUser(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody UserProfileUpdateRequest request) {
        UserResponse response = appUserService.updateCurrentUser(jwt, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/avatar")
    public ResponseEntity<byte[]> getUserAvatar(@PathVariable Long id) {
        var user = appUserService.getUserEntityById(id);
        if (user.getAvatarBase64() == null || user.getAvatarBase64().isBlank()) {
            return ResponseEntity.notFound().build();
        }

        byte[] imageBytes = Base64.getDecoder().decode(user.getAvatarBase64());
        MediaType mediaType = MediaType.parseMediaType(
                user.getAvatarContentType() != null ? user.getAvatarContentType() : "image/png"
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(mediaType);
        headers.setContentLength(imageBytes.length);

        return new ResponseEntity<>(imageBytes, headers, HttpStatus.OK);
    }
}
