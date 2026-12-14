package com.gamesreview.grb.service;

import com.gamesreview.grb.dto.GameRequest;
import com.gamesreview.grb.dto.GameResponse;
import com.gamesreview.grb.entity.Game;
import com.gamesreview.grb.entity.Genre;
import com.gamesreview.grb.entity.Publisher;
import com.gamesreview.grb.entity.Platform;
import com.gamesreview.grb.exception.ResourceNotFoundException;
import com.gamesreview.grb.repository.GameRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GameService {

    private final GameRepository gameRepository;
    private final PublisherService publisherService;
    private final GenreService genreService;
    private final PlatformService platformService;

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

        Publisher publisher = publisherService.getPublisherEntityById(request.publisherId());
        Set<Genre> genres = new HashSet<>();
        if (request.genreIds() != null) {
            for (Long genreId : request.genreIds()) {
                genres.add(genreService.getGenreEntityById(genreId));
            }
        }

        Set<Platform> originalPlatforms = new HashSet<>();
        if (request.originalPlatformIds() != null) {
            for (Long platformId : request.originalPlatformIds()) {
                originalPlatforms.add(platformService.getPlatformEntityById(platformId));
            }
        }

        Game game = Game.builder()
                .title(request.title())
                .slug(uniqueSlug)
                .releaseYear(request.releaseYear())
                .publisher(publisher)
                .genres(genres)
                .originalPlatforms(originalPlatforms)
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
                Game existingWithSlug = gameRepository.findBySlug(uniqueSlug).orElse(null);
                if (existingWithSlug != null && existingWithSlug.getId().equals(id)) {
                    break;
                }
                uniqueSlug = baseSlug + "-" + counter++;
            }
            game.setSlug(uniqueSlug);
        }

        Publisher publisher = publisherService.getPublisherEntityById(request.publisherId());
        Set<Genre> genres = new HashSet<>();
        if (request.genreIds() != null) {
            for (Long genreId : request.genreIds()) {
                genres.add(genreService.getGenreEntityById(genreId));
            }
        }

        Set<Platform> originalPlatforms = new HashSet<>();
        if (request.originalPlatformIds() != null) {
            for (Long platformId : request.originalPlatformIds()) {
                originalPlatforms.add(platformService.getPlatformEntityById(platformId));
            }
        }

        game.setTitle(request.title());
        game.setReleaseYear(request.releaseYear());
        game.setPublisher(publisher);
        game.setGenres(genres);
        game.setOriginalPlatforms(originalPlatforms);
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
                publisherService.mapToResponse(game.getPublisher()),
                game.getGenres().stream()
                        .map(genreService::mapToResponse)
                        .collect(Collectors.toList()),
                game.getOriginalPlatforms().stream()
                        .map(platformService::mapToResponse)
                        .collect(Collectors.toList()),
                game.getCoverImageUrl(),
                game.getCreatedAt()
        );
    }
}

