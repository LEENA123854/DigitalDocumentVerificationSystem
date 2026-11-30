package com.digitalverification.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

public class FileStorageService {

    private static final String UPLOAD_DIRECTORY = "uploads";

    private final HashService hashService;

    public FileStorageService() {
        this.hashService = new HashService();
    }

    /**
     * Saves an uploaded file after validating its type and size.
     *
     * @param inputStream uploaded file stream
     * @param originalFileName original file name
     * @param contentType MIME type of the file
     * @param fileSize size of the uploaded file
     * @return stored file path
     */
    public String saveFile(InputStream inputStream,
                           String originalFileName,
                           String contentType,
                           long fileSize) throws IOException {

        if (inputStream == null) {
            throw new IllegalArgumentException("File data is required.");
        }

        if (originalFileName == null || originalFileName.trim().isEmpty()) {
            throw new IllegalArgumentException("File name is required.");
        }

        if (!hashService.isValidFileType(contentType)) {
            throw new IllegalArgumentException(
                    "Invalid file type. Only PDF, PNG, and JPEG files are allowed."
            );
        }

        if (!hashService.isValidFileSize(fileSize)) {
            throw new IllegalArgumentException(
                    "Invalid file size. Maximum allowed size is 10 MB."
            );
        }

        String extension = getFileExtension(originalFileName);

        if (extension.isEmpty()) {
            throw new IllegalArgumentException("File extension is required.");
        }

        String safeFileName =
                UUID.randomUUID().toString() + extension;

        Path uploadDirectory =
                Paths.get(UPLOAD_DIRECTORY).toAbsolutePath().normalize();

        Files.createDirectories(uploadDirectory);

        Path targetPath =
                uploadDirectory.resolve(safeFileName).normalize();

        // Security check: file must remain inside upload directory.
        if (!targetPath.getParent().equals(uploadDirectory)) {
            throw new IOException("Invalid file storage path.");
        }

        Files.copy(
                inputStream,
                targetPath,
                StandardCopyOption.REPLACE_EXISTING
        );

        return targetPath.toString();
    }

    /**
     * Calculates SHA-256 hash of an uploaded file.
     */
    public String calculateFileHash(InputStream inputStream)
            throws IOException {

        if (inputStream == null) {
            throw new IllegalArgumentException("File data is required.");
        }

        return hashService.generateSHA256(inputStream);
    }

    /**
     * Returns the file extension.
     */
    private String getFileExtension(String fileName) {

        String cleanFileName =
                Paths.get(fileName).getFileName().toString();

        int lastDot =
                cleanFileName.lastIndexOf('.');

        if (lastDot <= 0 || lastDot == cleanFileName.length() - 1) {
            return "";
        }

        return cleanFileName.substring(lastDot).toLowerCase();
    }
}