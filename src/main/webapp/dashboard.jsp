
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.digitalverification.model.AuditLog" %>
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

    String userName = (String) session.getAttribute("userName");
    String userRole = (String) session.getAttribute("userRole");

    List<AuditLog> auditLogs = null;

    if ("ADMIN".equals(userRole)) {
        auditLogs = (List<AuditLog>) request.getAttribute("auditLogs");
    }
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Dashboard | Digital Document Verification</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">

    <style>
        body:has(.dashboard-container) {
            min-height: 100vh;
            margin: 0;
            padding: 30px 18px;
            box-sizing: border-box;
            font-family: "Segoe UI", Arial, sans-serif;
            background:
                radial-gradient(ellipse at top left, #123044 0%, transparent 45%),
                #08111f;
            color: #e8eef7;
        }

        .dashboard-container {
            width: 100%;
            max-width: 1150px;
            margin: 0 auto;
            padding: 34px;
            box-sizing: border-box;
            background: linear-gradient(145deg, #12243a, #0c1828);
            border: 1px solid #294055;
            border-radius: 20px;
            box-shadow: 0 24px 70px rgba(0, 0, 0, 0.35);
        }

        .dashboard-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            gap: 20px;
            flex-wrap: wrap;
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

        .dashboard-header h1 {
            margin: 0;
            color: #f1f7ff;
            font-size: 30px;
        }

        .welcome-text {
            margin: 12px 0 0;
            color: #b8c7d9;
            line-height: 1.7;
        }

        .role-badge {
            display: inline-block;
            margin-top: 12px;
            padding: 7px 12px;
            border: 1px solid #27665f;
            border-radius: 20px;
            background: #103a39;
            color: #5eead4;
            font-size: 12px;
            font-weight: 700;
            letter-spacing: 0.6px;
        }

        /* Dashboard cards grid */

        .dashboard-content {
            display: grid;
            grid-template-columns: repeat(4, minmax(0, 1fr));
            align-items: stretch;
            gap: 20px;
            margin-top: 28px;
        }

        /* Uniform card layout */

        .feature-card {
            display: flex;
            flex-direction: column;
            align-items: stretch;
            min-width: 0;
            min-height: 300px;
            padding: 24px;
            box-sizing: border-box;
            background: #0d1b2b;
            border: 1px solid #294055;
            border-radius: 14px;
            transition: transform 0.2s ease, border-color 0.2s ease;
        }

        .feature-card:hover {
            transform: translateY(-3px);
            border-color: #2dd4bf;
        }

        .feature-icon {
            display: inline-flex;
            width: 44px;
            height: 44px;
            flex-shrink: 0;
            align-items: center;
            justify-content: center;
            border-radius: 12px;
            background: #123a40;
            color: #5eead4;
            font-size: 22px;
        }

        .feature-card h2 {
            margin: 18px 0 10px;
            color: #f1f7ff;
            font-size: 20px;
            line-height: 1.5;
            min-height: 30px;
        }

        .feature-card p {
            flex-grow: 1;
            margin: 0 0 22px;
            color: #aebfd2;
            font-size: 14px;
            line-height: 1.7;
        }

        /* Equal width and aligned buttons */

        .action-link {
            display: flex;
            width: 100%;
            min-height: 48px;
            margin-top: auto;
            padding: 11px 15px;
            box-sizing: border-box;
            align-items: center;
            justify-content: center;
            text-align: center;
            border-radius: 8px;
            background: #2dd4bf;
            color: #06211f !important;
            font-size: 14px;
            font-weight: 700;
            line-height: 1.5;
            text-decoration: none;
            transition: background 0.2s ease;
        }

        .action-link:hover {
            background: #5eead4;
            text-decoration: none !important;
        }

        /* Audit logs */

        .audit-section {
            margin-top: 34px;
            padding-top: 26px;
            border-top: 1px solid #294055;
        }

        .audit-heading {
            margin: 0 0 8px;
            color: #f1f7ff;
            font-size: 23px;
        }

        .audit-description {
            margin: 0 0 18px;
            color: #aebfd2;
            font-size: 14px;
            line-height: 1.6;
        }

        .audit-table-wrapper {
            width: 100%;
            overflow-x: auto;
            border: 1px solid #294055;
            border-radius: 10px;
        }

        .audit-table {
            width: 100%;
            min-width: 850px;
            border-collapse: collapse;
            font-size: 13px;
        }

        .audit-table th,
        .audit-table td {
            padding: 13px 12px;
            text-align: left;
            border-bottom: 1px solid #26394e;
            overflow-wrap: anywhere;
        }

        .audit-table th {
            background: #19334a;
            color: #5eead4;
            font-weight: 600;
            white-space: nowrap;
        }

        .audit-table td {
            background: #0d1b2b;
            color: #d6e1ee;
        }

        .audit-table tbody tr:hover td {
            background: #14283b;
        }

        .audit-table tbody tr:last-child td {
            border-bottom: none;
        }

        .audit-empty {
            padding: 14px;
            background: #10283a;
            border: 1px solid #294055;
            border-radius: 8px;
            color: #b8c7d9;
        }

        /* Dashboard footer */

        .dashboard-footer {
            display: flex;
            justify-content: space-between;
            align-items: center;
            gap: 16px;
            flex-wrap: wrap;
            margin-top: 30px;
            padding-top: 22px;
            border-top: 1px solid #294055;
        }

        .footer-note {
            margin: 0;
            color: #8295aa;
            font-size: 13px;
        }

        .logout-form {
            margin: 0;
        }

        .logout-button {
            padding: 11px 20px;
            border: 1px solid #81404c;
            border-radius: 8px;
            background: #351b28;
            color: #fda4af;
            font-size: 14px;
            font-weight: 700;
            cursor: pointer;
            transition: background 0.2s ease;
        }

        .logout-button:hover {
            background: #512432;
        }

        /* Tablet layout */

        @media (max-width: 1050px) {
            .dashboard-content {
                grid-template-columns: repeat(2, minmax(0, 1fr));
            }
        }

        /* Mobile layout */

        @media (max-width: 600px) {
            body:has(.dashboard-container) {
                padding: 14px;
            }

            .dashboard-container {
                padding: 22px 16px;
                border-radius: 14px;
            }

            .dashboard-header h1 {
                font-size: 25px;
            }

            .dashboard-content {
                grid-template-columns: 1fr;
                gap: 16px;
            }

            .feature-card {
                min-height: 270px;
                padding: 20px;
            }

            .dashboard-footer {
                align-items: flex-start;
            }
        }
    </style>
</head>

<body>

<div class="dashboard-container">

    <header class="dashboard-header">
        <div>
            <p class="brand-label">Digital Document Verification</p>
            <h1>Dashboard</h1>

            <p class="welcome-text">
                Welcome, <strong><%= escapeHtml(userName) %></strong>!
                Manage and verify documents securely.
            </p>

            <span class="role-badge">
                <%= escapeHtml(userRole) %> ACCOUNT
            </span>
        </div>
    </header>

    <main class="dashboard-content">

        <% if ("ISSUER".equals(userRole) || "ADMIN".equals(userRole)) { %>

            <section class="feature-card">
                <span class="feature-icon" aria-hidden="true">&#128196;</span>
                <h2>Document Management</h2>
                <p>
                    Register approved documents and maintain their
                    verification records securely.
                </p>
                <a class="action-link"
                   href="${pageContext.request.contextPath}/register-document">
                    Register a Document &rarr;
                </a>
            </section>

        <% } else { %>

            <section class="feature-card">
                <span class="feature-icon" aria-hidden="true">&#128269;</span>
                <h2>Verify Documents</h2>
                <p>
                    Check document authenticity using a document ID
                    or QR code.
                </p>
                <a class="action-link"
                   href="${pageContext.request.contextPath}/verify.jsp">
                    Verify a Document &rarr;
                </a>
            </section>

        <% } %>

        <!-- Identity Verification Card -->

        <section class="feature-card">
            <span class="feature-icon" aria-hidden="true">&#128100;</span>
            <h2>Identity Verification</h2>
            <p>
                Upload your identity document securely for
                encrypted storage and identity verification.
            </p>
            <a class="action-link"
               href="${pageContext.request.contextPath}/upload-identity">
                Upload Identity Document &rarr;
            </a>
        </section>

        <!-- Holder-only Identity Document History Card -->

        <% if ("HOLDER".equals(userRole)) { %>

            <section class="feature-card">
                <span class="feature-icon" aria-hidden="true">&#128203;</span>
                <h2>My Identity Documents</h2>
                <p>
                    View your uploaded identity documents,
                    verification status and review dates.
                </p>
                <a class="action-link"
                   href="${pageContext.request.contextPath}/my-identity-documents">
                    View My Documents &rarr;
                </a>
            </section>

        <% } %>

        <!-- QR Scanner Card -->

        <section class="feature-card">
            <span class="feature-icon" aria-hidden="true">&#128247;</span>
            <h2>Scan Existing QR</h2>
            <p>
                Scan QR codes from identity documents and
                read the available QR information.
            </p>
            <a class="action-link"
               href="${pageContext.request.contextPath}/scan-qr.jsp">
                Scan QR Code &rarr;
            </a>
        </section>

        <!-- Admin-only Identity Document Review Card -->

        <% if ("ADMIN".equals(userRole)) { %>

            <section class="feature-card">
                <span class="feature-icon" aria-hidden="true">&#128221;</span>
                <h2>Identity Document Review</h2>
                <p>
                    Review uploaded identity documents, preview files,
                    and approve or reject pending submissions.
                </p>
                <a class="action-link"
                   href="${pageContext.request.contextPath}/admin/identity-documents">
                    Review Identity Documents &rarr;
                </a>
            </section>

        <% } %>

    </main>

    <% if ("ADMIN".equals(userRole)) { %>

        <section class="audit-section">
            <h2 class="audit-heading">Audit Logs</h2>
            <p class="audit-description">
                Recent activities recorded by the system.
            </p>

            <% if (auditLogs == null || auditLogs.isEmpty()) { %>

                <p class="audit-empty">No audit logs found.</p>

            <% } else { %>

                <div class="audit-table-wrapper">
                    <table class="audit-table">
                        <thead>
                        <tr>
                            <th>Log ID</th>
                            <th>User ID</th>
                            <th>User Name</th>
                            <th>User Email</th>
                            <th>Action</th>
                            <th>Document ID</th>
                            <th>Date &amp; Time</th>
                        </tr>
                        </thead>

                        <tbody>
                        <% for (AuditLog log : auditLogs) {
                               Timestamp logDate = log.getLogDate();
                        %>
                            <tr>
                                <td><%= log.getLogId() %></td>
                                <td><%= log.getUserId() %></td>
                                <td><%= escapeHtml(log.getUserName()) %></td>
                                <td><%= escapeHtml(log.getUserEmail()) %></td>
                                <td><%= escapeHtml(log.getAction()) %></td>
                                <td><%= escapeHtml(log.getDocId()) %></td>
                                <td><%= logDate == null ? "" : logDate.toString() %></td>
                            </tr>
                        <% } %>
                        </tbody>
                    </table>
                </div>

            <% } %>
        </section>

    <% } %>

    <footer class="dashboard-footer">
        <p class="footer-note">
            Digital Document Verification System
        </p>

        <form class="logout-form"
              action="${pageContext.request.contextPath}/logout"
              method="post">
            <button class="logout-button" type="submit">Logout</button>
        </form>
    </footer>

</div>

</body>
</html>
