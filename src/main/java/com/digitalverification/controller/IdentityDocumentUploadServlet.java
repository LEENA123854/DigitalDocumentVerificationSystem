
package com.digitalverification.controller;

import com.digitalverification.service.IdentityDocumentUploadService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.sql.SQLException;

@WebServlet("/upload-identity")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 10 * 1024 * 1024,
        maxRequestSize = 12 * 1024 * 1024
)
public class IdentityDocumentUploadServlet extends HttpServlet {

    private IdentityDocumentUploadService uploadService;

    @Override
    public void init() throws ServletException {
        try {
            uploadService = new IdentityDocumentUploadService();
        } catch (IOException | IllegalStateException e) {
            throw new ServletException(
                    "Identity upload service could not be initialized.",
                    e
            );
        }
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (!isLoggedIn(session)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        request.getRequestDispatcher("/upload-identity.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        if (!isLoggedIn(session)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            int userId = Integer.parseInt(
                    session.getAttribute("userId").toString()
            );

            String identityType =
                    request.getParameter("identityType");

            String maskedDocumentNumber =
                    request.getParameter("maskedDocumentNumber");

            if (maskedDocumentNumber != null &&
                    maskedDocumentNumber.isBlank()) {
                maskedDocumentNumber = null;
            }

            if (maskedDocumentNumber != null &&
                    maskedDocumentNumber.length() > 50) {
                throw new IllegalArgumentException(
                        "Masked document number is too long."
                );
            }

            Part filePart = request.getPart("identityFile");

            if (filePart == null || filePart.getSize() == 0) {
                throw new IllegalArgumentException(
                        "Please select an identity document."
                );
            }

            try (InputStream inputStream = filePart.getInputStream()) {

                uploadService.uploadIdentityDocument(
                        userId,
                        identityType,
                        inputStream,
                        filePart.getContentType(),
                        filePart.getSize(),
                        maskedDocumentNumber
                );
            }

            request.setAttribute(
                    "successMessage",
                    "Identity document uploaded successfully. It is pending review."
            );

        } catch (IllegalArgumentException e) {

            request.setAttribute("errorMessage", e.getMessage());

        } catch (ServletException e) {

            request.setAttribute(
                    "errorMessage",
                    "File upload failed. Please select a supported file under 10 MB."
            );

        } catch (GeneralSecurityException | SQLException e) {

            log("Identity document upload failed.", e);

            request.setAttribute(
                    "errorMessage",
                    "Identity document could not be saved. Please try again."
            );

        } catch (Exception e) {

            log("Unexpected identity upload error.", e);

            request.setAttribute(
                    "errorMessage",
                    "An unexpected error occurred during upload."
            );
        }

        request.getRequestDispatcher("/upload-identity.jsp")
                .forward(request, response);
    }

    private boolean isLoggedIn(HttpSession session) {

        if (session == null ||
                session.getAttribute("userId") == null) {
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
}
