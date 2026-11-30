
package com.digitalverification.controller;

import com.digitalverification.dao.IdentityDocumentDAO;
import com.digitalverification.model.IdentityDocument;
import com.digitalverification.service.IdentityFileStorageService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.sql.SQLException;

@WebServlet("/admin/identity-document-preview")
public class ViewIdentityDocumentServlet extends HttpServlet {

    private IdentityDocumentDAO identityDocumentDAO;
    private IdentityFileStorageService fileStorageService;

    @Override
    public void init() throws ServletException {
        identityDocumentDAO = new IdentityDocumentDAO();

        try {
            fileStorageService = new IdentityFileStorageService();
        } catch (IOException | IllegalStateException e) {
            throw new ServletException(
                    "Identity file storage could not be initialized.", e
            );
        }
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        // Check login
        if (!isLoggedIn(session)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Only ADMIN can preview identity documents
        if (!isAdmin(session)) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Only administrators can preview identity documents."
            );
            return;
        }

        byte[] decryptedFile = null;

        try {
            // Get document ID
            long documentId = Long.parseLong(
                    request.getParameter("identityDocumentId")
            );

            if (documentId <= 0) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid document ID."
                );
                return;
            }

            // Fetch document from database
            IdentityDocument document =
                    identityDocumentDAO.getIdentityDocumentById(documentId);

            if (document == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Identity document not found."
                );
                return;
            }

            // Only pending documents can be previewed for review
            if (!"PENDING".equals(document.getStatus())) {
                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "This document is not pending review."
                );
                return;
            }

            // Decrypt and verify SHA-256 hash
            decryptedFile =
                    fileStorageService.retrieveAndVerifyDecryptedFile(
                            document.getStorageKey(),
                            document.getFileHash()
                    );

            // Detect supported file type using file signature
            String contentType;
            String extension;

            if (isPdf(decryptedFile)) {
                contentType = "application/pdf";
                extension = "pdf";

            } else if (isPng(decryptedFile)) {
                contentType = "image/png";
                extension = "png";

            } else if (isJpeg(decryptedFile)) {
                contentType = "image/jpeg";
                extension = "jpg";

            } else {
                response.sendError(
                        HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE,
                        "Unsupported document format."
                );
                return;
            }

            // Security headers
            response.setHeader("X-Content-Type-Options", "nosniff");
            response.setHeader("Cache-Control", "no-store, private");
            response.setHeader(
                    "Content-Security-Policy",
                    "default-src 'none'; sandbox"
            );

            response.setContentType(contentType);

            response.setHeader(
                    "Content-Disposition",
                    "inline; filename=\"identity-document-"
                            + documentId + "." + extension + "\""
            );

            response.setContentLength(decryptedFile.length);

            // Send verified file to browser
            response.getOutputStream().write(decryptedFile);
            response.getOutputStream().flush();

        } catch (NumberFormatException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid document ID."
            );

        } catch (SQLException e) {

            log("Database error while retrieving identity document.", e);

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to retrieve identity document."
            );

        } catch (GeneralSecurityException | SecurityException e) {

            log("Identity document security verification failed.", e);

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Document integrity verification failed."
            );

        } catch (IllegalArgumentException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid identity document request."
            );

        } finally {

            // Clear decrypted file bytes from memory
            if (decryptedFile != null) {
                java.util.Arrays.fill(decryptedFile, (byte) 0);
            }
        }
    }

    private boolean isLoggedIn(HttpSession session) {

        if (session == null
                || session.getAttribute("userId") == null) {
            return false;
        }

        try {
            return Integer.parseInt(
                    session.getAttribute("userId").toString()
            ) > 0;

        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean isAdmin(HttpSession session) {
        return session != null
                && "ADMIN".equals(session.getAttribute("userRole"));
    }

    // Check PDF signature
    private boolean isPdf(byte[] file) {
        return file != null
                && file.length >= 5
                && file[0] == '%'
                && file[1] == 'P'
                && file[2] == 'D'
                && file[3] == 'F'
                && file[4] == '-';
    }

    // Check PNG signature
    private boolean isPng(byte[] file) {

        byte[] signature = {
                (byte) 0x89, 0x50, 0x4E, 0x47,
                0x0D, 0x0A, 0x1A, 0x0A
        };

        if (file == null || file.length < signature.length) {
            return false;
        }

        for (int i = 0; i < signature.length; i++) {
            if (file[i] != signature[i]) {
                return false;
            }
        }

        return true;
    }

    // Check JPEG signature
    private boolean isJpeg(byte[] file) {
        return file != null
                && file.length >= 3
                && (file[0] & 0xFF) == 0xFF
                && (file[1] & 0xFF) == 0xD8
                && (file[2] & 0xFF) == 0xFF;
    }
}
