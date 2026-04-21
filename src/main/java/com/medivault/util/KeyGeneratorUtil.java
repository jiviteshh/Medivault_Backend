package com.medivault.util;

import java.security.SecureRandom;
import java.util.Base64;

/**
 * Secure access key generator.
 * Generates URL-safe cryptographically strong keys.
 */
public final class KeyGeneratorUtil {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final int DEFAULT_KEY_BYTES = 32; // 256-bit

    private KeyGeneratorUtil() {
        throw new UnsupportedOperationException("Utility class");
    }

    /* ============================================================
       Default 256-bit Key
       ============================================================ */

    public static String generateAccessKey() {
        return generateAccessKey(DEFAULT_KEY_BYTES);
    }

    /* ============================================================
       Custom Strength Key
       ============================================================ */

    public static String generateAccessKey(int byteLength) {

        if (byteLength < 16) {
            throw new IllegalArgumentException("Key length too small");
        }

        byte[] randomBytes = new byte[byteLength];
        SECURE_RANDOM.nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }
}
