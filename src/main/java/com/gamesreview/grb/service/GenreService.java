package com.gamesreview.grb.service;

import com.gamesreview.grb.dto.GenreRequest;
import com.gamesreview.grb.dto.GenreResponse;
import com.gamesreview.grb.entity.Genre;
import com.gamesreview.grb.exception.ResourceNotFoundException;
import com.gamesreview.grb.repository.GenreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GenreService {

    private final GenreRepository genreRepository;

    @Transactional(readOnly = true)
    public List<GenreResponse> getAllGenres() {
        return genreRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public GenreResponse getGenreBySlug(String slug) {
        Genre genre = genreRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Genre not found with slug: " + slug));
        return mapToResponse(genre);
    }

    @Transactional(readOnly = true)
    public Genre getGenreEntityById(Long id) {
        return genreRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Genre not found with id: " + id));
    }

    @Transactional
    public GenreResponse createGenre(GenreRequest request) {
        String baseSlug = generateSlug(request.name());
        String uniqueSlug = baseSlug;
        int counter = 1;
        while (genreRepository.existsBySlug(uniqueSlug)) {
            uniqueSlug = baseSlug + "-" + counter++;
        }

        Genre genre = Genre.builder()
                .name(request.name())
                .slug(uniqueSlug)
                .build();

        Genre saved = genreRepository.save(genre);
        return mapToResponse(saved);
    }

    @Transactional
    public GenreResponse updateGenre(Long id, GenreRequest request) {
        Genre genre = getGenreEntityById(id);

        if (!genre.getName().equals(request.name())) {
            String baseSlug = generateSlug(request.name());
            String uniqueSlug = baseSlug;
            int counter = 1;
            while (genreRepository.existsBySlug(uniqueSlug)) {
                Genre existing = genreRepository.findBySlug(uniqueSlug).orElse(null);
                if (existing != null && existing.getId().equals(id)) {
                    break;
                }
                uniqueSlug = baseSlug + "-" + counter++;
            }
            genre.setSlug(uniqueSlug);
        }

        genre.setName(request.name());
        Genre updated = genreRepository.save(genre);
        return mapToResponse(updated);
    }

    @Transactional
    public void deleteGenre(Long id) {
        Genre genre = getGenreEntityById(id);
        genreRepository.delete(genre);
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
        return slug.isEmpty() ? "genre" : slug;
    }

    public GenreResponse mapToResponse(Genre genre) {
        return new GenreResponse(
                genre.getId(),
                genre.getName(),
                genre.getSlug(),
                genre.getCreatedAt()
        );
    }
}
