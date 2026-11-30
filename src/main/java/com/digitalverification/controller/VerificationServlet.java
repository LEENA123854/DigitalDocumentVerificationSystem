 package com.digitalverification.controller;

import com.digitalverification.dao.DocumentDAO;
import com.digitalverification.dao.UserDAO;
import com.digitalverification.model.Document;
import com.digitalverification.model.User;
import com.digitalverification.service.VerificationService;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/verify")
public class VerificationServlet extends HttpServlet {

    private VerificationService verificationService;
    private DocumentDAO documentDAO;
    private UserDAO userDAO;

    @Override
    public void init() {
        verificationService = new VerificationService();
        documentDAO = new DocumentDAO();
        userDAO = new UserDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws IOException {

        response.setContentType("text/html;charset=UTF-8");

        String docId = request.getParameter("docId");

        if (docId == null || docId.trim().isEmpty()) {
            response.getWriter().println(
                    "<h2>Please provide a Document ID.</h2>"
            );
            return;
        }

        docId = docId.trim();

        String result = verificationService.verifyByDocumentId(
                docId,
                "Public Verifier",
                "N/A"
        );

        Document document = documentDAO.getDocumentById(docId);

        String statusClass = "AUTHENTIC".equals(result)
                ? "status-authentic"
                : "status-invalid";

        response.getWriter().println("<!DOCTYPE html>");
        response.getWriter().println(
                "<html><head>"
                        + "<meta charset='UTF-8'>"
                        + "<meta name='viewport' content='width=device-width, initial-scale=1.0'>"
                        + "<title>Document Verification</title>"
                        + "<link rel='stylesheet' href='"
                        + request.getContextPath()
                        + "/css/style.css'>"
                        + "</head><body>"
        );

        response.getWriter().println(
                "<div class='container'>"
                        + "<div class='header'>"
                        + "<h1>Digital Document Verification</h1>"
                        + "<p>Secure and Reliable Document Verification</p>"
                        + "</div>"
                        + "<div class='content'>"
        );

        response.getWriter().println(
                "<h2 class='section-title'>Document ID</h2>"
                        + "<div class='detail-row'>"
                        + "<span class='detail-label'>Document ID</span>"
                        + "<span class='detail-value'>"
                        + escapeHtml(docId)
                        + "</span></div>"
        );

        if (document != null) {

            response.getWriter().println(
                    "<h2 class='section-title'>Document Details</h2>"
                            + "<div class='details'>"
            );

            response.getWriter().println(
                    "<div class='detail-row'>"
                            + "<span class='detail-label'>Document Type</span>"
                            + "<span class='detail-value'>"
                            + escapeHtml(document.getDocTypeName())
                            + "</span></div>"
            );

            response.getWriter().println(
                    "<div class='detail-row'>"
                            + "<span class='detail-label'>Holder Name</span>"
                            + "<span class='detail-value'>"
                            + escapeHtml(document.getHolderName())
                            + "</span></div>"
            );

            response.getWriter().println(
                    "<div class='detail-row'>"
                            + "<span class='detail-label'>Issue Date</span>"
                            + "<span class='detail-value'>"
                            + escapeHtml(String.valueOf(document.getIssueDate()))
                            + "</span></div>"
            );

            User issuer = userDAO.getUserById(document.getIssuerId());

            response.getWriter().println(
                    "<div class='detail-row'>"
                            + "<span class='detail-label'>Issuer Name</span>"
                            + "<span class='detail-value'>"
                            + escapeHtml(
                            issuer != null ? issuer.getName() : "Unknown"
                    )
                            + "</span></div>"
            );

            response.getWriter().println(
                    "<div class='detail-row'>"
                            + "<span class='detail-label'>Document Status</span>"
                            + "<span class='detail-value'>"
                            + escapeHtml(document.getStatus())
                            + "</span></div>"
            );

            response.getWriter().println("</div>");
        }

        response.getWriter().println(
                "<div class='status-box " + statusClass + "'>"
                        + "<h2>Verification Result: "
                        + escapeHtml(result)
                        + "</h2>"
        );

        if ("AUTHENTIC".equals(result)) {
            response.getWriter().println(
                    "<p>Document has been verified successfully.</p>"
            );
        } else if ("TAMPERED".equals(result)) {
            response.getWriter().println(
                    "<p>Document integrity check failed. "
                            + "The file may have been modified.</p>"
            );
        } else if ("REVOKED".equals(result)) {
            response.getWriter().println(
                    "<p>This document has been revoked by the issuer.</p>"
            );
        } else {
            response.getWriter().println(
                    "<p>Document could not be verified. "
                            + "Please check the Document ID.</p>"
            );
        }

        response.getWriter().println(
                "</div>"
                        + "</div>"
                        + "<div class='footer'>"
                        + "Digital Document Verification System"
                        + "</div>"
                        + "</div>"
                        + "</body></html>"
        );
    }

    private String escapeHtml(String value) {
        if (value == null) {
            return "";
        }

        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
