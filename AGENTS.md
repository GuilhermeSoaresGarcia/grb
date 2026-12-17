# Project Rules & Architecture: Game Review Backend (grb)

## Tech Stack
- **Java:** 25 (use modern Java features like `record` for DTOs and pattern matching where clean).
- **Framework:** Spring Boot 4.2.0 (`com.gamesreview.grb`), Maven.
- **Libraries:** Spring Web, Spring Data JPA, Spring Security, OAuth2 Resource Server, Jakarta Validation, Lombok, Actuator, SpringDoc OpenAPI (`3.0.x`).
- **Configuration:** Strictly `.properties` files (`application.properties`, `application-dev.properties`, `application-prod.properties`). **Never generate YAML files.**
- **Database:** H2 (`dev` profile with `create-drop`) and Supabase PostgreSQL via Transaction Pooler (`prod` profile with `update` and `?prepareThreshold=0`). **No Flyway/Liquibase.** **Never create a Java CommandLineRunner/ApplicationRunner data seeder; local dev uses persistent Docker PostgreSQL (`grb_dev` on `localhost:5432`) and manual SQL seed script (`scripts/dev-seed.sql`).**
- **Deployment:** Multi-stage Java 25 `Dockerfile` (`-Xmx350m -XX:+UseSerialGC`) hosted on Render (`https://onrender.com`).

## Authentication & Authorization
- Decoupled architecture: Frontend (React) authenticates via **Supabase Auth** and sends `Authorization: Bearer <JWT>`.
- Spring acts as an **OAuth2 Resource Server** validating Supabase JWTs (`ES256` JWS algorithm) via `jwk-set-uri`.
- Public endpoints: `GET /api/**` (except `/api/reviews/admin/all`) and `/actuator/health` are publicly readable. Swagger UI (`/swagger-ui/**`, `/v3/api-docs/**`) is enabled only in `dev`.
- Protected endpoints: `POST`, `PUT`, `DELETE`, and `GET /api/reviews/admin/all` require a valid JWT **and** must match `app.admin.email`.
- Dev convenience: `@Profile("dev")` mock `JwtDecoder` accepts `Authorization: Bearer dev-admin` for offline testing.

## Code Conventions
- Package structure: `config`, `controller`, `service`, `repository`, `entity`, `dto`, `exception`.
- Lookup entities (`Publisher`, `Genre`, `Platform`, `PlayEnvironment`) and `Game` expose both `GET /{id}` and `GET /slug/{slug}` endpoints with auto-generated unique kebab-case slugs.
- Never expose `@Entity` classes directly in `@RestController` responses—always map to Java `record` DTOs.
- Use constructor injection (`@RequiredArgsConstructor` from Lombok) instead of field `@Autowired`.
- Keep `ApiIntegrationTest.java` passing (`./mvnw test`) whenever adding or modifying endpoints.
