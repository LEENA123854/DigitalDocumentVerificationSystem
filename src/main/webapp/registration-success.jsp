
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<%
    if (session.getAttribute("userId") == null) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }

    String successMessage = (String) request.getAttribute("successMessage");
    String documentId = (String) request.getAttribute("documentId");
    String qrCodePath = (String) request.getAttribute("qrCodePath");
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Registration Successful | Digital Document Verification</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">

    <style>
        body:has(.success-container) {
            min-height: 100vh;
            margin: 0;
            padding: 24px 16px;
            box-sizing: border-box;
            display: flex;
            justify-content: center;
            align-items: center;
            font-family: "Segoe UI", Arial, sans-serif;
            background:
                radial-gradient(ellipse at top left, #123044 0%, transparent 45%),
                #08111f;
            color: #e8eef7;
        }

        .success-container {
            width: 100%;
            max-width: 620px;
            box-sizing: border-box;
            padding: 38px;
            text-align: center;
            background: linear-gradient(145deg, #12243a, #0c1828);
            border: 1px solid #294055;
            border-radius: 20px;
            box-shadow: 0 24px 70px rgba(0, 0, 0, 0.35);
        }

        .success-icon {
            width: 68px;
            height: 68px;
            margin: 0 auto 22px;
            display: flex;
            align-items: center;
            justify-content: center;
            border: 1px solid #27665f;
            border-radius: 50%;
            background: #103a39;
            color: #5eead4;
            font-size: 34px;
            font-weight: 700;
        }

        .brand-label {
            margin: 0 0 12px;
            color: #2dd4bf;
            font-size: 12px;
            font-weight: 700;
            letter-spacing: 1.5px;
            text-transform: uppercase;
        }

        .success-container h1 {
            margin: 0 0 14px;
            color: #f1f7ff;
            font-size: 28px;
            line-height: 1.4;
        }

        .success-message {
            margin: 0 0 24px;
            color: #a7f3d0;
            font-size: 15px;
            line-height: 1.7;
            overflow-wrap: anywhere;
        }

        .document-id-card {
            margin: 24px 0;
            padding: 22px 16px;
            background: #091525;
            border: 1px solid #27665f;
            border-radius: 12px;
        }

        .document-id-label {
            margin: 0 0 10px;
            color: #aebfd2;
            font-size: 13px;
        }

        .document-id-value {
            margin: 0;
            color: #5eead4;
            font-size: 27px;
            font-weight: 700;
            letter-spacing: 1px;
            overflow-wrap: anywhere;
            word-break: break-word;
        }

        .info-text {
            margin: 20px 0;
            color: #aebfd2;
            font-size: 14px;
            line-height: 1.7;
        }

        .qr-card {
            margin: 24px 0;
            padding: 22px 16px;
            background: #091525;
            border: 1px solid #27665f;
            border-radius: 12px;
        }

        .qr-card h2 {
            margin: 0 0 8px;
            color: #f1f7ff;
            font-size: 19px;
        }

        .qr-image {
            display: block;
            width: 220px;
            height: 220px;
            max-width: 100%;
            box-sizing: border-box;
            margin: 18px auto;
            padding: 10px;
            background: #ffffff;
            border-radius: 10px;
            object-fit: contain;
        }

        .qr-description {
            margin: 0;
            color: #aebfd2;
            font-size: 13px;
            line-height: 1.7;
        }

        .qr-info {
            margin: 18px 0;
            padding: 14px;
            background: #10283a;
            border: 1px solid #294055;
            border-radius: 8px;
            color: #c5d3e2;
            font-size: 13px;
            line-height: 1.6;
            overflow-wrap: anywhere;
        }

        .success-actions {
            display: flex;
            flex-direction: column;
            gap: 12px;
            margin-top: 26px;
        }

        .success-button {
            display: block;
            box-sizing: border-box;
            width: 100%;
            padding: 13px 18px;
            border: 1px solid transparent;
            border-radius: 8px;
            background: #2dd4bf;
            color: #06211f;
            font-size: 14px;
            font-weight: 700;
            text-decoration: none;
            transition: background 0.2s ease;
        }

        .success-button:hover {
            background: #5eead4;
        }

        .success-button.secondary {
            background: transparent;
            border-color: #35485e;
            color: #5eead4;
        }

        .success-button.secondary:hover {
            background: #14283b;
        }

        .footer-note {
            margin: 26px 0 0;
            padding-top: 20px;
            border-top: 1px solid #294055;
            color: #8295aa;
            font-size: 12px;
        }

        @media (max-width: 520px) {
            body:has(.success-container) {
                padding: 14px;
            }

            .success-container {
                padding: 28px 18px;
                border-radius: 14px;
            }

            .success-container h1 {
                font-size: 24px;
            }

            .document-id-value {
                font-size: 22px;
            }
        }
    </style>
</head>

<body>
<div class="success-container">

    <div class="success-icon" aria-hidden="true">&#10003;</div>

    <p class="brand-label">Digital Document Verification</p>

    <h1>Registration Successful!</h1>

    <% if (successMessage != null) { %>
        <p class="success-message"><%= successMessage %></p>
    <% } %>

    <% if (documentId != null) { %>
        <section class="document-id-card">
            <p class="document-id-label">Your Unique Document ID</p>
            <p class="document-id-value"><%= documentId %></p>
        </section>
    <% } %>

    <p class="info-text">
        Your document registration has been completed.
        Keep your Document ID safe for future verification.
    </p>

    <% if (documentId != null && qrCodePath != null
            && !qrCodePath.isBlank()) { %>

        <section class="qr-card">
            <h2>Your Document QR Code</h2>

            <img
                class="qr-image"
                src="${pageContext.request.contextPath}/qr-image?docId=<%= java.net.URLEncoder.encode(documentId, "UTF-8") %>"
                alt="QR code for document <%= documentId %>"
                width="220"
                height="220">

            <p class="qr-description">
                Scan this QR code to open the document verification page.
                Keep it available for future verification.
            </p>
        </section>

    <% } else { %>

        <p class="qr-info">
            Your document has been registered. The QR code is not available
            on this page for this request.
        </p>

    <% } %>

    <div class="success-actions">
        <a class="success-button"
           href="${pageContext.request.contextPath}/register-document">
            Register Another Document
        </a>

        <a class="success-button secondary"
           href="${pageContext.request.contextPath}/dashboard">
            Back to Dashboard
        </a>
    </div>

    <p class="footer-note">
        Digital Document Verification System
    </p>

</div>
</body>
</html>
