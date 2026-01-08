package com.auth.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret",
                "testSecretKeyForJWTTokenGenerationThatIsVeryLongAndSecure2024TestOnly");
        ReflectionTestUtils.setField(jwtTokenProvider, "accessTokenExpirationMs", 900000L);
        jwtTokenProvider.init();
    }

    @Test
    void testGenerateAccessToken() {
        String token = jwtTokenProvider.generateAccessToken("test@example.com");

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void testValidateToken_Valid() {
        String token = jwtTokenProvider.generateAccessToken("test@example.com");

        assertTrue(jwtTokenProvider.validateToken(token));
    }

    @Test
    void testValidateToken_Invalid() {
        assertFalse(jwtTokenProvider.validateToken("invalid.token.here"));
    }

    @Test
    void testGetEmailFromToken() {
        String email = "test@example.com";
        String token = jwtTokenProvider.generateAccessToken(email);

        String extractedEmail = jwtTokenProvider.getEmailFromToken(token);

        assertEquals(email, extractedEmail);
    }

    @Test
    void testTokenExpiration() {
        assertEquals(900000L, jwtTokenProvider.getAccessTokenExpirationMs());
    }
}
