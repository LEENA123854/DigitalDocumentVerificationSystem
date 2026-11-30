
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%@ page import="com.digitalverification.model.IdentityDocument" %>

<%
    if (session.getAttribute("userId") == null) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }

    List<IdentityDocument> documents =
            (List<IdentityDocument>) request.getAttribute("identityDocuments");

    SimpleDateFormat dateFormat =
            new SimpleDateFormat("dd MMM yyyy, hh:mm a");
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Identity Documents</title>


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

    .container {
        width: 100%;
        max-width: 1150px;
        margin: 0 auto;
        padding: 34px;
        background: linear-gradient(145deg, #12243a, #0c1828);
        border: 1px solid #294055;
        border-radius: 20px;
        box-shadow: 0 24px 70px rgba(0, 0, 0, 0.35);
    }

    .header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        gap: 20px;
        flex-wrap: wrap;
        padding-bottom: 24px;
        border-bottom: 1px solid #294055;
        margin-bottom: 28px;
    }

    h1 {
        margin: 0;
        color: #f1f7ff;
        font-size: 30px;
    }

    .subtitle {
        margin: 12px 0 0;
        color: #b8c7d9;
        line-height: 1.7;
    }

    .back-link {
        display: inline-block;
        padding: 11px 15px;
        border-radius: 8px;
        background: #2dd4bf;
        color: #06211f;
        font-size: 14px;
        font-weight: 700;
        text-decoration: none;
        transition: background 0.2s ease;
    }

    .back-link:hover {
        background: #5eead4;
    }

    .table-container {
        width: 100%;
        overflow-x: auto;
        border: 1px solid #294055;
        border-radius: 10px;
        background: #0d1b2b;
    }

    table {
        width: 100%;
        min-width: 750px;
        border-collapse: collapse;
        font-size: 14px;
    }

    th, td {
        padding: 15px 13px;
        text-align: left;
        border-bottom: 1px solid #26394e;
    }

    th {
        background: #19334a;
        color: #5eead4;
        font-weight: 600;
        white-space: nowrap;
    }

    td {
        background: #0d1b2b;
        color: #d6e1ee;
    }

    tbody tr:hover td {
        background: #14283b;
    }

    tbody tr:last-child td {
        border-bottom: none;
    }

    .status {
        display: inline-block;
        padding: 6px 11px;
        border-radius: 20px;
        font-size: 12px;
        font-weight: 700;
    }

    .pending {
        background: #493b1b;
        color: #facc15;
    }

    .verified {
        background: #103a39;
        color: #5eead4;
    }

    .rejected {
        background: #48252e;
        color: #fda4af;
    }

    .replaced {
        background: #26345a;
        color: #a5b4fc;
    }

    .empty {
        padding: 35px;
        text-align: center;
        color: #b8c7d9;
    }

    .empty h3 {
        color: #f1f7ff;
    }

    @media (max-width: 600px) {
        body {
            padding: 15px;
        }

        .container {
            padding: 20px 15px;
        }

        h1 {
            font-size: 24px;
        }
    }
</style>
</head>
<body>

<div class="container">

    <div class="header">
        <div>
            <h1>My Identity Documents</h1>
            <p class="subtitle">
                View your uploaded identity documents and verification status.
            </p>
        </div>

        <a class="back-link"
           href="<%= request.getContextPath() %>/dashboard">
            Back to Dashboard
        </a>
    </div>

    <div class="table-container">

        <% if (documents == null || documents.isEmpty()) { %>

            <div class="empty">
                <h3>No Identity Documents Found</h3>
                <p>You have not uploaded any identity documents yet.</p>
            </div>

        <% } else { %>

            <table>
                <thead>
                <tr>
                    <th>Document ID</th>
                    <th>Identity Type</th>
                    <th>Document Number</th>
                    <th>Upload Date</th>
                    <th>Review Date</th>
                    <th>Status</th>
                </tr>
                </thead>

                <tbody>

                <% for (IdentityDocument document : documents) {
                    String status = document.getStatus() == null
                            ? "" : document.getStatus().toUpperCase();

                    String statusClass = "pending";

                    if ("VERIFIED".equals(status)) {
                        statusClass = "verified";
                    } else if ("REJECTED".equals(status)) {
                        statusClass = "rejected";
                    } else if ("REPLACED".equals(status)) {
                        statusClass = "replaced";
                    }
                %>

                    <tr>
                        <td><%= document.getIdentityDocumentId() %></td>

                        <td><%= document.getIdentityType() %></td>

                        <td>
                            <%= document.getMaskedDocumentNumber() == null
                                    ? "Not provided"
                                    : document.getMaskedDocumentNumber() %>
                        </td>

                        <td>
                            <%= document.getUploadedAt() == null
                                    ? "—"
                                    : dateFormat.format(document.getUploadedAt()) %>
                        </td>

                        <td>
                            <%= document.getReviewedAt() == null
                                    ? "Not reviewed"
                                    : dateFormat.format(document.getReviewedAt()) %>
                        </td>

                        <td>
                            <span class="status <%= statusClass %>">
                                <%= status %>
                            </span>
                        </td>
                    </tr>

                <% } %>

                </tbody>
            </table>

        <% } %>

    </div>

</div>

</body>
</html>
