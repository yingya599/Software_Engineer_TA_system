package com.smartta.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utility class for password hashing using SHA-256.
 */
public class PasswordUtil {

    /**
     * Hashes a plaintext password using SHA-256.
     * @param password The plaintext password
     * @return The hashed password as a hex string
     */
    public static String hash(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    /**
     * Verifies a plaintext password against a stored hash.
     * Also supports legacy plaintext passwords for backward compatibility.
     * @param plaintext The plaintext password to verify
     * @param stored The stored password (hashed or legacy plaintext)
     * @return true if the password matches
     */
    public static boolean verify(String plaintext, String stored) {
        // If stored password is 64 hex chars, it's a SHA-256 hash
        if (stored.length() == 64 && stored.matches("[0-9a-f]+")) {
            return hash(plaintext).equals(stored);
        }
        // Legacy plaintext comparison
        return plaintext.equals(stored);
    }
}
