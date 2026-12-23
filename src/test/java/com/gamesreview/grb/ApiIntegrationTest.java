package com.gamesreview.grb;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gamesreview.grb.dto.*;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Set;
import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@TestPropertySource(locations = "classpath:application-test.properties")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static Long publisherId;
    private static Long genreId;
    private static Long platformId;
    private static Long playEnvironmentId;
    private static Long gameId;
    private static Long reviewId;
    private static Long imageId;

    @Test
    @Order(1)
    void testPublicEndpointsAndHealth() throws Exception {
        mockMvc.perform(get("/api"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Game Review Backend API")))
                .andExpect(jsonPath("$.version", is("1.0.0")))
                .andExpect(jsonPath("$.status", is("UP")))
                .andExpect(jsonPath("$.endpoints", isA(java.util.Map.class)));

        mockMvc.perform(get("/api/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Game Review Backend API")));


        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("UP")));

        mockMvc.perform(get("/api/publishers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", isA(java.util.List.class)));

        mockMvc.perform(get("/api/genres"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", isA(java.util.List.class)));

        mockMvc.perform(get("/api/platforms"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", isA(java.util.List.class)));

        mockMvc.perform(get("/api/play-environments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", isA(java.util.List.class)));

        mockMvc.perform(get("/api/games"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", isA(java.util.List.class)));

        mockMvc.perform(get("/api/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", isA(java.util.List.class)));
    }

    @Test
    @Order(2)
    void testBearerTokenPermissions() throws Exception {
        PublisherRequest pubReq = new PublisherRequest("Nintendo");

        mockMvc.perform(post("/api/publishers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(pubReq)))
                .andExpect(status().isUnauthorized());

        MvcResult result = mockMvc.perform(post("/api/publishers")
                        .header("Authorization", "Bearer dev-admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(pubReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Nintendo")))
                .andReturn();

        PublisherResponse createdPub = objectMapper.readValue(
                result.getResponse().getContentAsString(), PublisherResponse.class);
        publisherId = createdPub.id();
    }

    @Test
    @Order(3)
    void testPublisherCrud() throws Exception {
        mockMvc.perform(get("/api/publishers/{id}", publisherId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Nintendo")))
                .andExpect(jsonPath("$.slug", is("nintendo")));

        mockMvc.perform(get("/api/publishers/slug/nintendo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(publisherId.intValue())));

        PublisherRequest updateReq = new PublisherRequest("Capcom");
        mockMvc.perform(put("/api/publishers/{id}", publisherId)
                        .header("Authorization", "Bearer dev-admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Capcom")));
    }

    @Test
    @Order(4)
    void testGenreCrud() throws Exception {
        GenreRequest genreReq = new GenreRequest("Action RPG");

        MvcResult result = mockMvc.perform(post("/api/genres")
                        .header("Authorization", "Bearer dev-admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(genreReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Action RPG")))
                .andReturn();

        GenreResponse createdGenre = objectMapper.readValue(
                result.getResponse().getContentAsString(), GenreResponse.class);
        genreId = createdGenre.id();

        mockMvc.perform(get("/api/genres/{id}", genreId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Action RPG")));

        mockMvc.perform(get("/api/genres/slug/action-rpg"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(genreId.intValue())));

        GenreRequest updateReq = new GenreRequest("Action Adventure");
        mockMvc.perform(put("/api/genres/{id}", genreId)
                        .header("Authorization", "Bearer dev-admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Action Adventure")));
    }

    @Test
    @Order(5)
    void testPlatformAndPlayEnvironmentCrud() throws Exception {
        PlatformRequest platformReq = new PlatformRequest("Nintendo Switch");
        MvcResult pResult = mockMvc.perform(post("/api/platforms")
                        .header("Authorization", "Bearer dev-admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(platformReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Nintendo Switch")))
                .andReturn();

        PlatformResponse createdPlatform = objectMapper.readValue(
                pResult.getResponse().getContentAsString(), PlatformResponse.class);
        platformId = createdPlatform.id();

        mockMvc.perform(get("/api/platforms/{id}", platformId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slug", is("nintendo-switch")));

        mockMvc.perform(get("/api/platforms/slug/nintendo-switch"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(platformId.intValue())));

        PlayEnvironmentRequest peReq = new PlayEnvironmentRequest("Steam Deck OLED", "https://store.steampowered.com/");
        MvcResult peResult = mockMvc.perform(post("/api/play-environments")
                        .header("Authorization", "Bearer dev-admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(peReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Steam Deck OLED")))
                .andExpect(jsonPath("$.url", is("https://store.steampowered.com/")))
                .andReturn();

        PlayEnvironmentResponse createdPe = objectMapper.readValue(
                peResult.getResponse().getContentAsString(), PlayEnvironmentResponse.class);
        playEnvironmentId = createdPe.id();

        mockMvc.perform(get("/api/play-environments/{id}", playEnvironmentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slug", is("steam-deck-oled")));

        mockMvc.perform(get("/api/play-environments/slug/steam-deck-oled"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(playEnvironmentId.intValue())));
    }

    @Test
    @Order(6)
    void testGameCrud() throws Exception {
        Set<Long> genreIds = new java.util.HashSet<>();
        genreIds.add(genreId);

        Set<Long> platformIds = new java.util.HashSet<>();
        platformIds.add(platformId);

        GameRequest gameReq = new GameRequest(
                "The Legend of Zelda",
                2023,
                publisherId,
                genreIds,
                platformIds,
                "https://example.com/zelda.jpg"
        );

        MvcResult result = mockMvc.perform(post("/api/games")
                        .header("Authorization", "Bearer dev-admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(gameReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title", is("The Legend of Zelda")))
                .andExpect(jsonPath("$.releaseYear", is(2023)))
                .andExpect(jsonPath("$.originalPlatforms", not(empty())))
                .andReturn();

        GameResponse createdGame = objectMapper.readValue(
                result.getResponse().getContentAsString(), GameResponse.class);
        gameId = createdGame.id();

        mockMvc.perform(get("/api/games/{id}", gameId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("The Legend of Zelda")));

        mockMvc.perform(get("/api/games/slug/the-legend-of-zelda"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(gameId.intValue())));

        GameRequest updateReq = new GameRequest(
                "The Legend of Zelda: Tears of the Kingdom",
                2023,
                publisherId,
                genreIds,
                platformIds,
                "https://example.com/totk.jpg"
        );
        mockMvc.perform(put("/api/games/{id}", gameId)
                        .header("Authorization", "Bearer dev-admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("The Legend of Zelda: Tears of the Kingdom")));
    }

    @Test
    @Order(7)
    void testReviewCrud() throws Exception {
        // Test draft review with null gameId and null completedDate
        ReviewRequest draftReq = new ReviewRequest(
                null,
                "Draft Review",
                "A summary of draft.",
                "Content of draft...",
                null,
                null,
                null,
                false
        );

        mockMvc.perform(post("/api/reviews")
                        .header("Authorization", "Bearer dev-admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(draftReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title", is("Draft Review")))
                .andExpect(jsonPath("$.gameId", nullValue()))
                .andExpect(jsonPath("$.completedDate", nullValue()))
                .andExpect(jsonPath("$.published", is(false)));

        LocalDate completedDate = LocalDate.of(2026, 6, 15);
        ReviewRequest reviewReq = new ReviewRequest(
                gameId,
                "Masterpiece!",
                "An amazing game with incredible exploration.",
                "Full content of the review goes here...",
                10,
                playEnvironmentId,
                completedDate,
                true
        );

        MvcResult result = mockMvc.perform(post("/api/reviews")
                        .header("Authorization", "Bearer dev-admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reviewReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title", is("Masterpiece!")))
                .andExpect(jsonPath("$.rating", is(10)))
                .andExpect(jsonPath("$.playedIn.id", is(playEnvironmentId.intValue())))
                .andExpect(jsonPath("$.completedDate", is("2026-06-15")))
                .andExpect(jsonPath("$.published", is(true)))
                .andReturn();

        ReviewResponse createdReview = objectMapper.readValue(
                result.getResponse().getContentAsString(), ReviewResponse.class);
        reviewId = createdReview.id();

        mockMvc.perform(get("/api/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", not(empty())));

        mockMvc.perform(get("/api/reviews/{id}", reviewId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Masterpiece!")))
                .andExpect(jsonPath("$.completedDate", is("2026-06-15")));

        mockMvc.perform(get("/api/reviews/game/{gameId}", gameId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", not(empty())));

        mockMvc.perform(get("/api/reviews/admin/all")
                        .header("Authorization", "Bearer dev-admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", not(empty())));

        LocalDate updatedCompletedDate = LocalDate.of(2026, 6, 20);
        ReviewRequest updateReq = new ReviewRequest(
                gameId,
                "Absolute Masterpiece!",
                "An updated summary.",
                "Updated full content...",
                10,
                playEnvironmentId,
                updatedCompletedDate,
                true
        );
        mockMvc.perform(put("/api/reviews/{id}", reviewId)
                        .header("Authorization", "Bearer dev-admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Absolute Masterpiece!")))
                .andExpect(jsonPath("$.completedDate", is("2026-06-20")));
    }

    @Test
    @Order(8)
    void testImageUploadAndRetrieval() throws Exception {
        String tinyGifBase64 = "R0lGODlhAQABAIAAAAAAAP///yH5BAEAAAAALAAAAAABAAEAAAIBRAA7";

        ReviewImageUploadRequest uploadReq = new ReviewImageUploadRequest(
                "test-image.gif",
                "image/gif",
                tinyGifBase64
        );

        MvcResult result = mockMvc.perform(post("/api/images")
                        .header("Authorization", "Bearer dev-admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(uploadReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fileName", is("test-image.gif")))
                .andExpect(jsonPath("$.url", startsWith("/api/images/")))
                .andReturn();

        ReviewImageUploadResponse uploadResp = objectMapper.readValue(
                result.getResponse().getContentAsString(), ReviewImageUploadResponse.class);
        imageId = uploadResp.id();

        mockMvc.perform(get("/api/images/{id}", imageId))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/gif"))
                .andExpect(content().bytes(java.util.Base64.getDecoder().decode(tinyGifBase64)));

        mockMvc.perform(delete("/api/images/{id}", imageId)
                        .header("Authorization", "Bearer dev-admin"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/images/{id}", imageId))
                .andExpect(status().isNotFound());
    }

    @Test
    @Order(85)
    void testUserRegistrationAndApprovalWorkflow() throws Exception {
        // 1. Pending registration (dev-reviewer)
        mockMvc.perform(post("/api/users/register")
                        .header("Authorization", "Bearer dev-reviewer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("PENDING")))
                .andExpect(jsonPath("$.role", is("REVIEWER")))
                .andExpect(jsonPath("$.expiresAt", notNullValue()));

        // 2. Pending user (dev-pending) trying user listing (admin endpoint) -> should be 403 Forbidden
        mockMvc.perform(get("/api/users")
                        .header("Authorization", "Bearer dev-pending"))
                .andExpect(status().isForbidden());

        // 3. Admin lists users (filterable by ?status=PENDING)
        MvcResult usersResult = mockMvc.perform(get("/api/users")
                        .param("status", "PENDING")
                        .header("Authorization", "Bearer dev-admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", not(empty())))
                .andReturn();

        // Get ID of the pending user
        var userList = objectMapper.readValue(
                usersResult.getResponse().getContentAsString(),
                new com.fasterxml.jackson.core.type.TypeReference<java.util.List<UserResponse>>() {}
        );
        Long pendingUserId = userList.stream()
                .filter(u -> "reviewer@grb.local".equals(u.email()))
                .findFirst()
                .map(UserResponse::id)
                .orElse(null);

        if (pendingUserId != null) {
            // 4. Admin approves user
            mockMvc.perform(patch("/api/users/{id}/approve", pendingUserId)
                            .header("Authorization", "Bearer dev-admin"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status", is("APPROVED")))
                    .andExpect(jsonPath("$.expiresAt", nullValue()));
        }

        // 5. Now approved reviewer can make review/image requests
        // Update user profile with avatar base64
        String tinyGifBase64 = "R0lGODlhAQABAIAAAAAAAP///yH5BAEAAAAALAAAAAABAAEAAAIBRAA7";
        UserProfileUpdateRequest updateReq = new UserProfileUpdateRequest(
                "UpdatedReviewerName",
                "Updated bio description",
                tinyGifBase64,
                "image/gif"
        );

        mockMvc.perform(put("/api/users/me")
                        .header("Authorization", "Bearer dev-reviewer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username", is("UpdatedReviewerName")))
                .andExpect(jsonPath("$.bio", is("Updated bio description")))
                .andExpect(jsonPath("$.avatarUrl", startsWith("/api/users/")));

        // 6. Test avatar retrieval endpoint
        // Find user ID for reviewer@grb.local
        MvcResult meResult = mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer dev-reviewer"))
                .andExpect(status().isOk())
                .andReturn();
        UserResponse meResp = objectMapper.readValue(meResult.getResponse().getContentAsString(), UserResponse.class);

        mockMvc.perform(get("/api/users/{id}/avatar", meResp.id()))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/gif"))
                .andExpect(content().bytes(java.util.Base64.getDecoder().decode(tinyGifBase64)));
    }


    @Test
    @Order(86)
    void testReviewerPermissionsAndAdminVisibility() throws Exception {
        // 1. Reviewer can POST games and publishers
        PublisherRequest reviewerPubReq = new PublisherRequest("Sega");
        MvcResult pubResult = mockMvc.perform(post("/api/publishers")
                        .header("Authorization", "Bearer dev-reviewer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reviewerPubReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Sega")))
                .andReturn();
        PublisherResponse revPub = objectMapper.readValue(pubResult.getResponse().getContentAsString(), PublisherResponse.class);

        // 2. Reviewer gets 403 on PUT/DELETE games and metadata
        mockMvc.perform(put("/api/publishers/{id}", revPub.id())
                        .header("Authorization", "Bearer dev-reviewer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new PublisherRequest("Sega Updated"))))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/publishers/{id}", revPub.id())
                        .header("Authorization", "Bearer dev-reviewer"))
                .andExpect(status().isForbidden());

        // 3. Reviewer creates a review
        ReviewRequest revReviewReq = new ReviewRequest(
                null,
                "Reviewer Review",
                "Summary",
                "Content",
                8,
                null,
                null,
                true
        );
        MvcResult revReviewResult = mockMvc.perform(post("/api/reviews")
                        .header("Authorization", "Bearer dev-reviewer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(revReviewReq)))
                .andExpect(status().isCreated())
                .andReturn();
        ReviewResponse createdRevReview = objectMapper.readValue(revReviewResult.getResponse().getContentAsString(), ReviewResponse.class);

        // 4. Admin creates another review
        ReviewRequest adminReviewReq = new ReviewRequest(
                null,
                "Admin Review",
                "Summary",
                "Content",
                9,
                null,
                null,
                true
        );
        MvcResult adminReviewResult = mockMvc.perform(post("/api/reviews")
                        .header("Authorization", "Bearer dev-admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(adminReviewReq)))
                .andExpect(status().isCreated())
                .andReturn();
        ReviewResponse createdAdminReview = objectMapper.readValue(adminReviewResult.getResponse().getContentAsString(), ReviewResponse.class);

        // 5. Reviewer sees only own reviews in /api/reviews/admin/all
        mockMvc.perform(get("/api/reviews/admin/all")
                        .header("Authorization", "Bearer dev-reviewer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("Reviewer Review")));

        // 6. Admin sees everyone's reviews in /api/reviews/admin/all
        mockMvc.perform(get("/api/reviews/admin/all")
                        .header("Authorization", "Bearer dev-admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))));

        // 7. Reviewer gets 403 when trying to edit/delete admin's review
        mockMvc.perform(put("/api/reviews/{id}", createdAdminReview.id())
                        .header("Authorization", "Bearer dev-reviewer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(revReviewReq)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message", containsString("Você só pode editar ou excluir suas próprias análises")));

        mockMvc.perform(delete("/api/reviews/{id}", createdAdminReview.id())
                        .header("Authorization", "Bearer dev-reviewer"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message", containsString("Você só pode editar ou excluir suas próprias análises")));

        // 8. Attempting to delete metadata linked to existing game returns 409 Conflict with Portuguese message
        mockMvc.perform(delete("/api/publishers/{id}", publisherId)
                        .header("Authorization", "Bearer dev-admin"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", is("Não é possível excluir este item porque ele está vinculado a jogos ou análises existentes.")));

        // Clean up reviews created in this test
        mockMvc.perform(delete("/api/reviews/{id}", createdRevReview.id())
                        .header("Authorization", "Bearer dev-reviewer"))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/reviews/{id}", createdAdminReview.id())
                        .header("Authorization", "Bearer dev-admin"))
                .andExpect(status().isNoContent());

        // Delete unlinked Sega publisher as admin
        mockMvc.perform(delete("/api/publishers/{id}", revPub.id())
                        .header("Authorization", "Bearer dev-admin"))
                .andExpect(status().isNoContent());
    }

    @Test
    @Order(90)
    void testCleanupDeletions() throws Exception {
        mockMvc.perform(delete("/api/reviews/{id}", reviewId)
                        .header("Authorization", "Bearer dev-admin"))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/games/{id}", gameId)
                        .header("Authorization", "Bearer dev-admin"))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/platforms/{id}", platformId)
                        .header("Authorization", "Bearer dev-admin"))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/play-environments/{id}", playEnvironmentId)
                        .header("Authorization", "Bearer dev-admin"))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/genres/{id}", genreId)
                        .header("Authorization", "Bearer dev-admin"))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/publishers/{id}", publisherId)
                        .header("Authorization", "Bearer dev-admin"))
                .andExpect(status().isNoContent());
    }
}
