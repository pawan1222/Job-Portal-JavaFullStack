package com.capg.ApiGateway.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;

/**
 * JWT utility for validating/parsing tokens.
 *
 * This gateway only needs to validate the token signature and read claims.
 * Token generation happens in AUTH-SERVICE.
 *
 * Secret is configured via:
 * - application.properties: jwt.secret=${JWT_SECRET}
 * - .env file: JWT_SECRET=...
 */
@Component
@RequiredArgsConstructor
public class JwtUtil {

    @Value("${jwt.secret}")
    private String SECRET;


    private Key getSigningKey() {
        // HMAC signing key derived from the shared secret.
        return Keys.hmacShaKeyFor(SECRET.getBytes());
    }

    public Claims validateToken(String token) {
        // Parses and validates the JWS. Throws exceptions if invalid/expired/signature mismatch.
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
