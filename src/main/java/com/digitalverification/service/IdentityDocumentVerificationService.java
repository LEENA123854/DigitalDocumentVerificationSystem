
package com.digitalverification.service;

import com.digitalverification.dao.IdentityDocumentDAO;
import com.digitalverification.model.IdentityDocument;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.sql.SQLException;

public class IdentityDocumentVerificationService {

    private final IdentityDocumentDAO identityDocumentDAO;
    private final IdentityFileStorageService identityFileStorageService;

    // Default constructor for actual application use
    public IdentityDocumentVerificationService() throws IOException {

        this(
                new IdentityDocumentDAO(),
                new IdentityFileStorageService()
        );
    }

    // Constructor for unit testing with Mockito
    public IdentityDocumentVerificationService(
            IdentityDocumentDAO identityDocumentDAO,
            IdentityFileStorageService identityFileStorageService
    ) {

        if (identityDocumentDAO == null ||
                identityFileStorageService == null) {
            throw new IllegalArgumentException(
                    "Dependencies cannot be null."
            );
        }

        this.identityDocumentDAO = identityDocumentDAO;
        this.identityFileStorageService = identityFileStorageService;
    }

    /**
     * Retrieves an identity document belonging to the specified user
     * and verifies its SHA-256 hash against the database hash.
     */
    public byte[] retrieveAndVerifyIdentityDocument(
            long identityDocumentId,
            int userId
    ) throws SQLException, IOException, GeneralSecurityException {

        if (identityDocumentId <= 0 || userId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid identity document ID or user ID."
            );
        }

        // Fetch document using both document ID and owner ID
        IdentityDocument document =
                identityDocumentDAO.getIdentityDocumentByIdAndUserId(
                        identityDocumentId,
                        userId
                );

        if (document == null) {
            throw new IllegalArgumentException(
                    "Identity document not found or access denied."
            );
        }

        // Retrieve storage key and expected hash from database
        String storageKey = document.getStorageKey();
        String expectedHash = document.getFileHash();

        // Decrypt the file and verify its SHA-256 hash
        return identityFileStorageService
                .retrieveAndVerifyDecryptedFile(
                        storageKey,
                        expectedHash
                );
    }
}
