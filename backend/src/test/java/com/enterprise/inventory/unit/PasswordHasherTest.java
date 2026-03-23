package com.enterprise.inventory.unit;

import com.enterprise.inventory.infrastructure.security.PasswordHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {

    private PasswordHasher passwordHasher;

    @BeforeEach
    void setUp() {
        passwordHasher = new PasswordHasher();
    }

    @Test
    void hash_shouldReturnNonNullResult() {
        String hashed = passwordHasher.hash("password123");

        assertNotNull(hashed);
        assertFalse(hashed.isBlank());
    }

    @Test
    void hash_shouldContainSaltSeparator() {
        String hashed = passwordHasher.hash("password123");

        assertTrue(hashed.contains(":"));
    }

    @Test
    void hash_shouldProduceDifferentHashesForSamePassword() {
        String hash1 = passwordHasher.hash("password123");
        String hash2 = passwordHasher.hash("password123");

        assertNotEquals(hash1, hash2, "Different salts should produce different hashes");
    }

    @Test
    void verify_shouldReturnTrue_forCorrectPassword() {
        String hashed = passwordHasher.hash("password123");

        assertTrue(passwordHasher.verify("password123", hashed));
    }

    @Test
    void verify_shouldReturnFalse_forIncorrectPassword() {
        String hashed = passwordHasher.hash("password123");

        assertFalse(passwordHasher.verify("wrongpassword", hashed));
    }

    @Test
    void verify_shouldReturnFalse_forInvalidHashFormat() {
        assertFalse(passwordHasher.verify("password123", "invalid-hash"));
    }

    @Test
    void verify_shouldWorkForVariousPasswords() {
        String[] passwords = {"short", "averagePassword", "VeryL0ng_P@ssw0rd!#$%^&*()", "  spaces  ", "unicode\u00e9\u00e8"};

        for (String password : passwords) {
            String hashed = passwordHasher.hash(password);
            assertTrue(passwordHasher.verify(password, hashed),
                    "Verification should succeed for: " + password);
        }
    }
}
