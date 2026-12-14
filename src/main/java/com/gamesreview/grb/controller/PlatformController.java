package com.gamesreview.grb.controller;

import com.gamesreview.grb.dto.PlatformRequest;
import com.gamesreview.grb.dto.PlatformResponse;
import com.gamesreview.grb.service.PlatformService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/platforms")
@RequiredArgsConstructor
public class PlatformController {

    private final PlatformService platformService;

    @GetMapping
    public ResponseEntity<List<PlatformResponse>> getAllPlatforms() {
        return ResponseEntity.ok(platformService.getAllPlatforms());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlatformResponse> getPlatformById(@PathVariable Long id) {
        return ResponseEntity.ok(platformService.mapToResponse(platformService.getPlatformEntityById(id)));
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<PlatformResponse> getPlatformBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(platformService.getPlatformBySlug(slug));
    }

    @PostMapping
    public ResponseEntity<PlatformResponse> createPlatform(@Valid @RequestBody PlatformRequest request) {
        PlatformResponse created = platformService.createPlatform(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PlatformResponse> updatePlatform(@PathVariable Long id, @Valid @RequestBody PlatformRequest request) {
        PlatformResponse updated = platformService.updatePlatform(id, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePlatform(@PathVariable Long id) {
        platformService.deletePlatform(id);
        return ResponseEntity.noContent().build();
    }
}
