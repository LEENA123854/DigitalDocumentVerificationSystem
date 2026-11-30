
package com.digitalverification.controller;

import com.digitalverification.model.Document;
import com.digitalverification.service.DocumentService;
import com.digitalverification.service.DocumentTypeService;
import com.digitalverification.service.FileStorageService;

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
import java.sql.Date;
import java.time.LocalDate;

@WebServlet("/register-document")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 10 * 1024 * 1024,
        maxRequestSize = 12 * 1024 * 1024
)
public class RegisterDocumentServlet extends HttpServlet {

    private final DocumentTypeService documentTypeService =
            new DocumentTypeService();

    private final DocumentService documentService =
            new DocumentService();

    private final FileStorageService fileStorageService =
            new FileStorageService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String role = (String) session.getAttribute("userRole");

        if (!"ISSUER".equals(role) && !"ADMIN".equals(role)) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "You are not authorized to access this page."
            );
            return;
        }

        request.setAttribute(
                "documentTypes",
                documentTypeService.getActiveDocumentTypes()
        );

        request.getRequestDispatcher("/register-document.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String role = (String) session.getAttribute("userRole");

        if (!"ISSUER".equals(role) && !"ADMIN".equals(role)) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "You are not authorized to register documents."
            );
            return;
        }

        Part filePart = null;
        String savedFilePath = null;

        try {
            int userId = Integer.parseInt(
                    session.getAttribute("userId").toString()
            );

            int docTypeId = Integer.parseInt(
                    request.getParameter("docTypeId")
            );

            String holderName = request.getParameter("holderName");
            String holderIdValue = request.getParameter("holderId");
            String issueDateValue = request.getParameter("issueDate");

            if (holderName == null || holderName.trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "Holder name is required."
                );
            }

            if (issueDateValue == null || issueDateValue.isBlank()) {
                throw new IllegalArgumentException(
                        "Issue date is required."
                );
            }

            LocalDate localIssueDate = LocalDate.parse(issueDateValue);

            if (localIssueDate.isAfter(LocalDate.now())) {
                throw new IllegalArgumentException(
                        "Issue date cannot be in the future."
                );
            }

            Integer holderId = null;

            if (holderIdValue != null && !holderIdValue.isBlank()) {
                holderId = Integer.valueOf(holderIdValue);

                if (holderId <= 0) {
                    throw new IllegalArgumentException(
                            "Holder ID must be a positive number."
                    );
                }
            }

            filePart = request.getPart("documentFile");

            if (filePart == null || filePart.getSize() == 0) {
                throw new IllegalArgumentException(
                        "Please select a document file."
                );
            }

            // Save the uploaded file after file type and size validation.
            try (InputStream input = filePart.getInputStream()) {
                savedFilePath = fileStorageService.saveFile(
                        input,
                        filePart.getSubmittedFileName(),
                        filePart.getContentType(),
                        filePart.getSize()
                );
            }

            Document document = new Document();

            document.setDocTypeId(docTypeId);
            document.setHolderName(holderName.trim());
            document.setHolderId(holderId);
            document.setIssueDate(Date.valueOf(localIssueDate));
            document.setFilePath(savedFilePath);

            // Hash the actual uploaded file content.
            try (InputStream input = filePart.getInputStream()) {
                document.setFileHash(
                        fileStorageService.calculateFileHash(input)
                );
            }

            boolean registered =
                    documentService.registerDocument(document, userId);

            if (!registered) {
                throw new IllegalStateException(
                        "Document could not be saved in the database."
                );
            }

            request.setAttribute("documentId", document.getDocId());
            request.setAttribute("qrCodePath", document.getQrCodePath());
            request.setAttribute(
                    "successMessage",
                    "Document registered successfully."
            );

            request.getRequestDispatcher("/registration-success.jsp")
                    .forward(request, response);

        } catch (IllegalArgumentException | IllegalStateException e) {

            request.setAttribute("errorMessage", e.getMessage());
            request.setAttribute(
                    "documentTypes",
                    documentTypeService.getActiveDocumentTypes()
            );

            request.getRequestDispatcher("/register-document.jsp")
                    .forward(request, response);

        } catch (ServletException e) {

            // Includes multipart upload errors.
            request.setAttribute(
                    "errorMessage",
                    "File upload failed. Please select a supported file under 10 MB."
            );
            request.setAttribute(
                    "documentTypes",
                    documentTypeService.getActiveDocumentTypes()
            );

            request.getRequestDispatcher("/register-document.jsp")
                    .forward(request, response);

        } catch (Exception e) {

            log("Document registration failed.", e);

            request.setAttribute(
                    "errorMessage",
                    "Registration failed due to a server error. Please check the server log."
            );
            request.setAttribute(
                    "documentTypes",
                    documentTypeService.getActiveDocumentTypes()
            );

            request.getRequestDispatcher("/register-document.jsp")
                    .forward(request, response);
        }
    }
}
