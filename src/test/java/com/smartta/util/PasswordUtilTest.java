package com.smartta.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link PasswordUtil}.
 */
class PasswordUtilTest {

    @Test
    void hash_producesFixed64CharHexString() {
        String h = PasswordUtil.hash("hello");
        assertEquals(64, h.length(), "SHA-256 hex digest must be 64 chars");
        assertTrue(h.matches("[0-9a-f]+"), "Hash must be all lower-case hex");
    }

    @Test
    void hash_isDeterministic() {
        assertEquals(PasswordUtil.hash("abc"), PasswordUtil.hash("abc"));
    }

    @Test
    void hash_differentInputsDifferentOutputs() {
        assertNotEquals(PasswordUtil.hash("abc"), PasswordUtil.hash("ABC"));
    }

    @Test
    void hash_knownVector() {
        assertEquals(
                "2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824",
                PasswordUtil.hash("hello"));
    }

    @Test
    void verify_plaintextMatch() {
        assertTrue(PasswordUtil.verify("secret", "secret"));
    }

    @Test
    void verify_plaintextMismatch() {
        assertFalse(PasswordUtil.verify("secret", "wrong"));
    }

    @Test
    void verify_hashedMatch() {
        String hash = PasswordUtil.hash("mypassword");
        assertTrue(PasswordUtil.verify("mypassword", hash));
    }

    @Test
    void verify_hashedMismatch() {
        String hash = PasswordUtil.hash("mypassword");
        assertFalse(PasswordUtil.verify("notmypassword", hash));
    }

    @Test
    void verify_nullHandling() {
        assertFalse(PasswordUtil.verify(null, "anything"));
        assertFalse(PasswordUtil.verify("anything", null));
        assertFalse(PasswordUtil.verify(null, null));
    }

    @Test
    void verify_legacyPlaintextWith64NonHexChars_usesPlaintextComparison() {
        // 'g' is not a hex character, so the heuristic does NOT treat this as a hash
        String plaintext64 = "g".repeat(64);
        assertTrue(PasswordUtil.verify(plaintext64, plaintext64),
                "A 64-char stored value containing non-hex chars must be compared as plaintext");
    }

    @Test
    void verify_64charAllHexStored_treatedAsHash() {
        // "a".repeat(64) passes the hex heuristic, so plaintext comparison is NOT used
        String hexLike = "a".repeat(64);
        assertFalse(PasswordUtil.verify(hexLike, hexLike),
                "A 64-char all-hex stored value is treated as a SHA-256 hash, not plaintext");
    }
}
