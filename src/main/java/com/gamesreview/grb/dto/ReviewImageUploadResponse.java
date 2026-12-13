package com.gamesreview.grb.dto;

public record ReviewImageUploadResponse(
        Long id,
        String fileName,
        String contentType,
        String url
) {}
