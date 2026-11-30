package com.digitalverification.service;

import com.digitalverification.dao.DocumentDAO;
import com.digitalverification.dao.VerificationDAO;
import com.digitalverification.model.Document;
import com.digitalverification.model.Verification;

import java.io.IOException;
import java.io.InputStream;

public class VerificationService {

    private final DocumentDAO documentDAO;
    private final VerificationDAO verificationDAO;
    private final HashService hashService;

    public VerificationService() {
        this.documentDAO = new DocumentDAO();
        this.verificationDAO = new VerificationDAO();
        this.hashService = new HashService();
    }

    /**
     * Verifies a document using only Document ID.
     */
    public String verifyByDocumentId(String docId,
                                     String verifierName,
                                     String verifierEmail) {

        if (docId == null || docId.trim().isEmpty()) {
            return "NOT_FOUND";
        }

        String cleanDocId = docId.trim();

        Document document =
                documentDAO.getDocumentById(cleanDocId);

        // Document does not exist
        if (document == null) {

            saveVerification(
                    cleanDocId,
                    verifierName,
                    verifierEmail,
                    "NOT_FOUND"
            );

            return "NOT_FOUND";
        }

        // Document has been revoked
        if (document.isRevoked()) {

            saveVerification(
                    cleanDocId,
                    verifierName,
                    verifierEmail,
                    "REVOKED"
            );

            return "REVOKED";
        }

        // Document exists and is active
        saveVerification(
                cleanDocId,
                verifierName,
                verifierEmail,
                "AUTHENTIC"
        );

        return "AUTHENTIC";
    }

    /**
     * Verifies a document using Document ID and uploaded file.
     * The uploaded file's SHA-256 hash is compared
     * with the hash stored in the database.
     */
    public String verifyByFile(String docId,
                               InputStream uploadedFile,
                               String verifierName,
                               String verifierEmail)
            throws IOException {

        if (docId == null || docId.trim().isEmpty()) {
            return "NOT_FOUND";
        }

        if (uploadedFile == null) {
            throw new IllegalArgumentException(
                    "Uploaded document file is required."
            );
        }

        String cleanDocId = docId.trim();

        Document document =
                documentDAO.getDocumentById(cleanDocId);

        // Document does not exist
        if (document == null) {

            saveVerification(
                    cleanDocId,
                    verifierName,
                    verifierEmail,
                    "NOT_FOUND"
            );

            return "NOT_FOUND";
        }

        // Document has been revoked
        if (document.isRevoked()) {

            saveVerification(
                    cleanDocId,
                    verifierName,
                    verifierEmail,
                    "REVOKED"
            );

            return "REVOKED";
        }

        // Generate SHA-256 hash of uploaded file
        String uploadedHash =
                hashService.generateSHA256(uploadedFile);

        // Compare uploaded hash with database hash
        boolean hashMatches =
                hashService.verifyHash(
                        document.getFileHash(),
                        uploadedHash
                );

        String result;

        if (hashMatches) {
            result = "AUTHENTIC";
        } else {
            result = "TAMPERED";
        }

        saveVerification(
                cleanDocId,
                verifierName,
                verifierEmail,
                result
        );

        return result;
    }

    /**
     * Saves verification history in database.
     */
    private void saveVerification(String docId,
                                  String verifierName,
                                  String verifierEmail,
                                  String result) {

        Verification verification =
                new Verification();

        verification.setDocId(docId);

        if (verifierName == null
                || verifierName.trim().isEmpty()) {

            verification.setVerifierName(
                    "Public Verifier"
            );

        } else {

            verification.setVerifierName(
                    verifierName.trim()
            );
        }

        if (verifierEmail == null
                || verifierEmail.trim().isEmpty()) {

            verification.setVerifierEmail("N/A");

        } else {

            verification.setVerifierEmail(
                    verifierEmail.trim()
            );
        }

        verification.setResult(result);

        verificationDAO.addVerificationRecord(
                verification
        );
    }
}