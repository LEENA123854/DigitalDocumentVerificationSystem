
package com.digitalverification.service;

import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.List;

public class HashService {

    private static final String HASH_ALGORITHM = "SHA-256";
    private static final int BUFFER_SIZE = 8192;

    public static final long MAX_FILE_SIZE_BYTES = 10 * 1024 * 1024;

    private static final List<String> APPROVED_MIME_TYPES = Arrays.asList(
            "application/pdf",
            "image/png",
            "image/jpeg",
            "image/jpg"
    );

    public String generateSHA256(byte[] fileBytes) {
        if (fileBytes == null) {
            return null;
        }

        try {
            MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);
            byte[] hashBytes = digest.digest(fileBytes);
            return bytesToHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not supported by JVM", e);
        }
    }

    public String generateSHA256(InputStream inputStream) throws IOException {
        if (inputStream == null) {
            return null;
        }

        try {
            MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);
            byte[] buffer = new byte[BUFFER_SIZE];
            int bytesRead;

            while ((bytesRead = inputStream.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }

            return bytesToHex(digest.digest());
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not supported by JVM", e);
        }
    }

    public boolean verifyHash(String hashA, String hashB) {
        if (hashA == null || hashB == null) {
            return false;
        }

        String cleanA = hashA.trim();
        String cleanB = hashB.trim();

        if (cleanA.length() != 64 || cleanB.length() != 64) {
            return false;
        }

        return cleanA.equalsIgnoreCase(cleanB);
    }

    public boolean isValidFileType(String contentType) {
        if (contentType == null || contentType.trim().isEmpty()) {
            return false;
        }

        return APPROVED_MIME_TYPES.contains(contentType.trim().toLowerCase());
    }

    public boolean isValidFileSize(long fileSize) {
        return fileSize > 0 && fileSize <= MAX_FILE_SIZE_BYTES;
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder(bytes.length * 2);

        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);

            if (hex.length() == 1) {
                hexString.append('0');
            }

            hexString.append(hex);
        }

        return hexString.toString();
    }
}
