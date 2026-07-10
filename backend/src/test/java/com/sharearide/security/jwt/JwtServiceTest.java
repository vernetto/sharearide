package com.sharearide.security.jwt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.jsonwebtoken.JwtException;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private final JwtService jwtService =
            new JwtService("unit-test-secret-key-at-least-32-bytes-long", 7);

    @Test
    void roundTripsTheUserIdThroughAGeneratedToken() {
        UUID userId = UUID.randomUUID();
        String token = jwtService.generateToken(userId, "user@example.com");

        assertThat(jwtService.parseUserId(token)).isEqualTo(userId);
    }

    @Test
    void rejectsATokenSignedWithADifferentSecret() {
        UUID userId = UUID.randomUUID();
        String token = jwtService.generateToken(userId, "user@example.com");

        JwtService otherService = new JwtService("a-completely-different-secret-key-32-bytes!", 7);

        assertThatThrownBy(() -> otherService.parseUserId(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void rejectsAMalformedToken() {
        assertThatThrownBy(() -> jwtService.parseUserId("not-a-jwt")).isInstanceOf(JwtException.class);
    }
}
