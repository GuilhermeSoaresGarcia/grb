package com.gamesreview.grb.config;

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
import org.springframework.security.oauth2.jwt.JwtDecoder;

import java.util.List;
import org.springframework.context.annotation.Profile;
import java.time.Instant;
import java.util.Map;


@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final Environment environment;
    @Value("${app.admin.email:admin@gamesreview.com}")
    private String adminEmail;

    public SecurityConfig(Environment environment) {
        this.environment = environment;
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
                if (isDev) {
                    auth.requestMatchers("/h2-console/**", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll();
                }
                auth
                    .requestMatchers("/actuator/health").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/reviews/admin/all").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.GET, "/api/**").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/**").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.PUT, "/api/**").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.DELETE, "/api/**").hasRole("ADMIN")
                    .anyRequest().authenticated();
            })
            .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:5173"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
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
            if (email != null && email.equalsIgnoreCase(adminEmail)) {
                boolean hasAdmin = authorities.stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
                if (!hasAdmin) {
                    var mutableAuthorities = new java.util.ArrayList<>(authorities);
                    mutableAuthorities.add(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN"));
                    return mutableAuthorities;
                }
            }
            return authorities;
        });
        return jwtAuthenticationConverter;
    }
    @Bean
    @Profile("dev")
    public JwtDecoder devJwtDecoder() {
        return tokenValue -> {
            if ("dev-admin".equals(tokenValue)) {
                Instant now = Instant.now();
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
            }
            throw new IllegalArgumentException("Invalid dev token. Use 'dev-admin'");
        };
    }
}

