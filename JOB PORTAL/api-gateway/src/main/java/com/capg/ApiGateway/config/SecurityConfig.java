package com.capg.ApiGateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

/**
 * Spring Security (WebFlux) configuration for the gateway.
 *
 * Important: this project primarily authenticates requests at the Gateway routing layer
 * using the Spring Cloud Gateway route filter {@code JwtAuthenticationFilter}, which is
 * attached per-route in application.properties.
 *
 * This config focuses on disabling CSRF for APIs and allowing access to Swagger/OpenAPI
 * endpoints and auth endpoints.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                // Stateless APIs typically disable CSRF (no cookies / browser form posts).
                .csrf(ServerHttpSecurity.CsrfSpec::disable)

                .authorizeExchange(exchange -> exchange
                        // Swagger / OpenAPI docs should stay public (useful during development).
                        .pathMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/job-service/v3/api-docs",
                                "/auth-service/v3/api-docs",
                                "/application-service/v3/api-docs",
                                "/admin-service/v3/api-docs"
                        ).permitAll()

                        // Auth APIs are public so clients can login/register and obtain JWTs.
                        .pathMatchers("/api/auth/**").permitAll()

                        // Note: everything else is currently permitted here; enforcement happens via gateway filters.
                        .anyExchange().permitAll()
                )
                .build();
    }
}

