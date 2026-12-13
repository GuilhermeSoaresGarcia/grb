package com.gamesreview.grb.controller;

import com.gamesreview.grb.dto.ReviewImageUploadRequest;
import com.gamesreview.grb.dto.ReviewImageUploadResponse;
import com.gamesreview.grb.service.ReviewImageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/images")
@RequiredArgsConstructor
public class ReviewImageController {

    private final ReviewImageService reviewImageService;

    @PostMapping
    public ResponseEntity<ReviewImageUploadResponse> uploadImage(@Valid @RequestBody ReviewImageUploadRequest request) {
        ReviewImageUploadResponse response = reviewImageService.uploadImage(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<byte[]> getImage(@PathVariable Long id) {
        return reviewImageService.getImageData(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteImage(@PathVariable Long id) {
        reviewImageService.deleteImage(id);
        return ResponseEntity.noContent().build();
    }
}
