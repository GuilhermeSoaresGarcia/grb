package com.gamesreview.grb.controller;

import com.gamesreview.grb.dto.PlayEnvironmentRequest;
import com.gamesreview.grb.dto.PlayEnvironmentResponse;
import com.gamesreview.grb.service.PlayEnvironmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/play-environments")
@RequiredArgsConstructor
public class PlayEnvironmentController {

    private final PlayEnvironmentService playEnvironmentService;

    @GetMapping
    public ResponseEntity<List<PlayEnvironmentResponse>> getAllPlayEnvironments() {
        return ResponseEntity.ok(playEnvironmentService.getAllPlayEnvironments());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlayEnvironmentResponse> getPlayEnvironmentById(@PathVariable Long id) {
        return ResponseEntity.ok(playEnvironmentService.mapToResponse(playEnvironmentService.getPlayEnvironmentEntityById(id)));
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<PlayEnvironmentResponse> getPlayEnvironmentBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(playEnvironmentService.getPlayEnvironmentBySlug(slug));
    }

    @PostMapping
    public ResponseEntity<PlayEnvironmentResponse> createPlayEnvironment(@Valid @RequestBody PlayEnvironmentRequest request) {
        PlayEnvironmentResponse created = playEnvironmentService.createPlayEnvironment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PlayEnvironmentResponse> updatePlayEnvironment(@PathVariable Long id, @Valid @RequestBody PlayEnvironmentRequest request) {
        PlayEnvironmentResponse updated = playEnvironmentService.updatePlayEnvironment(id, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePlayEnvironment(@PathVariable Long id) {
        playEnvironmentService.deletePlayEnvironment(id);
        return ResponseEntity.noContent().build();
    }
}
