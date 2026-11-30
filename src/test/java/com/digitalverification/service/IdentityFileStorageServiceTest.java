
package com.digitalverification.service;

import org.junit.jupiter.api.Test;

import javax.crypto.AEADBadTagException;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class IdentityFileStorageServiceTest {

    // Test 1: Successful encryption and decryption
    @Test
    void shouldEncryptAndDecryptFileSuccessfully() throws Exception {

        IdentityFileStorageService service =
                new IdentityFileStorageService();

        byte[] originalData = (
                "%PDF-1.4\n" +
                        "DOCVERIFY ENCRYPTION TEST\n" +
                        "%%EOF"
        ).getBytes(StandardCharsets.UTF_8);

        IdentityFileStorageService.StorageResult result =
                service.storeEncryptedFile(
                        new ByteArrayInputStream(originalData),
                        "application/pdf",
                        originalData.length
                );

        byte[] decryptedData =
                service.retrieveDecryptedFile(
                        result.getStorageKey()
                );

        try {
            assertArrayEquals(originalData, decryptedData);

            assertEquals(
                    new HashService().generateSHA256(originalData),
                    result.getFileHash()
            );

            System.out.println("Encryption successful.");
            System.out.println("Decryption successful.");
            System.out.println("SHA-256 hash generated.");
        } finally {
            Arrays.fill(decryptedData, (byte) 0);
        }
    }

    // Test 2: Reject tampered encrypted file
    @Test
    void shouldRejectTamperedEncryptedFile() throws Exception {

        IdentityFileStorageService service =
                new IdentityFileStorageService();

        byte[] originalData = (
                "%PDF-1.4\n" +
                        "DOCVERIFY TAMPER TEST\n" +
                        "%%EOF"
        ).getBytes(StandardCharsets.UTF_8);

        IdentityFileStorageService.StorageResult result =
                service.storeEncryptedFile(
                        new ByteArrayInputStream(originalData),
                        "application/pdf",
                        originalData.length
                );

        String storageDirectory =
                System.getenv("DOCVERIFY_IDENTITY_STORAGE_DIR");

        Path directory;

        if (storageDirectory == null ||
                storageDirectory.isBlank()) {

            directory = Path.of(
                    System.getProperty("user.home"),
                    ".docverify",
                    "identity-private"
            );

        } else {
            directory = Path.of(storageDirectory);
        }

        Path encryptedFile =
                directory.resolve(result.getStorageKey());

        byte[] encryptedBytes =
                Files.readAllBytes(encryptedFile);

        try {
            encryptedBytes[encryptedBytes.length - 1] ^= 1;

            Files.write(
                    encryptedFile,
                    encryptedBytes,
                    StandardOpenOption.WRITE,
                    StandardOpenOption.TRUNCATE_EXISTING
            );
        } finally {
            Arrays.fill(encryptedBytes, (byte) 0);
        }

        assertThrows(
                AEADBadTagException.class,
                () -> service.retrieveDecryptedFile(
                        result.getStorageKey()
                )
        );

        System.out.println("Tampered file rejected successfully.");
    }

    // Test 3: Verify file using the correct SHA-256 hash
    @Test
    void shouldVerifyDecryptedFileWithCorrectHash() throws Exception {

        IdentityFileStorageService service =
                new IdentityFileStorageService();

        byte[] originalData = (
                "%PDF-1.4\n" +
                        "DOCVERIFY HASH TEST\n" +
                        "%%EOF"
        ).getBytes(StandardCharsets.UTF_8);

        IdentityFileStorageService.StorageResult result =
                service.storeEncryptedFile(
                        new ByteArrayInputStream(originalData),
                        "application/pdf",
                        originalData.length
                );

        byte[] verifiedData =
                service.retrieveAndVerifyDecryptedFile(
                        result.getStorageKey(),
                        result.getFileHash()
                );

        try {
            assertArrayEquals(originalData, verifiedData);

            System.out.println(
                    "Correct SHA-256 hash verified successfully."
            );
        } finally {
            Arrays.fill(verifiedData, (byte) 0);
        }
    }

    // Test 4: Reject file when SHA-256 hash is incorrect
    @Test
    void shouldRejectFileWithIncorrectHash() throws Exception {

        IdentityFileStorageService service =
                new IdentityFileStorageService();

        byte[] originalData = (
                "%PDF-1.4\n" +
                        "DOCVERIFY WRONG HASH TEST\n" +
                        "%%EOF"
        ).getBytes(StandardCharsets.UTF_8);

        IdentityFileStorageService.StorageResult result =
                service.storeEncryptedFile(
                        new ByteArrayInputStream(originalData),
                        "application/pdf",
                        originalData.length
                );

        String incorrectHash = "0".repeat(64);

        assertThrows(
                SecurityException.class,
                () -> service.retrieveAndVerifyDecryptedFile(
                        result.getStorageKey(),
                        incorrectHash
                )
        );

        System.out.println(
                "Incorrect SHA-256 hash rejected successfully."
        );
    }
}
