package com.gamesreview.grb.config;

import com.gamesreview.grb.dto.*;
import com.gamesreview.grb.repository.PublisherRepository;
import com.gamesreview.grb.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@Profile("dev")
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
@RequiredArgsConstructor
@Slf4j
public class DevDataSeeder implements CommandLineRunner {

    private final PublisherRepository publisherRepository;
    private final PublisherService publisherService;
    private final GenreService genreService;
    private final PlatformService platformService;
    private final PlayEnvironmentService playEnvironmentService;
    private final GameService gameService;
    private final ReviewService reviewService;

    @Override
    public void run(String... args) {
        if (publisherRepository.count() == 0) {
            log.info("Seeding development database with sample data...");

            // 1. Seed Publishers
            PublisherResponse nintendo = publisherService.createPublisher(new PublisherRequest("Nintendo"));
            PublisherResponse sandfall = publisherService.createPublisher(new PublisherRequest("Sandfall Interactive"));
            PublisherResponse capcom = publisherService.createPublisher(new PublisherRequest("Capcom"));

            // 2. Seed Genres
            GenreResponse actionAdventure = genreService.createGenre(new GenreRequest("Action-Adventure"));
            GenreResponse rpg = genreService.createGenre(new GenreRequest("RPG"));
            GenreResponse survivalHorror = genreService.createGenre(new GenreRequest("Survival Horror"));
            GenreResponse platformer = genreService.createGenre(new GenreRequest("Platformer"));

            // 3. Seed Platforms
            PlatformResponse n64 = platformService.createPlatform(new PlatformRequest("Nintendo 64"));
            PlatformResponse pc = platformService.createPlatform(new PlatformRequest("PC"));
            PlatformResponse ps5 = platformService.createPlatform(new PlatformRequest("PlayStation 5"));
            PlatformResponse snes = platformService.createPlatform(new PlatformRequest("Super Nintendo"));

            // 4. Seed PlayEnvironments
            PlayEnvironmentResponse shipOfHarkinian = playEnvironmentService.createPlayEnvironment(
                    new PlayEnvironmentRequest("Ship of Harkinian", "https://www.shipofharkinian.com")
            );
            PlayEnvironmentResponse ps5Native = playEnvironmentService.createPlayEnvironment(
                    new PlayEnvironmentRequest("PlayStation 5", null)
            );
            PlayEnvironmentResponse retroArch = playEnvironmentService.createPlayEnvironment(
                    new PlayEnvironmentRequest("RetroArch (bsnes)", "https://www.retroarch.com")
            );

            // 5. Seed Games
            GameResponse game1 = gameService.createGame(new GameRequest(
                    "The Legend of Zelda: Ocarina of Time",
                    1998,
                    nintendo.id(),
                    Set.of(actionAdventure.id()),
                    Set.of(n64.id()),
                    "https://example.com/oot.jpg"
            ));

            GameResponse game2 = gameService.createGame(new GameRequest(
                    "Clair Obscur: Expedition 33",
                    2025,
                    sandfall.id(),
                    Set.of(rpg.id()),
                    Set.of(pc.id(), ps5.id()),
                    "https://example.com/exp33.jpg"
            ));

            GameResponse game3 = gameService.createGame(new GameRequest(
                    "Resident Evil 4",
                    2005,
                    capcom.id(),
                    Set.of(survivalHorror.id(), actionAdventure.id()),
                    Set.of(n64.id(), ps5.id()), // or other original platform combo
                    "https://example.com/re4.jpg"
            ));

            // 6. Seed Reviews (2 published, 1 draft)
            reviewService.createReview(new ReviewRequest(
                    game1.id(),
                    "Timeless Masterpiece",
                    "A landmark adventure that defined 3D action games.",
                    "The Legend of Zelda: Ocarina of Time remains an absolute pinnacle of game design, offering brilliant dungeon progression and unforgettable atmosphere.",
                    10,
                    shipOfHarkinian.id(),
                    true
            ));

            reviewService.createReview(new ReviewRequest(
                    game2.id(),
                    "Breathtaking Turn-Based Ambition",
                    "An incredible debut combining reactive turn-based combat with stunning art direction.",
                    "Expedition 33 pushes the envelope for what turn-based RPGs can achieve on modern hardware with gorgeous Unreal Engine 5 visuals.",
                    9,
                    ps5Native.id(),
                    true
            ));

            reviewService.createReview(new ReviewRequest(
                    game3.id(),
                    "Draft Review: Replaying on RetroArch",
                    "Initial thoughts revisiting the classic survival horror classic.",
                    "Checking out graphical filters and controls. Will expand on performance notes once finished.",
                    8,
                    retroArch.id(),
                    false
            ));

            log.info("Development database seeding completed successfully!");
        } else {
            log.info("Development database already seeded. Skipping data seeder.");
        }
    }
}
