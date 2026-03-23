package com.enterprise.inventory.unit;

import com.enterprise.inventory.infrastructure.security.JwtTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenServiceTest {

    private JwtTokenService jwtTokenService;

    @BeforeEach
    void setUp() throws Exception {
        jwtTokenService = new JwtTokenService();

        setField("secretKey", "dev-secret-key-for-demo-only-change-in-production-min-256-bits-long!!");
        setField("issuer", "https://inventory.enterprise.com");
        setField("expirySeconds", 3600L);
    }

    private void setField(String fieldName, Object value) throws Exception {
        Field field = JwtTokenService.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(jwtTokenService, value);
    }

    @Test
    void generateToken_shouldReturnValidJwtFormat() {
        String token = jwtTokenService.generateToken("admin", "ADMIN");

        assertNotNull(token);
        String[] parts = token.split("\\.");
        assertEquals(3, parts.length, "JWT should have 3 parts separated by dots");
    }

    @Test
    void validateToken_shouldReturnTrue_forValidToken() {
        String token = jwtTokenService.generateToken("admin", "ADMIN");

        assertTrue(jwtTokenService.validateToken(token));
    }

    @Test
    void validateToken_shouldReturnFalse_forTamperedToken() {
        String token = jwtTokenService.generateToken("admin", "ADMIN");
        String tampered = token + "tampered";

        assertFalse(jwtTokenService.validateToken(tampered));
    }

    @Test
    void validateToken_shouldReturnFalse_forInvalidFormat() {
        assertFalse(jwtTokenService.validateToken("not-a-jwt-token"));
    }

    @Test
    void validateToken_shouldReturnFalse_forNullToken() {
        assertFalse(jwtTokenService.validateToken(null));
    }

    @Test
    void validateToken_shouldReturnFalse_forExpiredToken() throws Exception {
        setField("expirySeconds", -1L);
        String token = jwtTokenService.generateToken("admin", "ADMIN");

        assertFalse(jwtTokenService.validateToken(token));
    }

    @Test
    void generateToken_shouldProduceDifferentTokensForDifferentUsers() {
        String token1 = jwtTokenService.generateToken("admin", "ADMIN");
        String token2 = jwtTokenService.generateToken("user", "USER");

        assertNotEquals(token1, token2);
    }

    @Test
    void getExpirySeconds_shouldReturnConfiguredValue() {
        assertEquals(3600L, jwtTokenService.getExpirySeconds());
    }
}
