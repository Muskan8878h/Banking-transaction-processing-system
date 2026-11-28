package com.skybank;

import com.skybank.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(jwtTokenProvider, "secretKey",
            "skybankSecretKey2024ForJWTTokenGenerationMustBeLongEnough");
        ReflectionTestUtils.setField(jwtTokenProvider, "expiration", 86400000L);

        userDetails = User.builder()
            .username("testuser")
            .password("password")
            .authorities(List.of())
            .build();
    }

    @Test
    void generateToken_CreatesValidToken() {
        String token = jwtTokenProvider.generateToken(userDetails);
        assertNotNull(token);
        assertFalse(token.isEmpty());
        // JWT has 3 parts separated by dots
        assertEquals(3, token.split("\\.").length);
    }

    @Test
    void extractUsername_ReturnsCorrectUsername() {
        String token = jwtTokenProvider.generateToken(userDetails);
        String extracted = jwtTokenProvider.extractUsername(token);
        assertEquals("testuser", extracted);
    }

    @Test
    void isTokenValid_ValidToken_ReturnsTrue() {
        String token = jwtTokenProvider.generateToken(userDetails);
        assertTrue(jwtTokenProvider.isTokenValid(token, userDetails));
    }

    @Test
    void isTokenValid_WrongUser_ReturnsFalse() {
        String token = jwtTokenProvider.generateToken(userDetails);

        UserDetails otherUser = User.builder()
            .username("otheruser")
            .password("pass")
            .authorities(List.of())
            .build();

        assertFalse(jwtTokenProvider.isTokenValid(token, otherUser));
    }

    @Test
    void getExpiration_ReturnsConfiguredValue() {
        assertEquals(86400000L, jwtTokenProvider.getExpiration());
    }
}
