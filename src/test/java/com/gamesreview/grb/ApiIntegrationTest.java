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

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@TestPropertySource(properties = "app.seed.enabled=false")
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
        ReviewRequest reviewReq = new ReviewRequest(
                gameId,
                "Masterpiece!",
                "An amazing game with incredible exploration.",
                "Full content of the review goes here...",
                10,
                playEnvironmentId,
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
                .andExpect(jsonPath("$.title", is("Masterpiece!")));

        mockMvc.perform(get("/api/reviews/game/{gameId}", gameId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", not(empty())));

        mockMvc.perform(get("/api/reviews/admin/all")
                        .header("Authorization", "Bearer dev-admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", not(empty())));

        ReviewRequest updateReq = new ReviewRequest(
                gameId,
                "Absolute Masterpiece!",
                "An updated summary.",
                "Updated full content...",
                10,
                playEnvironmentId,
                true
        );
        mockMvc.perform(put("/api/reviews/{id}", reviewId)
                        .header("Authorization", "Bearer dev-admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Absolute Masterpiece!")));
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
    @Order(9)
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
