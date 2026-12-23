# Project Progress — Game Review Backend (`grb`)

## Completed
- [x] Spring Boot 4.2.0 + Java 25 setup & `.properties` profiles (`dev` H2, `prod` Supabase)
- [x] `SecurityConfig` with OAuth2 Resource Server JWT (`ES256` JWS algorithm) + CORS
- [x] JPA Entities & Repositories:
  - `Publisher` (`publishers` table, `name`/`slug`, unique & not null) with `PublisherRepository` & `PublisherService`
  - `Genre` (`genres` table, `name`/`slug`, unique & not null) with `GenreRepository` & `GenreService`
  - `Platform` (`platforms` table, `name`/`slug`, unique & not null) with `PlatformRepository` & `PlatformService`
  - `PlayEnvironment` (`play_environments` table, `name`/`slug`, optional `url`) with `PlayEnvironmentRepository` & `PlayEnvironmentService`
  - `Game` updated with `@ManyToOne Publisher`, `@ManyToMany Set<Genre>` (`game_genres` join table), and `@ManyToMany Set<Platform> originalPlatforms` (`game_original_platforms` join table)
  - `Review` updated with `@ManyToOne PlayEnvironment playedIn` (`play_environment_id` column)
  - `ReviewImage` (`review_images` table, base64 text storage, max ~1MB decoded) with `ReviewImageRepository` & `ReviewImageService`
- [x] DTOs (`PublisherRequest/Response`, `GenreRequest/Response`, `PlatformRequest/Response`, `PlayEnvironmentRequest/Response`, updated `GameRequest/Response`, updated `ReviewRequest/Response`, `ImageUploadRequest/Response`)
- [x] REST Controllers:
  - `/api/publishers` (public GET, admin-only POST/PUT/DELETE)
  - `/api/genres` (public GET, admin-only POST/PUT/DELETE)
  - `/api/platforms` (public GET, admin-only POST/PUT/DELETE)
  - `/api/play-environments` (public GET, admin-only POST/PUT/DELETE)
  - `/api/games` (public GET, admin-only POST/PUT/DELETE with nested publisher, genres, & original platforms)
  - `/api/reviews` (public GET, admin-only POST/PUT/DELETE with nested play environment)
  - `/api/images` (public GET `/{id}`, admin-only POST upload & DELETE `/{id}`)
  - `/api` / `/api/` (public root discovery controller `ApiRootController` returning API metadata and structured map of public GET endpoints)

- [x] Standardized Lookup Routes (`GET /{id}` and `GET /slug/{slug}` for Game, Publisher, Genre, Platform, and PlayEnvironment controllers)
- [x] Swagger / OpenAPI integration (`springdoc-openapi-starter-webmvc-ui` 3.0.0, `OpenApiConfig`, dev profile security config for swagger & api-docs, disabled in `application-prod.properties`) & Bruno API collection
- [x] `GlobalExceptionHandler` and `@Profile("dev")` mock `JwtDecoder`
- [x] Automated integration tests (`ApiIntegrationTest.java`) using `@SpringBootTest`, `@AutoConfigureMockMvc`, and `@ActiveProfiles("dev")` covering:
  - Public GET endpoints (`/api/publishers`, `/api/genres`, `/api/platforms`, `/api/play-environments`, `/api/games`, `/api/reviews`, `/actuator/health`)
  - Bearer token authentication & authorization (`Bearer dev-admin` vs unauthenticated)
  - CRUD operations for publishers, genres, platforms, play environments, games, and reviews
  - `AppUser` entity (`app_users` table) with `UserRole` (`ADMIN`, `REVIEWER`) and `AccountStatus` (`PENDING`, `APPROVED`, `REJECTED`) with time-window expiration (`app.approval.expiration-hours=72`), hourly `@Scheduled` cleanup, and `256x256` Base64 avatar storage & raw image bytes endpoint (`/api/users/{id}/avatar`)
  - User REST endpoints (`POST /api/users/register`, `GET /api/users`, `PATCH /api/users/{id}/approve`, `PATCH /api/users/{id}/reject`, `GET /api/users/me`, `PUT /api/users/me`)
  - Role & Status-Based Security enforcement (`APPROVED` required for `ROLE_ADMIN` / `ROLE_REVIEWER`, `PENDING`/`REJECTED` users restricted)
  - Added optional `completedDate` (`LocalDate`, nullable) field to `Review` entity, DTOs (`ReviewRequest` & `ReviewResponse`), service layer mapping, and updated `ApiIntegrationTest.java`.
  - Supported saving incomplete `Review` drafts (`published = false` with optional `gameId`, `title`, `summary`, `content`, and `rating`, defaulting title to `"Rascunho sem título"`), while strictly enforcing validation when `published = true` (throwing `BadRequestException`).
  - Updated `DevDataSeeder` and expanded `ApiIntegrationTest.java` covering registration, approval workflow, expiration, avatar management, and permissions.
- [x] Updated role-based permissions (`ADMIN` vs `REVIEWER`), review ownership enforcement, and safe deletion alerts:
  - Allowed both `ROLE_ADMIN` and `ROLE_REVIEWER` (`APPROVED`) to `POST` games, publishers, genres, platforms, play-environments, reviews, and images.
  - Restricted `PUT` and `DELETE` on games and metadata strictly to `ROLE_ADMIN` (`403 Forbidden` for reviewers).
  - Allowed both roles on `GET /api/reviews/admin/all`, `PUT /api/reviews/**`, and `DELETE /api/reviews/**` with review ownership enforcement in `ReviewService`.
  - Added `AccessDeniedException` mapped to `403 Forbidden` with Portuguese message (`"Você só pode editar ou excluir suas próprias análises."`).
  - Added clean handling of `DataIntegrityViolationException` in `GlobalExceptionHandler` returning `409 Conflict` with Portuguese message (`"Não é posible excluir este item porque ele está vinculado a jogos ou análises existentes."`).
  - Expanded `ApiIntegrationTest.java` to verify reviewer capabilities, 403 restrictions, admin review visibility, ownership protection, and 409 conflict responses on linked metadata deletion. Passed all tests (`./mvnw test`).
- [x] Local Docker PostgreSQL database (`grb_dev` on `localhost:5432`) with manual idempotent SQL seed script (`scripts/dev-seed.sql`) containing 3 `app_users`, 3 publishers, 4 genres, 4 platforms, 3 play environments (including `"Ship of Harkinian"`), 3 games with joins, and 3 reviews with Markdown content, replacing `DevDataSeeder.java`.
- [x] Configured `application-dev.properties` for local PostgreSQL and `application-test.properties` for fast isolated H2 integration tests (`./mvnw test`).
- [x] Added multi-stage Java 25 `Dockerfile` (`-Xmx350m -XX:+UseSerialGC`) and deployed live to Render (`https://onrender.com`)
- [x] Configured Cron-job.org keep-alive monitor (`/actuator/health`) to prevent free-tier cold starts and DB pausing

## Next Steps
- [ ] Scaffold separate React + TypeScript + Vite frontend repository (`grb-frontend`)
- [ ] Integrate `@supabase/supabase-js` Auth and connect frontend to `https://onrender.com`
- [ ] Deploy React frontend to Vercel and update `CORS_ALLOWED_ORIGINS` on Render
