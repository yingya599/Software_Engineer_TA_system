package com.smartta.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utility class for password hashing and verification using SHA-256.
 *
 * <p><b>Current deployment note</b>: passwords are stored as plaintext in the
 * CSV files during the debugging phase. {@link #verify(String, String)} handles
 * both plaintext and SHA-256 hashes transparently, so the system remains
 * forward-compatible once hashing is enabled on writes.
 *
 * <p>Usage:
 * <pre>{@code
 *   // Verify a login attempt (works for both plain and hashed stored passwords)
 *   boolean ok = PasswordUtil.verify(enteredPassword, storedValue);
 *
 *   // Hash a password for future storage
 *   String hash = PasswordUtil.hash(rawPassword);
 * }</pre>
 */
public final class PasswordUtil {

    private PasswordUtil() { }

    /**
     * Computes the SHA-256 hash of {@code password} and returns it as a
     * 64-character lower-case hex string.
     *
     * @param password the plaintext password to hash; must not be {@code null}
     * @return 64-character hex digest
     * @throws RuntimeException (wrapping {@link NoSuchAlgorithmException}) if
     *                          SHA-256 is not available — should never happen on
     *                          a standard JRE
     */
    public static String hash(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(64);
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available on this JRE", e);
        }
    }

    /**
     * Verifies {@code plaintext} against {@code stored}.
     *
     * <p>Detection heuristic: if {@code stored} is exactly 64 lower-case hex
     * characters it is treated as a SHA-256 hash; otherwise a direct string
     * comparison is performed (legacy plaintext support).
     *
     * @param plaintext the password entered by the user
     * @param stored    the value held in the data store (hash or plaintext)
     * @return {@code true} if the passwords match
     */
    public static boolean verify(String plaintext, String stored) {
        if (plaintext == null || stored == null) return false;
        if (stored.length() == 64 && stored.matches("[0-9a-f]+")) {
            return hash(plaintext).equals(stored);
        }
        return plaintext.equals(stored);
    }
}
