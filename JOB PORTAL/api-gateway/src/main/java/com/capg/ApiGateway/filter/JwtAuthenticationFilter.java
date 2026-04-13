package com.capg.ApiGateway.filter;

import com.capg.ApiGateway.util.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

/**
 * Spring Cloud Gateway route filter that enforces JWT authentication.
 *
 * How it works:
 * - Runs only for routes that reference this filter in application.properties.
 * - Requires an Authorization header: "Bearer <jwt>".
 * - Validates the token signature and parses claims via JwtUtil.
 * - Extracts "userId" and "role" claims and forwards them to downstream services
 *   as headers: X-User-Id and X-User-Role.
 * - If anything is missing/invalid, responds with HTTP 401 and a small JSON body.
 *
 * This lets downstream services authorize requests without re-parsing JWTs (they can trust
 * the X-User-* headers if the gateway is the only public entrypoint).
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends AbstractGatewayFilterFactory<Object> {

    private final JwtUtil jwtUtil;

    @Override
    public GatewayFilter apply(Object config) {
        return (exchange, chain) -> {
            // Expect "Authorization: Bearer <token>"
            String authHeader = exchange.getRequest()
                    .getHeaders()
                    .getFirst(HttpHeaders.AUTHORIZATION);

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return unauthorized(exchange, "Missing or invalid Authorization header");
            }

            String token = authHeader.substring(7);

            try {
                // Validate signature + parse claims (throws on invalid/expired tokens).
                Claims claims = jwtUtil.validateToken(token);
                Object userIdClaim = claims.get("userId");
                String role = claims.get("role", String.class);

                if (userIdClaim == null || role == null || role.isBlank()) {
                    return unauthorized(exchange, "Token missing required claims");
                }

                // Forward identity to downstream services as headers.
                ServerWebExchange modifiedExchange = exchange.mutate()
                        .request(r -> r
                                .header("X-User-Id", String.valueOf(userIdClaim))
                                .header("X-User-Role", role)
                        )
                        .build();

                return chain.filter(modifiedExchange);
            } catch (Exception e) {
                return unauthorized(exchange, "Invalid JWT token");
            }
        };
    }


    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        // Return a minimal 401 JSON response from the gateway itself (no downstream call).
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

        byte[] bytes = ("{\"message\":\"" + message + "\"}").getBytes(StandardCharsets.UTF_8);
        DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);

        return exchange.getResponse().writeWith(Mono.just(buffer));
    }
}
