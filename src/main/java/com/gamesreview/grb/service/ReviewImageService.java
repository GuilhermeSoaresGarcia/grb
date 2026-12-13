package com.gamesreview.grb.service;

import com.gamesreview.grb.dto.ReviewImageUploadRequest;
import com.gamesreview.grb.dto.ReviewImageUploadResponse;
import com.gamesreview.grb.entity.ReviewImage;
import com.gamesreview.grb.exception.ResourceNotFoundException;
import com.gamesreview.grb.repository.ReviewImageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Base64;

@Service
@RequiredArgsConstructor
public class ReviewImageService {

    private final ReviewImageRepository reviewImageRepository;

    private static final long MAX_FILE_SIZE_BYTES = 1048576L; // ~1MB

    @Transactional
    public ReviewImageUploadResponse uploadImage(ReviewImageUploadRequest request) {
        String cleanBase64 = request.base64Data();
        if (cleanBase64.contains(",")) {
            cleanBase64 = cleanBase64.substring(cleanBase64.indexOf(",") + 1);
        }

        byte[] decodedBytes;
        try {
            decodedBytes = Base64.getDecoder().decode(cleanBase64);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid Base64 encoding for image data");
        }

        if (decodedBytes.length > MAX_FILE_SIZE_BYTES) {
            throw new IllegalArgumentException("Image size exceeds maximum allowed size of ~1MB (decoded)");
        }

        ReviewImage reviewImage = ReviewImage.builder()
                .fileName(request.fileName())
                .contentType(request.contentType())
                .base64Data(cleanBase64)
                .build();

        ReviewImage saved = reviewImageRepository.save(reviewImage);

        return new ReviewImageUploadResponse(
                saved.getId(),
                saved.getFileName(),
                saved.getContentType(),
                "/api/images/" + saved.getId()
        );
    }

    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> getImageData(Long id) {
        ReviewImage image = reviewImageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Image not found with id: " + id));

        byte[] decodedBytes = Base64.getDecoder().decode(image.getBase64Data());

        MediaType mediaType;
        try {
            mediaType = MediaType.parseMediaType(image.getContentType());
        } catch (Exception e) {
            mediaType = MediaType.IMAGE_JPEG;
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CACHE_CONTROL, "max-age=31536000, public")
                .body(decodedBytes);
    }

    @Transactional
    public void deleteImage(Long id) {
        ReviewImage image = reviewImageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Image not found with id: " + id));
        reviewImageRepository.delete(image);
    }
}

