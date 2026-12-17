-- scripts/dev-seed.sql
-- Idempotent development seed script for PostgreSQL (grb_dev)

-- 1. App Users
INSERT INTO app_users (id, email, username, bio, avatar_base64, avatar_content_type, role, status, expires_at, created_at)
VALUES 
(1, 'dev-admin@grb.local', 'Guilherme', 'Lead developer & admin of Game Review Backend.', NULL, NULL, 'ADMIN', 'APPROVED', NULL, CURRENT_TIMESTAMP),
(2, 'reviewer@grb.local', 'ReviewerJane', 'Passionate RPG reviewer and gaming enthusiast.', NULL, NULL, 'REVIEWER', 'APPROVED', NULL, CURRENT_TIMESTAMP),
(3, 'pending@grb.local', 'PendingApplicant', 'Waiting for admin approval.', NULL, NULL, 'REVIEWER', 'PENDING', CURRENT_TIMESTAMP + INTERVAL '72 hours', CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET email = EXCLUDED.email, username = EXCLUDED.username;

SELECT setval(pg_get_serial_sequence('app_users', 'id'), COALESCE((SELECT MAX(id) FROM app_users), 1), true);

-- 2. Publishers
INSERT INTO publishers (id, name, slug, created_at)
VALUES 
(1, 'Nintendo', 'nintendo', CURRENT_TIMESTAMP),
(2, 'Capcom', 'capcom', CURRENT_TIMESTAMP),
(3, 'FromSoftware', 'fromsoftware', CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, slug = EXCLUDED.slug;

SELECT setval(pg_get_serial_sequence('publishers', 'id'), COALESCE((SELECT MAX(id) FROM publishers), 1), true);

-- 3. Genres
INSERT INTO genres (id, name, slug, created_at)
VALUES 
(1, 'Action RPG', 'action-rpg', CURRENT_TIMESTAMP),
(2, 'Platformer', 'platformer', CURRENT_TIMESTAMP),
(3, 'Survival Horror', 'survival-horror', CURRENT_TIMESTAMP),
(4, 'Action Adventure', 'action-adventure', CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, slug = EXCLUDED.slug;

SELECT setval(pg_get_serial_sequence('genres', 'id'), COALESCE((SELECT MAX(id) FROM genres), 1), true);

-- 4. Platforms
INSERT INTO platforms (id, name, slug, created_at)
VALUES 
(1, 'Nintendo Switch', 'nintendo-switch', CURRENT_TIMESTAMP),
(2, 'PC', 'pc', CURRENT_TIMESTAMP),
(3, 'Steam Deck', 'steam-deck', CURRENT_TIMESTAMP),
(4, 'PlayStation 5', 'playstation-5', CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, slug = EXCLUDED.slug;

SELECT setval(pg_get_serial_sequence('platforms', 'id'), COALESCE((SELECT MAX(id) FROM platforms), 1), true);


-- 5. Play Environments
INSERT INTO play_environments (id, name, slug, url, created_at)
VALUES 
(1, 'Ship of Harkinian', 'ship-of-harkinian', 'https://github.com/HarbourMasters/Shipwright', CURRENT_TIMESTAMP),
(2, 'Steam Deck OLED', 'steam-deck-oled', 'https://store.steampowered.com/', CURRENT_TIMESTAMP),
(3, 'Nintendo Switch Handheld', 'nintendo-switch-handheld', NULL, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, slug = EXCLUDED.slug, url = EXCLUDED.url;

SELECT setval(pg_get_serial_sequence('play_environments', 'id'), COALESCE((SELECT MAX(id) FROM play_environments), 1), true);

-- 6. Games
INSERT INTO games (id, title, slug, release_year, publisher_id, cover_image_url, created_at)
VALUES 
(1, 'The Legend of Zelda: Tears of the Kingdom', 'the-legend-of-zelda-tears-of-the-kingdom', 2023, 1, 'https://example.com/totk.jpg', CURRENT_TIMESTAMP),
(2, 'Resident Evil 4 Remake', 'resident-evil-4-remake', 2023, 2, 'https://example.com/re4.jpg', CURRENT_TIMESTAMP),
(3, 'Elden Ring', 'elden-ring', 2022, 3, 'https://example.com/eldenring.jpg', CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET title = EXCLUDED.title, slug = EXCLUDED.slug;

SELECT setval(pg_get_serial_sequence('games', 'id'), COALESCE((SELECT MAX(id) FROM games), 1), true);

-- 7. Game Genres Join Table
INSERT INTO game_genres (game_id, genre_id)
VALUES 
(1, 4),
(2, 3),
(3, 1)
ON CONFLICT DO NOTHING;

-- 8. Game Original Platforms Join Table
INSERT INTO game_original_platforms (game_id, platform_id)
VALUES 
(1, 1),
(2, 2),
(3, 4)
ON CONFLICT DO NOTHING;

-- 9. Reviews (with multi-paragraph \n\n Markdown content)
INSERT INTO reviews (id, game_id, author_id, title, summary, content, rating, play_environment_id, published, created_at, updated_at)
VALUES 
(
    1, 1, 1, 
    'A Monumental Triumph in Open-World Design', 
    'Tears of the Kingdom expands upon Breath of the Wild in unimaginable ways.', 
    'The Legend of Zelda: Tears of the Kingdom is a masterclass in emergent gameplay and player freedom.\n\nBy introducing the Ultrahand and Fuse mechanics, Nintendo has turned Hyrule into a boundless sandbox of creativity and experimentation.\n\nEvery mountain peak, cave system, and floating island invites curiosity, rewarding the player with breathtaking vistas and unforgettable discoveries.', 
    10, 3, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
),
(
    2, 2, 2, 
    'A Masterclass in Modern Horror Remakes', 
    'Capcom successfully reimagines a legendary classic without losing its soul.', 
    'Resident Evil 4 Remake balances tense survival horror action with tight, modernized controls.\n\nThe atmosphere is thick with dread throughout the village and castle segments, while redesigned combat mechanics make every shot count.\n\nIt stands shoulder to shoulder with the original while carving out its own distinct identity.', 
    9, 2, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
),
(
    3, 3, 1, 
    'The Pinnacle of the Soulsborne Formula', 
    'FromSoftware delivers their most ambitious and breathtaking dark fantasy epic yet.', 
    'Elden Ring takes the rigorous, deliberate combat of Dark Souls and places it inside a magnificent, seamless open world.\n\nThe Lands Between are brimming with secrets, punishing bosses, and rich lore penned in collaboration with George R.R. Martin.\n\nExploration is endlessly rewarding, cementing this title as one of the greatest games of all time.', 
    10, 2, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
)
ON CONFLICT (id) DO UPDATE SET title = EXCLUDED.title, content = EXCLUDED.content;

SELECT setval(pg_get_serial_sequence('reviews', 'id'), COALESCE((SELECT MAX(id) FROM reviews), 1), true);
