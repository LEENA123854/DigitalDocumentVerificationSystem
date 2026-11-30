
package com.digitalverification.controller;

import com.digitalverification.service.VerificationService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;

@WebServlet("/verify-file")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 10 * 1024 * 1024,
        maxRequestSize = 12 * 1024 * 1024
)
public class VerifyFileServlet extends HttpServlet {

    private VerificationService verificationService;

    @Override
    public void init() {
        verificationService = new VerificationService();
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        String docId = request.getParameter("docId");
        Part filePart = request.getPart("documentFile");

        if (docId == null || docId.trim().isEmpty()
                || filePart == null || filePart.getSize() == 0) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Document ID and file are required."
            );
            return;
        }

        String result;

        try (InputStream inputStream = filePart.getInputStream()) {
            result = verificationService.verifyByFile(
                    docId.trim(),
                    inputStream,
                    "Public Verifier",
                    "N/A"
            );
        } catch (IllegalArgumentException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );
            return;
        }

        String message;

        switch (result) {
            case "AUTHENTIC":
                message = "The uploaded file matches the registered document.";
                break;
            case "TAMPERED":
                message = "The uploaded file does not match the registered document.";
                break;
            case "REVOKED":
                message = "This document has been revoked by the issuer.";
                break;
            default:
                message = "The document could not be found or verified.";
                break;
        }

        String statusClass = "AUTHENTIC".equals(result)
                ? "status-authentic"
                : "status-invalid";

        String contextPath = request.getContextPath();

        response.getWriter().println("<!DOCTYPE html>");
        response.getWriter().println(
                "<html lang='en'><head>"
                        + "<meta charset='UTF-8'>"
                        + "<meta name='viewport' content='width=device-width, initial-scale=1.0'>"
                        + "<meta name='theme-color' content='#08111f'>"
                        + "<title>File Verification Result</title>"
                        + "<link rel='stylesheet' href='"
                        + contextPath
                        + "/css/style.css'>"
                        + "</head><body>"
                        + "<div class='container'>"
                        + "<div class='header'>"
                        + "<h1>Digital Document Verification</h1>"
                        + "<p>File Verification Result</p>"
                        + "</div>"
                        + "<div class='content'>"
                        + "<h2 class='section-title'>Verification Result</h2>"
                        + "<div class='status-box " + statusClass + "'>"
                        + "<h2>" + escapeHtml(result) + "</h2>"
                        + "<p>" + escapeHtml(message) + "</p>"
                        + "</div>"
                        + "<p><a href='"
                        + contextPath
                        + "/verify.jsp'>Verify another document</a></p>"
                        + "</div>"
                        + "<div class='footer'>"
                        + "Digital Document Verification System"
                        + "</div>"
                        + "</div></body></html>"
        );
    }

    private String escapeHtml(String value) {
        if (value == null) {
            return "";
        }

        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
