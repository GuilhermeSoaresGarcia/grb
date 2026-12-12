package com.gamesreview.grb.service;

import com.gamesreview.grb.dto.GameRequest;
import com.gamesreview.grb.dto.GameResponse;
import com.gamesreview.grb.entity.Game;
import com.gamesreview.grb.exception.ResourceNotFoundException;
import com.gamesreview.grb.repository.GameRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GameService {

    private final GameRepository gameRepository;

    @Transactional(readOnly = true)
    public List<GameResponse> getAllGames() {
        return gameRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public GameResponse getGameBySlug(String slug) {
        Game game = gameRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Game not found with slug: " + slug));
        return mapToResponse(game);
    }

    @Transactional(readOnly = true)
    public Game getGameEntityById(Long id) {
        return gameRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Game not found with id: " + id));
    }

    @Transactional
    public GameResponse createGame(GameRequest request) {
        String baseSlug = generateSlug(request.title());
        String uniqueSlug = baseSlug;
        int counter = 1;
        while (gameRepository.existsBySlug(uniqueSlug)) {
            uniqueSlug = baseSlug + "-" + counter++;
        }

        Game game = Game.builder()
                .title(request.title())
                .slug(uniqueSlug)
                .releaseYear(request.releaseYear())
                .developer(request.developer())
                .genre(request.genre())
                .coverImageUrl(request.coverImageUrl())
                .build();

        Game savedGame = gameRepository.save(game);
        return mapToResponse(savedGame);
    }

    @Transactional
    public GameResponse updateGame(Long id, GameRequest request) {
        Game game = getGameEntityById(id);

        if (!game.getTitle().equals(request.title())) {
            String baseSlug = generateSlug(request.title());
            String uniqueSlug = baseSlug;
            int counter = 1;
            while (gameRepository.existsBySlug(uniqueSlug)) {
                // Ensure we don't conflict with another game's slug
                Game existingWithSlug = gameRepository.findBySlug(uniqueSlug).orElse(null);
                if (existingWithSlug != null && existingWithSlug.getId().equals(id)) {
                    break;
                }
                uniqueSlug = baseSlug + "-" + counter++;
            }
            game.setSlug(uniqueSlug);
        }

        game.setTitle(request.title());
        game.setReleaseYear(request.releaseYear());
        game.setDeveloper(request.developer());
        game.setGenre(request.genre());
        game.setCoverImageUrl(request.coverImageUrl());

        Game updatedGame = gameRepository.save(game);
        return mapToResponse(updatedGame);
    }

    @Transactional
    public void deleteGame(Long id) {
        Game game = getGameEntityById(id);
        gameRepository.delete(game);
    }

    public String generateSlug(String title) {
        if (title == null) {
            return "";
        }
        String normalized = Normalizer.normalize(title, Normalizer.Form.NFD);
        String slug = normalized.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        slug = slug.toLowerCase(Locale.ENGLISH);
        slug = slug.replaceAll("[^a-z0-9\\s-]", "");
        slug = slug.replaceAll("[\\s-]+", "-");
        slug = slug.replaceAll("^-|-$", "");
        return slug.isEmpty() ? "game" : slug;
    }

    public GameResponse mapToResponse(Game game) {
        return new GameResponse(
                game.getId(),
                game.getTitle(),
                game.getSlug(),
                game.getReleaseYear(),
                game.getDeveloper(),
                game.getGenre(),
                game.getCoverImageUrl(),
                game.getCreatedAt()
        );
    }
}
