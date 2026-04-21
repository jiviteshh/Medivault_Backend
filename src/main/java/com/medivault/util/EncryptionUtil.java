package com.medivault.util;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Objects;

/**
 * AES-256 GCM Encryption Utility.
 * Used for encrypting sensitive values like access keys.
 *
 * Security Features:
 * - AES-256
 * - GCM mode (authenticated encryption)
 * - Random 96-bit IV per encryption
 * - 128-bit authentication tag
 */
@Component
public class EncryptionUtil {

    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";

    private static final int IV_LENGTH = 12;     // 96-bit IV (recommended for GCM)
    private static final int TAG_LENGTH = 128;   // 128-bit authentication tag
    private static final int REQUIRED_KEY_BYTES = 32; // 256-bit

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    @Value("${app.encryption.secret}")
    private String base64SecretKey;

    private SecretKey secretKey;

    /* ============================================================
       Initialize Secret Key
       ============================================================ */

    @PostConstruct
    public void init() {

        if (base64SecretKey == null || base64SecretKey.isBlank()) {
            throw new IllegalStateException("Encryption secret key not configured");
        }

        byte[] decodedKey = Base64.getDecoder().decode(base64SecretKey);

        if (decodedKey.length != REQUIRED_KEY_BYTES) {
            throw new IllegalStateException(
                    "Invalid encryption key length. Must be 256-bit (32 bytes)."
            );
        }

        this.secretKey = new SecretKeySpec(decodedKey, ALGORITHM);
    }

    /* ============================================================
       Encrypt
       ============================================================ */

    public String encrypt(String plainText) {

        Objects.requireNonNull(plainText, "Plain text cannot be null");

        try {
            byte[] iv = new byte[IV_LENGTH];
            SECURE_RANDOM.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(
                    Cipher.ENCRYPT_MODE,
                    secretKey,
                    new GCMParameterSpec(TAG_LENGTH, iv)
            );

            byte[] encryptedBytes = cipher.doFinal(
                    plainText.getBytes(StandardCharsets.UTF_8)
            );

            // Combine IV + ciphertext
            byte[] combined = new byte[IV_LENGTH + encryptedBytes.length];
            System.arraycopy(iv, 0, combined, 0, IV_LENGTH);
            System.arraycopy(encryptedBytes, 0, combined, IV_LENGTH, encryptedBytes.length);

            return Base64.getEncoder().encodeToString(combined);

        } catch (Exception e) {
            throw new IllegalStateException("Encryption failed", e);
        }
    }

    /* ============================================================
       Decrypt
       ============================================================ */

    public String decrypt(String encryptedText) {

        Objects.requireNonNull(encryptedText, "Encrypted text cannot be null");

        try {
            byte[] decoded = Base64.getDecoder().decode(encryptedText);

            if (decoded.length < IV_LENGTH) {
                throw new IllegalArgumentException("Invalid encrypted data");
            }

            byte[] iv = new byte[IV_LENGTH];
            byte[] cipherText = new byte[decoded.length - IV_LENGTH];

            System.arraycopy(decoded, 0, iv, 0, IV_LENGTH);
            System.arraycopy(decoded, IV_LENGTH, cipherText, 0, cipherText.length);

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(
                    Cipher.DECRYPT_MODE,
                    secretKey,
                    new GCMParameterSpec(TAG_LENGTH, iv)
            );

            byte[] decrypted = cipher.doFinal(cipherText);

            return new String(decrypted, StandardCharsets.UTF_8);

        } catch (Exception e) {
            throw new IllegalStateException("Decryption failed", e);
        }
    }

    /* ============================================================
       One-time 256-bit Key Generator
       ============================================================ */

    public static String generateBase64Key() {

        try {
            KeyGenerator keyGen = KeyGenerator.getInstance(ALGORITHM);
            keyGen.init(256);
            SecretKey key = keyGen.generateKey();

            return Base64.getEncoder()
                    .encodeToString(key.getEncoded());

        } catch (Exception e) {
            throw new IllegalStateException("Key generation failed", e);
        }
    }
}
