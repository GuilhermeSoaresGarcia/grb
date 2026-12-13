# Project Progress — Game Review Backend (`grb`)

## Completed
- [x] Spring Boot 4.2.0 + Java 25 setup & `.properties` profiles (`dev` H2, `prod` Supabase)
- [x] `SecurityConfig` with OAuth2 Resource Server JWT + CORS
- [x] `Game` & `Review` JPA entities + repositories
- [x] DTOs, Services, REST Controllers, GlobalExceptionHandler, and `@Profile("dev")` mock `JwtDecoder`

## Next Steps
- [ ] Verify all CRUD & auth endpoints in Bruno (`dev` profile)
- [ ] Add automated integration tests (`@SpringBootTest` / `MockMvc`) for public vs. admin endpoints
- [ ] Set up Supabase project (PostgreSQL Transaction Pooler + Supabase Auth JWKS URI)
- [ ] Test `prod` profile locally against Supabase
- [ ] Deploy backend to Koyeb or Render
