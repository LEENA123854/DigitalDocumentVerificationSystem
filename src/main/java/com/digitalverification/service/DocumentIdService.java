package com.digitalverification.service;

import java.security.SecureRandom;

public class DocumentIdService {

    private static final String PREFIX = "DOC-";
    private static final int RANDOM_DIGITS = 6;

    private final SecureRandom secureRandom = new SecureRandom();

    /**
     * Generates a document ID in the format:
     * DOC-123456
     */
    public String generateDocumentId() {

        int minimum = 100000;
        int maximum = 999999;

        int randomNumber =
                minimum + secureRandom.nextInt(maximum - minimum + 1);

        return PREFIX + randomNumber;
    }

    /**
     * Validates the expected document ID format.
     */
    public boolean isValidDocumentId(String docId) {

        if (docId == null || docId.trim().isEmpty()) {
            return false;
        }

        return docId.trim().matches("^DOC-[0-9]{6}$");
    }
}