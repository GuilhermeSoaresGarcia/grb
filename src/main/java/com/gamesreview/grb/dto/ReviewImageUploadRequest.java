package com.gamesreview.grb.dto;

import jakarta.validation.constraints.NotBlank;

public record ReviewImageUploadRequest(
        @NotBlank(message = "File name is required")
        String fileName,

        @NotBlank(message = "Content type is required")
        String contentType,

        @NotBlank(message = "Base64 data is required")
        String base64Data
) {}
