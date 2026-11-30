
package com.digitalverification.service;

import com.digitalverification.constants.IdentityType;
import com.digitalverification.dao.IdentityDocumentDAO;
import com.digitalverification.model.IdentityDocument;

import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.sql.SQLException;

public class IdentityDocumentUploadService {

    private final IdentityDocumentDAO identityDocumentDAO;
    private final IdentityFileStorageService fileStorageService;

    // Default constructor
    public IdentityDocumentUploadService()
            throws IOException {

        this.identityDocumentDAO = new IdentityDocumentDAO();
        this.fileStorageService = new IdentityFileStorageService();
    }

    // Constructor for dependency injection and unit testing
    public IdentityDocumentUploadService(
            IdentityDocumentDAO identityDocumentDAO,
            IdentityFileStorageService fileStorageService) {

        if (identityDocumentDAO == null ||
                fileStorageService == null) {

            throw new IllegalArgumentException(
                    "DAO and file storage service are required."
            );
        }

        this.identityDocumentDAO = identityDocumentDAO;
        this.fileStorageService = fileStorageService;
    }

    /**
     * Uploads and securely stores an identity document.
     *
     * The original document is encrypted before its database
     * record is created. If database insertion fails, the
     * encrypted file is deleted as a cleanup attempt.
     */
    public IdentityDocument uploadIdentityDocument(
            int userId,
            String identityType,
            InputStream inputStream,
            String contentType,
            long fileSize,
            String maskedDocumentNumber
    ) throws IOException, GeneralSecurityException, SQLException {

        validateUploadDetails(
                userId,
                identityType,
                inputStream
        );

        // Encrypt and store the uploaded file
        IdentityFileStorageService.StorageResult storageResult =
                fileStorageService.storeEncryptedFile(
                        inputStream,
                        contentType,
                        fileSize
                );

        // Prepare the database record
        IdentityDocument document = new IdentityDocument(
                userId,
                identityType,
                storageResult.getStorageKey(),
                storageResult.getFileHash(),
                maskedDocumentNumber
        );

        try {
            // Save document details in the database
            identityDocumentDAO.saveIdentityDocument(document);

            return document;

        } catch (SQLException | RuntimeException e) {

            // Remove encrypted file if database insertion fails
            try {
                fileStorageService.deleteEncryptedFile(
                        storageResult.getStorageKey()
                );

            } catch (IOException cleanupException) {
                e.addSuppressed(cleanupException);
            }

            throw e;
        }
    }

    // Validate user ID, identity type and uploaded file
    private void validateUploadDetails(
            int userId,
            String identityType,
            InputStream inputStream) {

        if (userId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid user ID."
            );
        }

        if (inputStream == null) {
            throw new IllegalArgumentException(
                    "Please select an identity document."
            );
        }

        if (!isValidIdentityType(identityType)) {
            throw new IllegalArgumentException(
                    "Invalid identity document type."
            );
        }
    }

    // Allow only identity types supported by the database
    private boolean isValidIdentityType(String identityType) {

        return IdentityType.PASSPORT.equals(identityType)
                || IdentityType.DRIVING_LICENSE.equals(identityType)
                || IdentityType.VOTER_ID.equals(identityType)
                || IdentityType.PAN.equals(identityType)
                || IdentityType.AADHAAR.equals(identityType);
    }
}
