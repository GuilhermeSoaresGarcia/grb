package com.gamesreview.grb.service;

import com.gamesreview.grb.dto.PlayEnvironmentRequest;
import com.gamesreview.grb.dto.PlayEnvironmentResponse;
import com.gamesreview.grb.entity.PlayEnvironment;
import com.gamesreview.grb.exception.ResourceNotFoundException;
import com.gamesreview.grb.repository.PlayEnvironmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PlayEnvironmentService {

    private final PlayEnvironmentRepository playEnvironmentRepository;

    @Transactional(readOnly = true)
    public List<PlayEnvironmentResponse> getAllPlayEnvironments() {
        return playEnvironmentRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PlayEnvironmentResponse getPlayEnvironmentBySlug(String slug) {
        PlayEnvironment env = playEnvironmentRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("PlayEnvironment not found with slug: " + slug));
        return mapToResponse(env);
    }

    @Transactional(readOnly = true)
    public PlayEnvironment getPlayEnvironmentEntityById(Long id) {
        return playEnvironmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PlayEnvironment not found with id: " + id));
    }

    @Transactional
    public PlayEnvironmentResponse createPlayEnvironment(PlayEnvironmentRequest request) {
        String baseSlug = generateSlug(request.name());
        String uniqueSlug = baseSlug;
        int counter = 1;
        while (playEnvironmentRepository.existsBySlug(uniqueSlug)) {
            uniqueSlug = baseSlug + "-" + counter++;
        }

        PlayEnvironment env = PlayEnvironment.builder()
                .name(request.name())
                .slug(uniqueSlug)
                .url(request.url())
                .build();

        PlayEnvironment saved = playEnvironmentRepository.save(env);
        return mapToResponse(saved);
    }

    @Transactional
    public PlayEnvironmentResponse updatePlayEnvironment(Long id, PlayEnvironmentRequest request) {
        PlayEnvironment env = getPlayEnvironmentEntityById(id);

        if (!env.getName().equals(request.name())) {
            String baseSlug = generateSlug(request.name());
            String uniqueSlug = baseSlug;
            int counter = 1;
            while (playEnvironmentRepository.existsBySlug(uniqueSlug)) {
                PlayEnvironment existing = playEnvironmentRepository.findBySlug(uniqueSlug).orElse(null);
                if (existing != null && existing.getId().equals(id)) {
                    break;
                }
                uniqueSlug = baseSlug + "-" + counter++;
            }
            env.setSlug(uniqueSlug);
        }

        env.setName(request.name());
        env.setUrl(request.url());
        PlayEnvironment updated = playEnvironmentRepository.save(env);
        return mapToResponse(updated);
    }

    @Transactional
    public void deletePlayEnvironment(Long id) {
        PlayEnvironment env = getPlayEnvironmentEntityById(id);
        playEnvironmentRepository.delete(env);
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
        return slug.isEmpty() ? "play-environment" : slug;
    }

    public PlayEnvironmentResponse mapToResponse(PlayEnvironment env) {
        return new PlayEnvironmentResponse(
                env.getId(),
                env.getName(),
                env.getSlug(),
                env.getUrl(),
                env.getCreatedAt()
        );
    }
}
