package com.gamesreview.grb.controller;

import com.gamesreview.grb.dto.PublisherRequest;
import com.gamesreview.grb.dto.PublisherResponse;
import com.gamesreview.grb.service.PublisherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/publishers")
@RequiredArgsConstructor
public class PublisherController {

    private final PublisherService publisherService;

    @GetMapping
    public ResponseEntity<List<PublisherResponse>> getAllPublishers() {
        return ResponseEntity.ok(publisherService.getAllPublishers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PublisherResponse> getPublisherById(@PathVariable Long id) {
        return ResponseEntity.ok(publisherService.mapToResponse(publisherService.getPublisherEntityById(id)));
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<PublisherResponse> getPublisherBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(publisherService.getPublisherBySlug(slug));
    }

    @PostMapping
    public ResponseEntity<PublisherResponse> createPublisher(@Valid @RequestBody PublisherRequest request) {
        PublisherResponse created = publisherService.createPublisher(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PublisherResponse> updatePublisher(@PathVariable Long id, @Valid @RequestBody PublisherRequest request) {
        PublisherResponse updated = publisherService.updatePublisher(id, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePublisher(@PathVariable Long id) {
        publisherService.deletePublisher(id);
        return ResponseEntity.noContent().build();
    }
}
