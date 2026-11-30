
package com.digitalverification.service;

import com.digitalverification.dao.IdentityDocumentDAO;
import com.digitalverification.model.IdentityDocument;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class IdentityDocumentVerificationServiceTest {

    private IdentityDocumentDAO identityDocumentDAO;
    private IdentityFileStorageService identityFileStorageService;
    private IdentityDocumentVerificationService verificationService;

    @BeforeEach
    void setUp() {

        identityDocumentDAO = mock(IdentityDocumentDAO.class);

        identityFileStorageService =
                mock(IdentityFileStorageService.class);

        verificationService =
                new IdentityDocumentVerificationService(
                        identityDocumentDAO,
                        identityFileStorageService
                );
    }

    @Test
    void shouldRetrieveAndVerifyDocumentSuccessfully() throws Exception {

        long documentId = 1L;
        int userId = 2;

        String storageKey = "12345678-1234-1234-1234-123456789abc.enc";
        String expectedHash = "a".repeat(64);

        byte[] expectedFile = "Identity Document".getBytes();

        IdentityDocument document = mock(IdentityDocument.class);

        when(identityDocumentDAO.getIdentityDocumentByIdAndUserId(
                documentId, userId
        )).thenReturn(document);

        when(document.getStorageKey()).thenReturn(storageKey);
        when(document.getFileHash()).thenReturn(expectedHash);

        when(identityFileStorageService.retrieveAndVerifyDecryptedFile(
                storageKey, expectedHash
        )).thenReturn(expectedFile);

        byte[] actualFile =
                verificationService.retrieveAndVerifyIdentityDocument(
                        documentId, userId
                );

        assertArrayEquals(expectedFile, actualFile);

        verify(identityDocumentDAO).getIdentityDocumentByIdAndUserId(
                documentId, userId
        );

        verify(identityFileStorageService).retrieveAndVerifyDecryptedFile(
                storageKey, expectedHash
        );
    }

    @Test
    void shouldRejectWhenDocumentIsNotFound() throws Exception {

        when(identityDocumentDAO.getIdentityDocumentByIdAndUserId(
                1L, 2
        )).thenReturn(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> verificationService
                        .retrieveAndVerifyIdentityDocument(1L, 2)
        );

        verifyNoInteractions(identityFileStorageService);
    }

    @Test
    void shouldRejectInvalidDocumentId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> verificationService
                        .retrieveAndVerifyIdentityDocument(0L, 2)
        );

        verifyNoInteractions(
                identityDocumentDAO,
                identityFileStorageService
        );
    }

    @Test
    void shouldRejectInvalidUserId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> verificationService
                        .retrieveAndVerifyIdentityDocument(1L, 0)
        );

        verifyNoInteractions(
                identityDocumentDAO,
                identityFileStorageService
        );
    }
}
