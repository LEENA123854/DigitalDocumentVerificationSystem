
package com.digitalverification.service;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.UUID;

public class IdentityFileStorageService {

    private static final String KEY_ENVIRONMENT_VARIABLE =
            "DOCVERIFY_IDENTITY_ENCRYPTION_KEY_BASE64";

    private static final String STORAGE_ENVIRONMENT_VARIABLE =
            "DOCVERIFY_IDENTITY_STORAGE_DIR";

    private static final String ENCRYPTION_ALGORITHM =
            "AES/GCM/NoPadding";

    private static final int NONCE_LENGTH = 12;
    private static final int TAG_LENGTH_BITS = 128;
    private static final int TAG_LENGTH_BYTES = 16;

    private final SecretKeySpec secretKey;
    private final Path storageDirectory;
    private final SecureRandom secureRandom;
    private final HashService hashService;

    public IdentityFileStorageService() throws IOException {

        String encodedKey =
                System.getenv(KEY_ENVIRONMENT_VARIABLE);

        if (encodedKey == null || encodedKey.trim().isEmpty()) {
            throw new IllegalStateException(
                    "Identity encryption key is not configured."
            );
        }

        byte[] keyBytes;

        try {
            keyBytes = Base64.getDecoder().decode(encodedKey);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(
                    "Identity encryption key has invalid Base64 format."
            );
        }

        if (keyBytes.length != 32) {
            Arrays.fill(keyBytes, (byte) 0);
            throw new IllegalStateException(
                    "AES-256 requires a 32-byte encryption key."
            );
        }

        this.secretKey = new SecretKeySpec(keyBytes, "AES");
        Arrays.fill(keyBytes, (byte) 0);

        String configuredDirectory =
                System.getenv(STORAGE_ENVIRONMENT_VARIABLE);

        if (configuredDirectory == null ||
                configuredDirectory.trim().isEmpty()) {

            this.storageDirectory = Paths.get(
                    System.getProperty("user.home"),
                    ".docverify",
                    "identity-private"
            ).toAbsolutePath().normalize();

        } else {
            this.storageDirectory = Paths.get(configuredDirectory)
                    .toAbsolutePath()
                    .normalize();
        }

        Files.createDirectories(storageDirectory);

        this.secureRandom = new SecureRandom();
        this.hashService = new HashService();
    }

    /**
     * Encrypts and stores an identity document.
     */
    public StorageResult storeEncryptedFile(
            InputStream inputStream,
            String contentType,
            long fileSize
    ) throws IOException, GeneralSecurityException {

        if (inputStream == null) {
            throw new IllegalArgumentException(
                    "File data is required."
            );
        }

        if (!hashService.isValidFileType(contentType)) {
            throw new IllegalArgumentException(
                    "Only PDF, PNG and JPEG files are allowed."
            );
        }

        if (!hashService.isValidFileSize(fileSize)) {
            throw new IllegalArgumentException(
                    "File size must be between 1 byte and 10 MB."
            );
        }

        byte[] plainBytes = inputStream.readNBytes(
                (int) HashService.MAX_FILE_SIZE_BYTES + 1
        );

        try {
            if (plainBytes.length == 0 ||
                    plainBytes.length > HashService.MAX_FILE_SIZE_BYTES ||
                    plainBytes.length != fileSize) {

                throw new IllegalArgumentException(
                        "Uploaded file size is invalid."
                );
            }

            String fileHash = hashService.generateSHA256(plainBytes);

            byte[] nonce = new byte[NONCE_LENGTH];
            secureRandom.nextBytes(nonce);

            Cipher cipher = Cipher.getInstance(ENCRYPTION_ALGORITHM);

            cipher.init(
                    Cipher.ENCRYPT_MODE,
                    secretKey,
                    new GCMParameterSpec(TAG_LENGTH_BITS, nonce)
            );

            byte[] encryptedBytes = cipher.doFinal(plainBytes);

            // Store nonce followed by encrypted content and GCM tag.
            byte[] storedBytes = new byte[
                    nonce.length + encryptedBytes.length
                    ];

            System.arraycopy(
                    nonce, 0, storedBytes, 0, nonce.length
            );

            System.arraycopy(
                    encryptedBytes, 0,
                    storedBytes, nonce.length,
                    encryptedBytes.length
            );

            String storageKey = UUID.randomUUID() + ".enc";

            Path targetPath = resolveStoragePath(storageKey);

            Path temporaryPath = Files.createTempFile(
                    storageDirectory, "identity-", ".tmp"
            );

            try {
                Files.write(
                        temporaryPath,
                        storedBytes,
                        StandardOpenOption.WRITE,
                        StandardOpenOption.TRUNCATE_EXISTING
                );

                try {
                    Files.move(
                            temporaryPath,
                            targetPath,
                            StandardCopyOption.ATOMIC_MOVE
                    );
                } catch (AtomicMoveNotSupportedException e) {
                    Files.move(temporaryPath, targetPath);
                }

            } finally {
                Files.deleteIfExists(temporaryPath);
                Arrays.fill(storedBytes, (byte) 0);
                Arrays.fill(encryptedBytes, (byte) 0);
                Arrays.fill(nonce, (byte) 0);
            }

            return new StorageResult(
                    storageKey,
                    fileHash,
                    plainBytes.length
            );

        } finally {
            Arrays.fill(plainBytes, (byte) 0);
        }
    }

    /**
     * Decrypts an identity document using AES-256-GCM.
     */
    public byte[] retrieveDecryptedFile(String storageKey)
            throws IOException, GeneralSecurityException {

        Path filePath = resolveStoragePath(storageKey);

        if (!Files.isRegularFile(filePath)) {
            throw new IOException("Identity document not found.");
        }

        long encryptedSize = Files.size(filePath);

        if (encryptedSize < NONCE_LENGTH + TAG_LENGTH_BYTES + 1 ||
                encryptedSize >
                        HashService.MAX_FILE_SIZE_BYTES
                                + NONCE_LENGTH + TAG_LENGTH_BYTES) {

            throw new IOException("Invalid encrypted file size.");
        }

        byte[] storedBytes = Files.readAllBytes(filePath);

        byte[] nonce = Arrays.copyOfRange(
                storedBytes, 0, NONCE_LENGTH
        );

        byte[] encryptedBytes = Arrays.copyOfRange(
                storedBytes, NONCE_LENGTH, storedBytes.length
        );

        try {
            Cipher cipher = Cipher.getInstance(ENCRYPTION_ALGORITHM);

            cipher.init(
                    Cipher.DECRYPT_MODE,
                    secretKey,
                    new GCMParameterSpec(TAG_LENGTH_BITS, nonce)
            );

            return cipher.doFinal(encryptedBytes);

        } finally {
            Arrays.fill(storedBytes, (byte) 0);
            Arrays.fill(encryptedBytes, (byte) 0);
            Arrays.fill(nonce, (byte) 0);
        }
    }

    /**
     * Decrypts an identity document and verifies its SHA-256 hash.
     * expectedHash must come from the database.
     */
    public byte[] retrieveAndVerifyDecryptedFile(
            String storageKey,
            String expectedHash
    ) throws IOException, GeneralSecurityException {

        if (expectedHash == null ||
                !expectedHash.matches("[a-fA-F0-9]{64}")) {

            throw new IllegalArgumentException(
                    "Invalid expected SHA-256 hash."
            );
        }

        byte[] decryptedBytes = retrieveDecryptedFile(storageKey);

        try {
            String actualHash =
                    hashService.generateSHA256(decryptedBytes);

            if (!expectedHash.equalsIgnoreCase(actualHash)) {
                throw new SecurityException(
                        "Identity document integrity verification failed."
                );
            }

            return decryptedBytes;

        } catch (RuntimeException e) {
            Arrays.fill(decryptedBytes, (byte) 0);
            throw e;
        }
    }

    /**
     * Safely deletes an encrypted identity document.
     * Only UUID-based storage keys are accepted.
     */
    public void deleteEncryptedFile(String storageKey)
            throws IOException {

        Path filePath = resolveStoragePath(storageKey);

        Files.deleteIfExists(filePath);
    }

    /**
     * Prevents path traversal by accepting UUID-based storage keys only.
     */
    private Path resolveStoragePath(String storageKey) {

        if (storageKey == null ||
                !storageKey.matches(
                        "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-" +
                                "[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-" +
                                "[0-9a-fA-F]{12}\\.enc"
                )) {

            throw new IllegalArgumentException(
                    "Invalid identity storage key."
            );
        }

        Path resolvedPath = storageDirectory
                .resolve(storageKey)
                .normalize();

        if (!resolvedPath.getParent().equals(storageDirectory)) {
            throw new SecurityException(
                    "Invalid identity storage path."
            );
        }

        return resolvedPath;
    }

    /**
     * Returns storage information without exposing file contents.
     */
    public static class StorageResult {

        private final String storageKey;
        private final String fileHash;
        private final long fileSize;

        public StorageResult(
                String storageKey,
                String fileHash,
                long fileSize
        ) {
            this.storageKey = storageKey;
            this.fileHash = fileHash;
            this.fileSize = fileSize;
        }

        public String getStorageKey() {
            return storageKey;
        }

        public String getFileHash() {
            return fileHash;
        }

        public long getFileSize() {
            return fileSize;
        }
    }
}
