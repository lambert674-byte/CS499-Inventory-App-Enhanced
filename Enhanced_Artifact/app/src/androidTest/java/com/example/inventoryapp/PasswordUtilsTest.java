
package com.example.inventoryapp;

import org.junit.Test;
import static org.junit.Assert.*;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class PasswordUtilsTest {

    @Test
    public void passwordHashIsNotPlaintext() {
        String password = "TestPassword123!";
        String hash = PasswordUtils.hashPassword(password);

        assertNotEquals(password, hash);
        assertTrue(hash.startsWith("pbkdf2_sha256$"));
    }

    @Test
    public void correctPasswordIsAccepted() {
        String password = "TestPassword123!";
        String hash = PasswordUtils.hashPassword(password);

        assertTrue(PasswordUtils.verifyPassword(password, hash));
    }

    @Test
    public void incorrectPasswordIsRejected() {
        String hash = PasswordUtils.hashPassword("TestPassword123!");

        assertFalse(PasswordUtils.verifyPassword("WrongPassword", hash));
    }

    @Test
    public void samePasswordProducesDifferentHashes() {
        String first = PasswordUtils.hashPassword("TestPassword123!");
        String second = PasswordUtils.hashPassword("TestPassword123!");

        assertNotEquals(first, second);
    }

    @Test
    public void malformedHashIsRejected() {
        assertFalse(PasswordUtils.verifyPassword(
                "TestPassword123!", "invalid-hash"));
    }
    @Test
    public void emptyPasswordsAreRejected() {
        try {
            PasswordUtils.hashPassword("");
            fail("Empty passwords should be rejected");
        } catch (IllegalArgumentException expected) {
            // Test passed: empty password rejected.
        }
    }
}
