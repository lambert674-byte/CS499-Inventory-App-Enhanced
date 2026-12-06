
package com.example.inventoryapp;

import android.util.Base64;

import java.security.SecureRandom;
import java.security.spec.KeySpec;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordUtils {

    private static final int ITERATIONS = 210000;
    private static final int SALT_LENGTH = 16;
    private static final int KEY_LENGTH = 256;

    private static final String ALGORITHM =
            "PBKDF2WithHmacSHA256";

    private PasswordUtils() {
        // Utility class; no instances needed.
    }

    public static String hashPassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException(
                    "Password cannot be null or empty"
            );
        }
        byte[] salt = new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(salt);

        byte[] hash = deriveKey(password, salt, ITERATIONS);

        return "pbkdf2_sha256$" + ITERATIONS + "$"
                + Base64.encodeToString(salt, Base64.NO_WRAP)
                + "$"
                + Base64.encodeToString(hash, Base64.NO_WRAP);
    }

    public static boolean verifyPassword(
            String password, String storedValue) {

        if (password == null || storedValue == null) {
            return false;
        }

        try {
            String[] parts = storedValue.split("\\$");

            if (parts.length != 4
                    || !parts[0].equals("pbkdf2_sha256")) {
                return false;
            }

            int iterations = Integer.parseInt(parts[1]);

            if (iterations < 10000 || iterations > 1000000) {
                return false;
            }

            byte[] salt = Base64.decode(parts[2], Base64.NO_WRAP);
            byte[] expected = Base64.decode(parts[3], Base64.NO_WRAP);

            if (salt.length != SALT_LENGTH
                    || expected.length != KEY_LENGTH / 8) {
                return false;
            }

            byte[] actual = deriveKey(password, salt, iterations);

            return java.security.MessageDigest.isEqual(
                    actual, expected
            );

        } catch (Exception e) {
            return false;
        }
    }

    private static byte[] deriveKey(
            String password, byte[] salt, int iterations) {

        char[] chars = password.toCharArray();
        KeySpec spec = new PBEKeySpec(
                chars, salt, iterations, KEY_LENGTH
        );

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(ALGORITHM);

            return factory.generateSecret(spec).getEncoded();

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Password hashing failed", e
            );

        } finally {
            java.util.Arrays.fill(chars, '\0');
            ((PBEKeySpec) spec).clearPassword();
        }
    }
}
