package com.stylesync.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    private static final String TEST_SECRET = Base64.getEncoder()
            .encodeToString("StyleSyncUnitTestSecretKey256Bits!".getBytes(StandardCharsets.UTF_8));

    private JwtService jwtService;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(TEST_SECRET, 60_000L);
        userDetails = User.withUsername("elena@stylesync.ai")
                .password("unused")
                .authorities("ROLE_USER")
                .build();
    }

    @Test
    void generateTokenAndExtractClaims() {
        String token = jwtService.generateToken(userDetails, 7L);

        assertNotNull(token);
        assertEquals("elena@stylesync.ai", jwtService.extractUsername(token));
        assertEquals(7L, jwtService.extractUserId(token));
        assertTrue(jwtService.extractExpiration(token).after(new Date()));
        assertTrue(jwtService.isTokenValid(token, userDetails));
    }

    @Test
    void isTokenValidReturnsFalseForDifferentUser() {
        String token = jwtService.generateToken(userDetails, 7L);
        UserDetails other = User.withUsername("other@stylesync.ai")
                .password("unused")
                .authorities("ROLE_USER")
                .build();

        assertFalse(jwtService.isTokenValid(token, other));
    }

    @Test
    void isTokenValidReturnsFalseForExpiredToken() {
        JwtService expiredService = new JwtService(TEST_SECRET, -1_000L);
        String token = expiredService.generateToken(userDetails, 7L);

        assertFalse(jwtService.isTokenValid(token, userDetails));
    }

    @Test
    void isTokenValidReturnsFalseForMalformedOrBlankToken() {
        assertFalse(jwtService.isTokenValid("not-a-jwt-token", userDetails));
        assertFalse(jwtService.isTokenValid("   ", userDetails));
        assertFalse(jwtService.isTokenValid(null, userDetails));
        assertFalse(jwtService.isTokenValid("abc", null));
    }
}
