package com.gamesreview.grb.config;

import com.gamesreview.grb.entity.AccountStatus;
import com.gamesreview.grb.entity.AppUser;
import com.gamesreview.grb.entity.UserRole;
import com.gamesreview.grb.repository.AppUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import java.util.Base64;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.context.annotation.Profile;
import java.time.Instant;
import java.util.Map;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final Environment environment;
    private final AppUserRepository appUserRepository;

    @Value("${app.admin.email:admin@gamesreview.com}")
    private String adminEmail;

    @Value("${cors.allowed-origins:http://localhost:5173}")
    private String allowedOriginsProp;

    public SecurityConfig(Environment environment, AppUserRepository appUserRepository) {
        this.environment = environment;
        this.appUserRepository = appUserRepository;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        boolean isDev = environment.acceptsProfiles(Profiles.of("dev"));

        http
            .csrf(csrf -> {
                if (isDev) {
                    csrf.ignoringRequestMatchers("/h2-console/**", "/api/**", "/v3/api-docs/**", "/swagger-ui/**");
                } else {
                    csrf.ignoringRequestMatchers("/api/**");
                }
            })
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .headers(headers -> {
                if (isDev) {
                    headers.frameOptions(frameOptions -> frameOptions.sameOrigin());
                } else {
                    headers.frameOptions(frameOptions -> frameOptions.deny());
                }
            })
            .authorizeHttpRequests(auth -> {
                auth.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll();
                if (isDev) {
                    auth.requestMatchers("/h2-console/**", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll();
                }
                auth
                    .requestMatchers("/actuator/health").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/users/register").authenticated()
                    .requestMatchers(HttpMethod.GET, "/api/users/{id}/avatar").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/users/me").hasAnyRole("ADMIN", "REVIEWER")
                    .requestMatchers(HttpMethod.PUT, "/api/users/me").hasAnyRole("ADMIN", "REVIEWER")
                    .requestMatchers("/api/users/**").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.GET, "/api/reviews/admin/all").hasAnyRole("ADMIN", "REVIEWER")
                    .requestMatchers(HttpMethod.GET, "/api/publishers/**", "/api/genres/**", "/api/platforms/**", "/api/play-environments/**", "/api/games/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/reviews/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/images/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/**").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/games", "/api/publishers", "/api/genres", "/api/platforms", "/api/play-environments", "/api/reviews/**", "/api/images/**").hasAnyRole("ADMIN", "REVIEWER")
                    .requestMatchers(HttpMethod.PUT, "/api/games/**", "/api/publishers/**", "/api/genres/**", "/api/platforms/**", "/api/play-environments/**").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.DELETE, "/api/games/**", "/api/publishers/**", "/api/genres/**", "/api/platforms/**", "/api/play-environments/**").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.PUT, "/api/reviews/**", "/api/images/**").hasAnyRole("ADMIN", "REVIEWER")
                    .requestMatchers(HttpMethod.DELETE, "/api/reviews/**", "/api/images/**").hasAnyRole("ADMIN", "REVIEWER")
                    .anyRequest().authenticated();
            })
            .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        List<String> origins = java.util.Arrays.stream(allowedOriginsProp.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        configuration.setAllowedOrigins(origins);
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", configuration);
        source.registerCorsConfiguration("/actuator/**", configuration);
        source.registerCorsConfiguration("/v3/api-docs/**", configuration);
        source.registerCorsConfiguration("/swagger-ui/**", configuration);
        return source;
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter grantedAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();
        grantedAuthoritiesConverter.setAuthoritiesClaimName("roles");
        grantedAuthoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(jwt -> {
            var authorities = grantedAuthoritiesConverter.convert(jwt);
            String email = jwt.getClaimAsString("email");
            if (email == null) {
                return List.of();
            }

            AppUser user = appUserRepository.findByEmail(email).orElse(null);
            if (user == null) {
                boolean isAdmin = email.equalsIgnoreCase(adminEmail);
                if (isAdmin) {
                    return List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN"));
                }
                return List.of();
            }

            if (user.getStatus() != AccountStatus.APPROVED) {
                return List.of();
            }

            var mutableAuthorities = new java.util.ArrayList<org.springframework.security.core.GrantedAuthority>();
            if (user.getRole() == UserRole.ADMIN) {
                mutableAuthorities.add(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN"));
            } else if (user.getRole() == UserRole.REVIEWER) {
                mutableAuthorities.add(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_REVIEWER"));
            }
            return mutableAuthorities;
        });
        return jwtAuthenticationConverter;
    }

    @Bean
    @Profile("dev")
    public JwtDecoder devJwtDecoder() {
        return tokenValue -> {
            Instant now = Instant.now();
            if ("dev-admin".equals(tokenValue)) {
                return new Jwt(
                        tokenValue,
                        now,
                        now.plusSeconds(3600),
                        Map.of("alg", "none"),
                        Map.of(
                                "sub", "dev-admin-uuid",
                                "email", adminEmail,
                                "roles", List.of("ADMIN")
                        )
                );
            } else if ("dev-reviewer".equals(tokenValue)) {
                return new Jwt(
                        tokenValue,
                        now,
                        now.plusSeconds(3600),
                        Map.of("alg", "none"),
                        Map.of(
                                "sub", "dev-reviewer-uuid",
                                "email", "reviewer@grb.local",
                                "roles", List.of("REVIEWER")
                        )
                );
            } else if ("dev-pending".equals(tokenValue)) {
                return new Jwt(
                        tokenValue,
                        now,
                        now.plusSeconds(3600),
                        Map.of("alg", "none"),
                        Map.of(
                                "sub", "dev-pending-uuid",
                                "email", "pending@grb.local",
                                "roles", List.of("REVIEWER")
                        )
                );
            } else if (tokenValue.startsWith("dev-user.")) {
                String encodedEmail = tokenValue.substring("dev-user.".length()).trim();
                if (encodedEmail.isEmpty()) {
                    throw new BadJwtException("Invalid dev-user token: encoded email cannot be empty");
                }
                String email;
                try {
                    email = new String(Base64.getUrlDecoder().decode(encodedEmail), StandardCharsets.UTF_8);
                } catch (IllegalArgumentException e) {
                    throw new BadJwtException("Invalid dev-user token: base64 decoding failed", e);
                }
                if (email.isEmpty()) {
                    throw new BadJwtException("Invalid dev-user token: email cannot be empty");
                }
                return new Jwt(
                        tokenValue,
                        now,
                        now.plusSeconds(3600),
                        Map.of("alg", "none"),
                        Map.of(
                                "sub", email,
                                "email", email,
                                "roles", List.of("REVIEWER")
                        )
                );
            }
            throw new BadJwtException("Invalid dev token. Use 'dev-admin' or 'dev-user.<base64-email>'");
        };
    }
}
