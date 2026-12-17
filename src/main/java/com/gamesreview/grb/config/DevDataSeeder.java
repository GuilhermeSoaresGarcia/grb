package com.gamesreview.grb.config;

import com.gamesreview.grb.dto.*;
import com.gamesreview.grb.entity.AccountStatus;
import com.gamesreview.grb.entity.AppUser;
import com.gamesreview.grb.entity.UserRole;
import com.gamesreview.grb.repository.AppUserRepository;
import com.gamesreview.grb.repository.PublisherRepository;
import com.gamesreview.grb.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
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
    private final AppUserRepository appUserRepository;

    @Value("${app.admin.email:admin@gamesreview.com}")
    private String adminEmail;

    @Override
    public void run(String... args) {
        if (publisherRepository.count() == 0) {
            log.info("Seeding development database with sample data & users...");

            appUserRepository.findByEmail(adminEmail).orElseGet(() ->
                    appUserRepository.save(AppUser.builder()
                            .email(adminEmail)
                            .username("Guilherme")
                            .bio("Lead developer & admin of Game Review Backend.")
                            .role(UserRole.ADMIN)
                            .status(AccountStatus.APPROVED)
                            .build())
            );

            appUserRepository.findByEmail("reviewer@grb.local").orElseGet(() ->
                    appUserRepository.save(AppUser.builder()
                            .email("reviewer@grb.local")
                            .username("ReviewerJane")
                            .bio("Passionate RPG reviewer and gaming enthusiast.")
                            .role(UserRole.REVIEWER)
                            .status(AccountStatus.APPROVED)
                            .build())
            );

            appUserRepository.findByEmail("pending@grb.local").orElseGet(() ->
                    appUserRepository.save(AppUser.builder()
                            .email("pending@grb.local")
                            .username("PendingApplicant")
                            .bio("Waiting for admin approval.")
                            .role(UserRole.REVIEWER)
                            .status(AccountStatus.PENDING)
                            .expiresAt(Instant.now().plusSeconds(259200))
                            .build())
            );

            log.info("Development database and user seeding completed successfully!");
        } else {
            log.info("Development database already seeded. Skipping data seeder.");
        }
    }
}
