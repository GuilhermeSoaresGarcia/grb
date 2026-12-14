package com.gamesreview.grb.service;

import com.gamesreview.grb.dto.PlatformRequest;
import com.gamesreview.grb.dto.PlatformResponse;
import com.gamesreview.grb.entity.Platform;
import com.gamesreview.grb.exception.ResourceNotFoundException;
import com.gamesreview.grb.repository.PlatformRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PlatformService {

    private final PlatformRepository platformRepository;

    @Transactional(readOnly = true)
    public List<PlatformResponse> getAllPlatforms() {
        return platformRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PlatformResponse getPlatformBySlug(String slug) {
        Platform platform = platformRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Platform not found with slug: " + slug));
        return mapToResponse(platform);
    }

    @Transactional(readOnly = true)
    public Platform getPlatformEntityById(Long id) {
        return platformRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Platform not found with id: " + id));
    }

    @Transactional
    public PlatformResponse createPlatform(PlatformRequest request) {
        String baseSlug = generateSlug(request.name());
        String uniqueSlug = baseSlug;
        int counter = 1;
        while (platformRepository.existsBySlug(uniqueSlug)) {
            uniqueSlug = baseSlug + "-" + counter++;
        }

        Platform platform = Platform.builder()
                .name(request.name())
                .slug(uniqueSlug)
                .build();

        Platform saved = platformRepository.save(platform);
        return mapToResponse(saved);
    }

    @Transactional
    public PlatformResponse updatePlatform(Long id, PlatformRequest request) {
        Platform platform = getPlatformEntityById(id);

        if (!platform.getName().equals(request.name())) {
            String baseSlug = generateSlug(request.name());
            String uniqueSlug = baseSlug;
            int counter = 1;
            while (platformRepository.existsBySlug(uniqueSlug)) {
                Platform existing = platformRepository.findBySlug(uniqueSlug).orElse(null);
                if (existing != null && existing.getId().equals(id)) {
                    break;
                }
                uniqueSlug = baseSlug + "-" + counter++;
            }
            platform.setSlug(uniqueSlug);
        }

        platform.setName(request.name());
        Platform updated = platformRepository.save(platform);
        return mapToResponse(updated);
    }

    @Transactional
    public void deletePlatform(Long id) {
        Platform platform = getPlatformEntityById(id);
        platformRepository.delete(platform);
    }

    public String generateSlug(String name) {
        if (name == null) {
            return "";
        }
        String normalized = Normalizer.normalize(name, Normalizer.Form.NFD);
        String slug = normalized.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        slug = slug.toLowerCase(Locale.ENGLISH);
        slug = slug.replaceAll("[^a-z0-9\\s-]", "");
        slug = slug.replaceAll("[\\s-]+", "-");
        slug = slug.replaceAll("^-|-$", "");
        return slug.isEmpty() ? "platform" : slug;
    }

    public PlatformResponse mapToResponse(Platform platform) {
        return new PlatformResponse(
                platform.getId(),
                platform.getName(),
                platform.getSlug(),
                platform.getCreatedAt()
        );
    }
}
