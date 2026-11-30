
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.digitalverification.model.IdentityDocument" %>
<%@ page import="java.sql.Timestamp" %>

<%!
    private String escapeHtml(String value) {
        if (value == null) return "";

        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#x27;");
    }
%>

<%
    if (session.getAttribute("userId") == null) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }

    String userRole = (String) session.getAttribute("userRole");

    if (!"ADMIN".equals(userRole)) {
        response.sendError(HttpServletResponse.SC_FORBIDDEN);
        return;
    }

    List<IdentityDocument> pendingDocuments =
            (List<IdentityDocument>) request.getAttribute("pendingDocuments");

    String successMessage =
            (String) request.getAttribute("reviewSuccess");

    String errorMessage =
            (String) request.getAttribute("reviewError");
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Review Identity Documents | Digital Document Verification</title>

    <style>
        * {
            box-sizing: border-box;
        }

        body {
            min-height: 100vh;
            margin: 0;
            padding: 30px 18px;
            font-family: "Segoe UI", Arial, sans-serif;
            background:
                radial-gradient(ellipse at top left, #123044 0%, transparent 45%),
                #08111f;
            color: #e8eef7;
        }

        .page-container {
            width: 100%;
            max-width: 1150px;
            margin: 0 auto;
            padding: 34px;
            background: linear-gradient(145deg, #12243a, #0c1828);
            border: 1px solid #294055;
            border-radius: 20px;
            box-shadow: 0 24px 70px rgba(0, 0, 0, 0.35);
        }

        .page-header {
            padding-bottom: 24px;
            border-bottom: 1px solid #294055;
        }

        .brand-label {
            margin: 0 0 12px;
            color: #2dd4bf;
            font-size: 13px;
            font-weight: 700;
            letter-spacing: 1.5px;
            text-transform: uppercase;
        }

        h1 {
            margin: 0;
            color: #f1f7ff;
            font-size: 30px;
        }

        .description {
            margin-top: 12px;
            color: #b8c7d9;
            line-height: 1.7;
        }

        .back-link {
            display: inline-block;
            margin-top: 12px;
            color: #5eead4;
            text-decoration: none;
            font-weight: 600;
        }

        .message {
            margin-top: 22px;
            padding: 14px;
            border-radius: 8px;
            font-size: 14px;
        }

        .success {
            background: #103a39;
            border: 1px solid #27665f;
            color: #5eead4;
        }

        .error {
            background: #351b28;
            border: 1px solid #81404c;
            color: #fda4af;
        }

        .review-section {
            margin-top: 30px;
        }

        .section-heading {
            color: #f1f7ff;
            font-size: 23px;
            margin-bottom: 8px;
        }

        .section-description {
            color: #aebfd2;
            font-size: 14px;
            line-height: 1.6;
        }

        .table-wrapper {
            width: 100%;
            overflow-x: auto;
            margin-top: 20px;
            border: 1px solid #294055;
            border-radius: 10px;
        }

        table {
            width: 100%;
            min-width: 1000px;
            border-collapse: collapse;
            font-size: 13px;
        }

        th, td {
            padding: 14px 12px;
            text-align: left;
            border-bottom: 1px solid #26394e;
            overflow-wrap: anywhere;
        }

        th {
            background: #19334a;
            color: #5eead4;
            white-space: nowrap;
        }

        td {
            background: #0d1b2b;
            color: #d6e1ee;
        }

        tbody tr:hover td {
            background: #14283b;
        }

        .status {
            display: inline-block;
            padding: 6px 10px;
            border-radius: 20px;
            background: #493b1d;
            color: #facc15;
            font-size: 12px;
            font-weight: 700;
        }

        .preview-link {
            color: #5eead4;
            font-weight: 600;
            text-decoration: none;
        }

        .preview-link:hover {
            text-decoration: underline;
        }

        .action-form {
            display: inline-block;
            margin: 3px;
        }

        .action-button {
            padding: 9px 12px;
            border: none;
            border-radius: 7px;
            font-size: 12px;
            font-weight: 700;
            cursor: pointer;
        }

        .approve-button {
            background: #2dd4bf;
            color: #06211f;
        }

        .reject-button {
            background: #512432;
            color: #fda4af;
        }

        .empty-message {
            margin-top: 20px;
            padding: 18px;
            background: #10283a;
            border: 1px solid #294055;
            border-radius: 8px;
            color: #b8c7d9;
        }

        .footer {
            margin-top: 30px;
            padding-top: 22px;
            border-top: 1px solid #294055;
            color: #8295aa;
            font-size: 13px;
        }

        @media (max-width: 600px) {
            body {
                padding: 14px;
            }

            .page-container {
                padding: 22px 16px;
            }

            h1 {
                font-size: 25px;
            }
        }
    </style>
</head>

<body>

<div class="page-container">

    <header class="page-header">

        <p class="brand-label">Digital Document Verification</p>

        <h1>Identity Document Review</h1>

        <p class="description">
            Review pending identity documents submitted by users.
            Preview each document before approving or rejecting it.
        </p>

        <a class="back-link"
           href="${pageContext.request.contextPath}/dashboard">
            &larr; Back to Dashboard
        </a>

    </header>

    <% if (successMessage != null) { %>
        <div class="message success">
            <%= escapeHtml(successMessage) %>
        </div>
    <% } %>

    <% if (errorMessage != null) { %>
        <div class="message error">
            <%= escapeHtml(errorMessage) %>
        </div>
    <% } %>

    <section class="review-section">

        <h2 class="section-heading">Pending Documents</h2>

        <p class="section-description">
            Documents waiting for administrator verification.
        </p>

        <% if (pendingDocuments == null || pendingDocuments.isEmpty()) { %>

            <div class="empty-message">
                No pending identity documents found.
            </div>

        <% } else { %>

            <div class="table-wrapper">

                <table>

                    <thead>
                    <tr>
                        <th>Document ID</th>
                        <th>User ID</th>
                        <th>Identity Type</th>
                        <th>Masked Number</th>
                        <th>Uploaded At</th>
                        <th>Status</th>
                        <th>Preview</th>
                        <th>Actions</th>
                    </tr>
                    </thead>

                    <tbody>

                    <% for (IdentityDocument document : pendingDocuments) {

                        Timestamp uploadedAt = document.getUploadedAt();

                    %>

                        <tr>

                            <td>
                                <%= document.getIdentityDocumentId() %>
                            </td>

                            <td>
                                <%= document.getUserId() %>
                            </td>

                            <td>
                                <%= escapeHtml(document.getIdentityType()) %>
                            </td>

                            <td>
                                <%= escapeHtml(
                                        document.getMaskedDocumentNumber() == null
                                                ? "Not provided"
                                                : document.getMaskedDocumentNumber()
                                ) %>
                            </td>

                            <td>
                                <%= uploadedAt == null
                                        ? ""
                                        : escapeHtml(uploadedAt.toString()) %>
                            </td>

                            <td>
                                <span class="status">
                                    <%= escapeHtml(document.getStatus()) %>
                                </span>
                            </td>

                            <td>
                                <a class="preview-link"
                                   href="${pageContext.request.contextPath}/admin/identity-document-preview?identityDocumentId=<%= document.getIdentityDocumentId() %>"
                                   target="_blank"
                                   rel="noopener noreferrer">
                                    View Document
                                </a>
                            </td>

                            <td>

                                <form class="action-form"
                                      action="${pageContext.request.contextPath}/admin/identity-documents"
                                      method="post"
                                      onsubmit="return confirm('Are you sure you want to approve this document?');">

                                    <input type="hidden"
                                           name="identityDocumentId"
                                           value="<%= document.getIdentityDocumentId() %>">

                                    <input type="hidden"
                                           name="decision"
                                           value="VERIFIED">

                                    <button type="submit"
                                            class="action-button approve-button">
                                        Approve
                                    </button>

                                </form>

                                <form class="action-form"
                                      action="${pageContext.request.contextPath}/admin/identity-documents"
                                      method="post"
                                      onsubmit="return confirm('Are you sure you want to reject this document?');">

                                    <input type="hidden"
                                           name="identityDocumentId"
                                           value="<%= document.getIdentityDocumentId() %>">

                                    <input type="hidden"
                                           name="decision"
                                           value="REJECTED">

                                    <button type="submit"
                                            class="action-button reject-button">
                                        Reject
                                    </button>

                                </form>

                            </td>

                        </tr>

                    <% } %>

                    </tbody>

                </table>

            </div>

        <% } %>

    </section>

    <footer class="footer">
        Digital Document Verification System | Administrator Panel
    </footer>

</div>

</body>
</html>
