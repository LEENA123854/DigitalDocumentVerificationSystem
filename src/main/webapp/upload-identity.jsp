
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<%!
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
%>

<%
    if (session.getAttribute("userId") == null) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }

    String errorMessage =
            (String) request.getAttribute("errorMessage");

    String successMessage =
            (String) request.getAttribute("successMessage");
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Upload Identity Document | Digital Document Verification</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">

    <style>
        body:has(.identity-container) {
            min-height: 100vh;
            margin: 0;
            padding: 30px 16px;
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

        .identity-container {
            width: 100%;
            max-width: 700px;
            box-sizing: border-box;
            padding: 36px;
            background: linear-gradient(145deg, #12243a, #0c1828);
            border: 1px solid #294055;
            border-radius: 20px;
            box-shadow: 0 24px 70px rgba(0, 0, 0, 0.35);
        }

        .brand-label {
            margin: 0 0 10px;
            color: #2dd4bf;
            font-size: 12px;
            font-weight: 700;
            letter-spacing: 1.5px;
            text-transform: uppercase;
        }

        .identity-container h1 {
            margin: 0 0 10px;
            color: #f1f7ff;
            font-size: 29px;
            line-height: 1.35;
        }

        .intro-text {
            margin: 0 0 25px;
            color: #aebfd2;
            font-size: 14px;
            line-height: 1.7;
        }

        .identity-form {
            display: flex;
            flex-direction: column;
            gap: 9px;
        }

        .identity-form label {
            margin-top: 12px;
            color: #c5d3e2;
            font-size: 14px;
            font-weight: 600;
        }

        .identity-form input,
        .identity-form select {
            width: 100%;
            box-sizing: border-box;
            padding: 13px 14px;
            border: 1px solid #38516a;
            border-radius: 9px;
            outline: none;
            background: #0a1727;
            color: #e8eef7;
            font-family: inherit;
            font-size: 14px;
        }

        .identity-form input:focus,
        .identity-form select:focus {
            border-color: #2dd4bf;
            box-shadow: 0 0 0 3px rgba(45, 212, 191, 0.12);
        }

        .identity-form input[type="file"] {
            padding: 11px;
        }

        .help-text {
            margin: 2px 0 5px;
            color: #91a7bd;
            font-size: 12px;
            line-height: 1.6;
        }

        .privacy-notice {
            margin-top: 20px;
            padding: 14px 16px;
            border: 1px solid #285b59;
            border-radius: 10px;
            background: rgba(20, 92, 83, 0.14);
            color: #b8e8df;
            font-size: 13px;
            line-height: 1.7;
        }

        .message {
            margin: 0 0 18px;
            padding: 13px 15px;
            border-radius: 9px;
            font-size: 13px;
            line-height: 1.6;
        }

        .success-message {
            border: 1px solid #237b60;
            background: rgba(22, 163, 74, 0.13);
            color: #86efac;
        }

        .error-message {
            border: 1px solid #9b4141;
            background: rgba(220, 38, 38, 0.12);
            color: #fca5a5;
        }

        .submit-button {
            margin-top: 22px;
            padding: 14px 18px;
            border: none;
            border-radius: 9px;
            background: linear-gradient(90deg, #0d9488, #14b8a6);
            color: #ffffff;
            font-size: 15px;
            font-weight: 700;
            cursor: pointer;
            transition: 0.2s ease;
        }

        .submit-button:hover {
            transform: translateY(-1px);
            box-shadow: 0 8px 22px rgba(20, 184, 166, 0.2);
        }

        .back-link {
            display: inline-block;
            margin-top: 22px;
            color: #5eead4;
            font-size: 14px;
            text-decoration: none;
        }

        .back-link:hover {
            text-decoration: underline;
        }

        @media (max-width: 600px) {
            .identity-container {
                padding: 25px 20px;
            }

            .identity-container h1 {
                font-size: 24px;
            }
        }
    </style>
</head>

<body>

<div class="identity-container">

    <p class="brand-label">Digital Document Verification System</p>

    <h1>Upload Identity Document</h1>

    <p class="intro-text">
        Submit your identity document for secure storage and verification.
        Your uploaded document will remain pending until it is reviewed.
    </p>

    <% if (successMessage != null) { %>
        <div class="message success-message" role="status">
            <%= escapeHtml(successMessage) %>
        </div>
    <% } %>

    <% if (errorMessage != null) { %>
        <div class="message error-message" role="alert">
            <%= escapeHtml(errorMessage) %>
        </div>
    <% } %>

    <form class="identity-form"
          action="${pageContext.request.contextPath}/upload-identity"
          method="post"
          enctype="multipart/form-data">

        <label for="identityType">Identity Document Type</label>

        <select id="identityType" name="identityType" required>
            <option value="">-- Select Identity Type --</option>
            <option value="PASSPORT">Passport</option>
            <option value="DRIVING_LICENSE">Driving Licence</option>
            <option value="VOTER_ID">Voter ID</option>
            <option value="PAN">PAN Card</option>
            <option value="AADHAAR">Aadhaar Card</option>
        </select>

        <label for="identityFile">Select Identity Document</label>

        <input type="file"
               id="identityFile"
               name="identityFile"
               accept=".pdf,.png,.jpg,.jpeg"
               required>

        <p class="help-text">
            Supported formats: PDF, PNG, JPG and JPEG.
            Maximum file size: 10 MB.
        </p>

        <label for="maskedDocumentNumber">
            Masked Document Number (Optional)
        </label>

        <input type="text"
               id="maskedDocumentNumber"
               name="maskedDocumentNumber"
               maxlength="50"
               autocomplete="off"
               placeholder="Enter masked number only">

        <p class="help-text">
            Enter only an already-masked number if required.
            Never enter your complete Aadhaar, PAN, passport or licence number.
        </p>

        <div class="privacy-notice">
            <strong>Privacy and Security:</strong>
            Your uploaded identity file is encrypted before storage.
            Please upload only your own document and do not share
            unmasked identity numbers in the optional field.
        </div>

        <button type="submit" class="submit-button">
            Upload Identity Document
        </button>

    </form>

    <a class="back-link"
       href="${pageContext.request.contextPath}/dashboard">
        &larr; Back to Dashboard
    </a>

</div>

</body>
</html>
