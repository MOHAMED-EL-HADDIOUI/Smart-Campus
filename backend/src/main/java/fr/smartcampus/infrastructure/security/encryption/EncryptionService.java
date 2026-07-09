package fr.smartcampus.infrastructure.security.encryption;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.security.*;
import java.security.spec.KeySpec;
import java.util.Base64;

@Service
@Slf4j
public class EncryptionService {

    @Value("${security.encryption.master-key:}")
    private String masterKey;

    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int GCM_IV_LENGTH = 12;
    private static final int GCM_TAG_LENGTH = 128;
    private static final int KEY_SIZE = 256;

    private SecretKey currentKey;
    private SecretKey previousKey;

    public String encryptAtRest(String plaintext) {
        try {
            SecretKey key = getCurrentKey();
            byte[] iv = generateIV();
            byte[] ciphertext = encrypt(plaintext.getBytes(), key, iv);

            // Prepend IV to ciphertext
            ByteBuffer buffer = ByteBuffer.allocate(iv.length + ciphertext.length);
            buffer.put(iv);
            buffer.put(ciphertext);

            return Base64.getEncoder().encodeToString(buffer.array());
        } catch (Exception e) {
            log.error("Failed to encrypt data at rest", e);
            throw new RuntimeException("Encryption failed", e);
        }
    }

    public String decryptAtRest(String encryptedData) {
        try {
            byte[] decoded = Base64.getDecoder().decode(encryptedData);
            ByteBuffer buffer = ByteBuffer.wrap(decoded);

            byte[] iv = new byte[GCM_IV_LENGTH];
            buffer.get(iv);
            byte[] ciphertext = new byte[buffer.remaining()];
            buffer.get(ciphertext);

            SecretKey key = getCurrentKey();
            try {
                return new String(decrypt(ciphertext, key, iv));
            } catch (Exception e) {
                // Try with previous key if rotation happened
                if (previousKey != null) {
                    return new String(decrypt(ciphertext, previousKey, iv));
                }
                throw e;
            }
        } catch (Exception e) {
            log.error("Failed to decrypt data at rest", e);
            throw new RuntimeException("Decryption failed", e);
        }
    }

    public String encryptInTransit(String plaintext) {
        try {
            SecretKey key = generateKey();
            byte[] iv = generateIV();
            byte[] ciphertext = encrypt(plaintext.getBytes(), key, iv);

            // Package key with ciphertext for transit
            String encodedKey = Base64.getEncoder().encodeToString(key.getEncoded());
            String encodedData = Base64.getEncoder().encodeToString(
                    ByteBuffer.allocate(iv.length + ciphertext.length)
                            .put(iv)
                            .put(ciphertext)
                            .array()
            );

            return encodedKey + ":" + encodedData;
        } catch (Exception e) {
            log.error("Failed to encrypt data in transit", e);
            throw new RuntimeException("Encryption failed", e);
        }
    }

    public String decryptInTransit(String encryptedData) {
        try {
            String[] parts = encryptedData.split(":");
            if (parts.length != 2) {
                throw new IllegalArgumentException("Invalid encrypted data format");
            }

            SecretKey key = new SecretKeySpec(
                    Base64.getDecoder().decode(parts[0]),
                    "AES"
            );

            byte[] decoded = Base64.getDecoder().decode(parts[1]);
            ByteBuffer buffer = ByteBuffer.wrap(decoded);

            byte[] iv = new byte[GCM_IV_LENGTH];
            buffer.get(iv);
            byte[] ciphertext = new byte[buffer.remaining()];
            buffer.get(ciphertext);

            return new String(decrypt(ciphertext, key, iv));
        } catch (Exception e) {
            log.error("Failed to decrypt data in transit", e);
            throw new RuntimeException("Decryption failed", e);
        }
    }

    public void rotateKeys() {
        log.info("Rotating encryption keys");
        previousKey = currentKey;
        currentKey = generateKey();
        log.info("Key rotation completed");
    }

    private SecretKey getCurrentKey() {
        if (currentKey == null) {
            if (masterKey != null && !masterKey.isEmpty()) {
                byte[] keyBytes = Base64.getDecoder().decode(masterKey);
                currentKey = new SecretKeySpec(keyBytes, "AES");
            } else {
                currentKey = generateKey();
            }
        }
        return currentKey;
    }

    private SecretKey generateKey() {
        try {
            KeyGenerator keyGen = KeyGenerator.getInstance("AES");
            keyGen.init(KEY_SIZE);
            return keyGen.generateKey();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate encryption key", e);
        }
    }

    private byte[] generateIV() {
        byte[] iv = new byte[GCM_IV_LENGTH];
        new SecureRandom().nextBytes(iv);
        return iv;
    }

    private byte[] encrypt(byte[] plaintext, SecretKey key, byte[] iv) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.ENCRYPT_MODE, key, spec);
        return cipher.doFinal(plaintext);
    }

    private byte[] decrypt(byte[] ciphertext, SecretKey key, byte[] iv) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.DECRYPT_MODE, key, spec);
        return cipher.doFinal(ciphertext);
    }
}
