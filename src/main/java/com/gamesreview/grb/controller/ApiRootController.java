package com.gamesreview.grb.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class ApiRootController {

    public record ApiRootResponse(
            String name,
            String version,
            String status,
            Map<String, String> endpoints
    ) {}

    @GetMapping({"/api", "/api/"})
    public ResponseEntity<ApiRootResponse> getApiRoot() {
        Map<String, String> endpoints = Map.ofEntries(
                Map.entry("GET /api/games", "List all games"),
                Map.entry("GET /api/games/{id}", "Get game by ID"),
                Map.entry("GET /api/games/slug/{slug}", "Get game by slug"),
                Map.entry("GET /api/reviews", "List all published reviews"),
                Map.entry("GET /api/reviews/{id}", "Get published review by ID"),
                Map.entry("GET /api/reviews/game/{gameId}", "List published reviews for a specific game"),
                Map.entry("GET /api/publishers", "List all publishers"),
                Map.entry("GET /api/publishers/{id}", "Get publisher by ID"),
                Map.entry("GET /api/publishers/slug/{slug}", "Get publisher by slug"),
                Map.entry("GET /api/genres", "List all genres"),
                Map.entry("GET /api/genres/{id}", "Get genre by ID"),
                Map.entry("GET /api/genres/slug/{slug}", "Get genre by slug"),
                Map.entry("GET /api/platforms", "List all platforms"),
                Map.entry("GET /api/platforms/{id}", "Get platform by ID"),
                Map.entry("GET /api/platforms/slug/{slug}", "Get platform by slug"),
                Map.entry("GET /api/play-environments", "List all play environments"),
                Map.entry("GET /api/play-environments/{id}", "Get play environment by ID"),
                Map.entry("GET /api/play-environments/slug/{slug}", "Get play environment by slug"),
                Map.entry("GET /api/images/{id}", "Get review image binary by ID"),
                Map.entry("GET /actuator/health", "Check application health and database connectivity")
        );

        ApiRootResponse response = new ApiRootResponse(
                "Game Review Backend API",
                "1.0.0",
                "UP",
                endpoints
        );

        return ResponseEntity.ok(response);
    }
}
