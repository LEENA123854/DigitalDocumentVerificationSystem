package com.digitalverification.service;

import com.digitalverification.dao.DocumentTypeDAO;
import com.digitalverification.dao.UserDAO;
import com.digitalverification.model.DocumentType;
import com.digitalverification.model.User;

import java.util.List;

public class DocumentTypeService {

    private final DocumentTypeDAO documentTypeDAO;
    private final UserDAO userDAO;

    private static final int MAX_NAME_LENGTH = 100;
    private static final int MAX_DESCRIPTION_LENGTH = 255;

    // Default Constructor
    public DocumentTypeService() {
        this.documentTypeDAO = new DocumentTypeDAO();
        this.userDAO = new UserDAO();
    }

    // Constructor injection for unit testing flexibility
    public DocumentTypeService(DocumentTypeDAO documentTypeDAO, UserDAO userDAO) {
        this.documentTypeDAO = documentTypeDAO;
        this.userDAO = userDAO;
    }

    public List<DocumentType> getAllDocumentTypes() {
        return documentTypeDAO.getAllDocumentTypes();
    }

    public List<DocumentType> getActiveDocumentTypes() {
        return documentTypeDAO.getActiveDocumentTypes();
    }

    public DocumentType getDocumentTypeById(int typeId) {
        if (typeId <= 0) {
            return null;
        }
        return documentTypeDAO.getDocumentTypeById(typeId);
    }

    public boolean addDocumentType(DocumentType docType, int executorUserId) {
        if (docType == null) {
            throw new IllegalArgumentException("Document type details cannot be null.");
        }

        // 1. RBAC Verification
        validateAdminExecutor(executorUserId);

        // 2. Input Sanitize & Validate
        String trimmedName = sanitizeAndValidateTypeName(docType.getTypeName());
        String trimmedDescription = sanitizeAndValidateDescription(docType.getDescription());

        // 3. Duplicate Name Prevention
        checkDuplicateTypeName(trimmedName, 0);

        // 4. Update the original object
        // DAO will set the generated typeId directly on this object.
        docType.setTypeName(trimmedName);
        docType.setDescription(trimmedDescription);

        // 5. Save to Database
        return documentTypeDAO.addDocumentType(docType);
    }

    public boolean updateDocumentType(DocumentType docType, int executorUserId) {
        if (docType == null || docType.getTypeId() <= 0) {
            throw new IllegalArgumentException("Invalid document type or ID for update.");
        }

        // 1. RBAC Verification
        validateAdminExecutor(executorUserId);

        // 2. Check if DocumentType exists
        DocumentType existingType = documentTypeDAO.getDocumentTypeById(docType.getTypeId());

        if (existingType == null) {
            throw new IllegalArgumentException(
                    "Document type with ID " + docType.getTypeId() + " does not exist."
            );
        }

        // 3. Input Sanitize & Validate
        String trimmedName = sanitizeAndValidateTypeName(docType.getTypeName());
        String trimmedDescription = sanitizeAndValidateDescription(docType.getDescription());

        // 4. Duplicate Name Prevention
        checkDuplicateTypeName(trimmedName, docType.getTypeId());

        // 5. Apply Updates
        existingType.setTypeName(trimmedName);
        existingType.setDescription(trimmedDescription);
        existingType.setActive(docType.isActive());

        return documentTypeDAO.updateDocumentType(existingType);
    }

    private void validateAdminExecutor(int executorUserId) {
        if (executorUserId <= 0) {
            throw new IllegalArgumentException(
                    "Unauthorized: Valid executor user ID is required."
            );
        }

        User executor = userDAO.getUserById(executorUserId);

        if (executor == null || !executor.isAdmin()) {
            throw new IllegalArgumentException(
                    "Unauthorized: Only an ADMIN can manage document types."
            );
        }
    }

    private String sanitizeAndValidateTypeName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Document type name is required.");
        }

        String trimmed = name.trim();

        if (trimmed.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException(
                    "Document type name cannot exceed "
                            + MAX_NAME_LENGTH + " characters."
            );
        }

        return trimmed;
    }

    private String sanitizeAndValidateDescription(String description) {
        if (description == null || description.trim().isEmpty()) {
            return "";
        }

        String trimmed = description.trim();

        if (trimmed.length() > MAX_DESCRIPTION_LENGTH) {
            throw new IllegalArgumentException(
                    "Description cannot exceed "
                            + MAX_DESCRIPTION_LENGTH + " characters."
            );
        }

        return trimmed;
    }

    private void checkDuplicateTypeName(String name, int currentTypeId) {
        List<DocumentType> allTypes = documentTypeDAO.getAllDocumentTypes();

        for (DocumentType type : allTypes) {
            if (type.getTypeName().equalsIgnoreCase(name)) {

                if (currentTypeId == 0 || type.getTypeId() != currentTypeId) {
                    throw new IllegalArgumentException(
                            "A document type named '" + name + "' already exists."
                    );
                }
            }
        }
    }
}

