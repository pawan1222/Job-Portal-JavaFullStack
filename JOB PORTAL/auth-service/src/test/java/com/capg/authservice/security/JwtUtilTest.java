package com.capg.authservice.security;

import com.capg.authservice.entity.User;
import com.capg.authservice.enums.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        // Set a dummy secret key and expiration (e.g. 1 hour)
        ReflectionTestUtils.setField(jwtUtil, "jwtSecret", "ThisIsASecretKeyForTestingThatIsLongEnough");
        ReflectionTestUtils.setField(jwtUtil, "jwtExpiration", 3600000L);
    }

    @Test
    void generateToken_and_extractEmail_success() {
        User user = new User();
        user.setId(1L);
        user.setEmail("test@test.com");
        user.setRole(UserRole.JOB_SEEKER);

        String token = jwtUtil.generateToken(user);
        assertNotNull(token);

        String extractedEmail = jwtUtil.extractEmail(token);
        assertEquals("test@test.com", extractedEmail);
    }

    @Test
    void validateToken_success() {
        User user = new User();
        user.setId(1L);
        user.setEmail("test@test.com");
        user.setRole(UserRole.JOB_SEEKER);

        String token = jwtUtil.generateToken(user);

        assertTrue(jwtUtil.validateToken(token, "test@test.com"));
    }

    @Test
    void validateToken_wrongEmail_returnsFalse() {
        User user = new User();
        user.setId(1L);
        user.setEmail("test@test.com");
        user.setRole(UserRole.JOB_SEEKER);

        String token = jwtUtil.generateToken(user);

        assertFalse(jwtUtil.validateToken(token, "wrong@test.com"));
    }

    @Test
    void validateToken_invalidToken_returnsFalse() {
        assertFalse(jwtUtil.validateToken("invalidTokenABC", "test@test.com"));
    }

    @Test
    void validateToken_expiredToken_returnsFalse() {
        ReflectionTestUtils.setField(jwtUtil, "jwtExpiration", -1000L); // Force immediate expiration
        User user = new User();
        user.setId(1L);
        user.setEmail("test@test.com");
        user.setRole(UserRole.JOB_SEEKER);

        String token = jwtUtil.generateToken(user);

        // When extracting claims from an expired token, io.jsonwebtoken.ExpiredJwtException is thrown which is caught
        assertFalse(jwtUtil.validateToken(token, "test@test.com"));
    }
}
