# Project Rules & Architecture: Game Review Backend (grb)

## Tech Stack
- **Java:** 25 (use modern Java features like `record` for DTOs and pattern matching where clean).
- **Framework:** Spring Boot 4.2.0 (`com.gamesreview.grb`), Maven.
- **Libraries:** Spring Web, Spring Data JPA, Spring Security, OAuth2 Resource Server, Jakarta Validation, Lombok, Actuator.
- **Configuration:** Strictly `.properties` files (`application.properties`, `application-dev.properties`, `application-prod.properties`). **Never generate YAML files.**
- **Database:** H2 (`dev` profile with `create-drop`) and Supabase PostgreSQL (`prod` profile with `update`). **No Flyway/Liquibase.**

## Authentication & Authorization
- Decoupled architecture: Frontend (React) authenticates via **Supabase Auth** and sends `Authorization: Bearer <JWT>`.
- Spring acts as an **OAuth2 Resource Server** validating Supabase JWTs via `jwk-set-uri`.
- Public endpoints: All `GET /api/**` routes and `/actuator/health` are publicly readable.
- Protected endpoints: `POST`, `PUT`, `DELETE` require a valid JWT **and** must match the configured admin user claim (`app.admin.email` or `sub` UUID).
- Dev convenience: Provide a clean way to test locally in `dev` profile without needing a live internet connection to Supabase.

## Code Conventions
- Package structure: `config`, `controller`, `service`, `repository`, `entity`, `dto`, `exception`.
- Never expose `@Entity` classes directly in `@RestController` responses—always map to Java `record` DTOs.
- Use constructor injection (`@RequiredArgsConstructor` from Lombok) instead of field `@Autowired`.
