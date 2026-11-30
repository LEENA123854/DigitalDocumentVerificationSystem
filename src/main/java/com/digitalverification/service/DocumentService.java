 package com.digitalverification.service;

import com.digitalverification.dao.AuditLogDAO;
import com.digitalverification.dao.DocumentDAO;
import com.digitalverification.dao.DocumentTypeDAO;
import com.digitalverification.dao.UserDAO;
import com.digitalverification.model.Document;
import com.digitalverification.model.DocumentType;
import com.digitalverification.model.User;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Date;
import java.util.List;

public class DocumentService {

    private final DocumentDAO documentDAO;
    private final DocumentTypeDAO documentTypeDAO;
    private final UserDAO userDAO;
    private final HashService hashService;
    private final DocumentIdService documentIdService;
    private final QRCodeService qrCodeService;
    private final AuditLogDAO auditLogDAO;

    private static final int MAX_HOLDER_NAME_LENGTH = 100;

    public DocumentService() {
        this.documentDAO = new DocumentDAO();
        this.documentTypeDAO = new DocumentTypeDAO();
        this.userDAO = new UserDAO();
        this.hashService = new HashService();
        this.documentIdService = new DocumentIdService();
        this.qrCodeService = new QRCodeService();
        this.auditLogDAO = new AuditLogDAO();
    }

    public DocumentService(
            DocumentDAO documentDAO,
            DocumentTypeDAO documentTypeDAO,
            UserDAO userDAO,
            HashService hashService) {

        this.documentDAO = documentDAO;
        this.documentTypeDAO = documentTypeDAO;
        this.userDAO = userDAO;
        this.hashService = hashService;
        this.documentIdService = new DocumentIdService();
        this.qrCodeService = new QRCodeService();
        this.auditLogDAO = new AuditLogDAO();
    }

    public boolean registerDocument(
            Document document,
            int executorUserId) {

        if (document == null) {
            throw new IllegalArgumentException(
                    "Document details cannot be null.");
        }

        User executor = userDAO.getUserById(executorUserId);

        if (executor == null
                || (!executor.isAdmin() && !executor.isIssuer())) {
            throw new IllegalArgumentException(
                    "Unauthorized: Only ADMIN or ISSUER can register documents.");
        }

        if (document.getDocTypeId() <= 0) {
            throw new IllegalArgumentException(
                    "Valid document type is required.");
        }

        DocumentType documentType =
                documentTypeDAO.getDocumentTypeById(
                        document.getDocTypeId());

        if (documentType == null || !documentType.isActive()) {
            throw new IllegalArgumentException(
                    "Selected document type is invalid or inactive.");
        }

        if (document.getHolderName() == null
                || document.getHolderName().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Holder name is required.");
        }

        String holderName = document.getHolderName().trim();

        if (holderName.length() > MAX_HOLDER_NAME_LENGTH) {
            throw new IllegalArgumentException(
                    "Holder name cannot exceed "
                            + MAX_HOLDER_NAME_LENGTH + " characters.");
        }

        if (document.getIssueDate() == null) {
            throw new IllegalArgumentException(
                    "Issue date is required.");
        }

        Date today = new Date(System.currentTimeMillis());

        if (document.getIssueDate().after(today)) {
            throw new IllegalArgumentException(
                    "Issue date cannot be in the future.");
        }

        String fileHash = document.getFileHash();

        if (fileHash == null
                || !fileHash.trim().matches("(?i)[0-9a-f]{64}")) {
            throw new IllegalArgumentException(
                    "A valid SHA-256 document hash is required.");
        }

        if (document.getFilePath() == null
                || document.getFilePath().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Document file path is required.");
        }

        document.setHolderName(holderName);
        document.setIssuerId(executorUserId);
        document.setFileHash(fileHash.trim().toLowerCase());
        document.setStatus("ACTIVE");

        String generatedDocId;

        do {
            generatedDocId = documentIdService.generateDocumentId();
        } while (documentDAO.getDocumentById(generatedDocId) != null);

        document.setDocId(generatedDocId);

        try {
            String generatedQrPath =
                    qrCodeService.generateQRCode(generatedDocId);

            document.setQrCodePath(generatedQrPath);

        } catch (Exception e) {
            throw new IllegalArgumentException(
                    "Unable to generate QR code for document.", e);
        }

        // Save document and then record the action.
        boolean saved = documentDAO.createDocument(document);

        if (saved) {
            try {
                System.out.println(
                        "AUDIT CHECK: calling logAction for "
                                + document.getDocId());

                boolean logged = auditLogDAO.logAction(
                        executorUserId,
                        "DOCUMENT_REGISTERED",
                        document.getDocId());

                System.out.println(
                        "AUDIT CHECK: logAction returned " + logged);

                if (!logged) {
                    System.err.println(
                            "Audit log could not be saved for "
                                    + document.getDocId());
                }

            } catch (Exception e) {
                System.err.println("Audit logging failed.");
                e.printStackTrace();
            }
        }

        return saved;
    }

    public boolean registerDocumentFromFile(
            Document document,
            int executorUserId,
            InputStream fileInputStream) throws IOException {

        if (document == null) {
            throw new IllegalArgumentException(
                    "Document details cannot be null.");
        }

        if (fileInputStream == null) {
            throw new IllegalArgumentException(
                    "Document file is required.");
        }

        String fileHash =
                hashService.generateSHA256(fileInputStream);

        if (fileHash == null
                || !fileHash.matches("(?i)[0-9a-f]{64}")) {
            throw new IllegalArgumentException(
                    "Unable to generate a valid SHA-256 hash.");
        }

        document.setFileHash(fileHash.toLowerCase());

        return registerDocument(document, executorUserId);
    }

    public Document getDocumentById(String docId) {

        if (docId == null || docId.trim().isEmpty()) {
            return null;
        }

        return documentDAO.getDocumentById(docId.trim());
    }

    public List<Document> getDocumentsByIssuer(int issuerUserId) {

        if (issuerUserId <= 0) {
            return List.of();
        }

        User issuer = userDAO.getUserById(issuerUserId);

        if (issuer == null || !issuer.isIssuer()) {
            throw new IllegalArgumentException(
                    "Unauthorized: Only an ISSUER can view issuer documents.");
        }

        return documentDAO.getDocumentsByIssuer(issuerUserId);
    }

    public List<Document> getDocumentsByHolder(int holderUserId) {

        if (holderUserId <= 0) {
            return List.of();
        }

        User holder = userDAO.getUserById(holderUserId);

        if (holder == null || !holder.isHolder()) {
            throw new IllegalArgumentException(
                    "Unauthorized: Invalid HOLDER account.");
        }

        return documentDAO.getDocumentsByHolder(holderUserId);
    }

    public List<Document> getAllDocuments(int executorUserId) {

        User executor = userDAO.getUserById(executorUserId);

        if (executor == null || !executor.isAdmin()) {
            throw new IllegalArgumentException(
                    "Unauthorized: Only an ADMIN can view all documents.");
        }

        return documentDAO.getAllDocuments();
    }

    public boolean revokeDocument(
            String docId,
            int executorUserId) {

        if (docId == null || docId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Document ID is required.");
        }

        User executor = userDAO.getUserById(executorUserId);

        if (executor == null
                || (!executor.isAdmin() && !executor.isIssuer())) {
            throw new IllegalArgumentException(
                    "Unauthorized: Only ADMIN or ISSUER can revoke documents.");
        }

        Document existingDocument =
                documentDAO.getDocumentById(docId.trim());

        if (existingDocument == null) {
            throw new IllegalArgumentException(
                    "Document not found.");
        }

        if ("REVOKED".equalsIgnoreCase(
                existingDocument.getStatus())) {
            throw new IllegalArgumentException(
                    "Document is already revoked.");
        }

        if (executor.isIssuer()
                && existingDocument.getIssuerId() != executorUserId) {
            throw new IllegalArgumentException(
                    "Unauthorized: Issuer can revoke only their own documents.");
        }

        boolean updated = documentDAO.updateStatus(
                docId.trim(),
                "REVOKED");

        if (updated) {
            try {
                boolean logged = auditLogDAO.logAction(
                        executorUserId,
                        "DOCUMENT_REVOKED",
                        docId.trim());

                if (!logged) {
                    System.err.println(
                            "Audit log could not be saved for "
                                    + docId.trim());
                }

            } catch (Exception e) {
                System.err.println("Audit logging failed.");
                e.printStackTrace();
            }
        }

        return updated;
    }
}
