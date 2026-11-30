
<%@ page import="java.util.List" %>
<%@ page import="com.digitalverification.model.DocumentType" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<%
    if (session.getAttribute("userId") == null) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }

    String role = (String) session.getAttribute("userRole");
    if (!"ISSUER".equals(role) && !"ADMIN".equals(role)) {
        response.sendError(403, "You are not authorized to access this page.");
        return;
    }

    List<DocumentType> documentTypes =
            (List<DocumentType>) request.getAttribute("documentTypes");

    String errorMessage = (String) request.getAttribute("errorMessage");
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Register Document | Digital Document Verification</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">

    <style>
        body:has(.register-container) {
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

        .register-container {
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

        .register-container h1 {
            margin: 0 0 10px;
            color: #f1f7ff;
            font-size: 29px;
            line-height: 1.35;
        }

        .intro-text {
            margin: 0 0 28px;
            color: #aebfd2;
            font-size: 14px;
            line-height: 1.7;
        }

        .register-form {
            display: flex;
            flex-direction: column;
            gap: 9px;
        }

        .register-form label {
            margin-top: 9px;
            color: #c5d3e2;
            font-size: 14px;
            font-weight: 600;
        }

        .register-form input,
        .register-form select {
            width: 100%;
            min-height: 46px;
            box-sizing: border-box;
            padding: 12px 14px;
            background: #091525;
            border: 1px solid #35485e;
            border-radius: 8px;
            color: #f1f7ff;
            font-family: inherit;
            font-size: 14px;
            outline: none;
            color-scheme: dark;
        }

        .register-form select {
            cursor: pointer;
        }

        .register-form input:focus,
        .register-form select:focus {
            border-color: #2dd4bf;
            box-shadow: 0 0 0 3px rgba(45, 212, 191, 0.12);
        }

        .register-form input::file-selector-button {
            margin-right: 12px;
            padding: 7px 10px;
            border: none;
            border-radius: 5px;
            background: #193b4c;
            color: #5eead4;
            cursor: pointer;
        }

        .optional-note {
            margin: -3px 0 0;
            color: #8295aa;
            font-size: 12px;
        }

        .error-message {
            margin: 0 0 20px;
            padding: 13px 15px;
            background: #351b28;
            border: 1px solid #7f3549;
            border-radius: 8px;
            color: #fda4af;
            font-size: 14px;
            line-height: 1.6;
            overflow-wrap: anywhere;
        }

        .submit-button {
            width: 100%;
            min-height: 48px;
            margin-top: 20px;
            padding: 13px 18px;
            border: none;
            border-radius: 8px;
            background: #2dd4bf;
            color: #06211f;
            font-family: inherit;
            font-size: 15px;
            font-weight: 700;
            cursor: pointer;
            transition: background 0.2s ease;
        }

        .submit-button:hover {
            background: #5eead4;
        }

        .back-link-wrapper {
            margin-top: 24px;
            padding-top: 20px;
            border-top: 1px solid #294055;
            text-align: center;
        }

        .back-link {
            color: #5eead4;
            font-size: 14px;
            font-weight: 600;
            text-decoration: none;
        }

        .back-link:hover {
            text-decoration: underline;
        }

        @media (max-width: 520px) {
            body:has(.register-container) {
                padding: 14px;
                align-items: flex-start;
            }

            .register-container {
                padding: 25px 18px;
                border-radius: 14px;
            }

            .register-container h1 {
                font-size: 25px;
            }
        }
    </style>
</head>

<body>

<div class="register-container">

    <p class="brand-label">Digital Document Verification</p>

    <h1>Register a Document</h1>

    <p class="intro-text">
        Enter the document details and upload the file to create
        its verification record.
    </p>

    <% if (errorMessage != null && !errorMessage.isBlank()) { %>
        <p class="error-message" role="alert">
            <%= errorMessage %>
        </p>
    <% } %>

    <form class="register-form"
          action="${pageContext.request.contextPath}/register-document"
          method="post"
          enctype="multipart/form-data">

        <label for="docTypeId">Document Type</label>

        <select id="docTypeId" name="docTypeId" required>
            <option value="">Select document type</option>

            <% if (documentTypes != null) {
                   for (DocumentType type : documentTypes) { %>

                <option value="<%= type.getTypeId() %>">
                    <%= type.getTypeName() %>
                </option>

            <%     }
               } %>
        </select>

        <label for="holderName">Holder Name</label>

        <input type="text"
               id="holderName"
               name="holderName"
               maxlength="100"
               placeholder="Enter document holder's name"
               required>

        <label for="holderId">Holder ID (optional)</label>

        <input type="number"
               id="holderId"
               name="holderId"
               min="1"
               placeholder="Enter holder ID if available">

        <p class="optional-note">
            Leave this field empty if no holder ID is available.
        </p>

        <label for="issueDate">Issue Date</label>

        <input type="date"
               id="issueDate"
               name="issueDate"
               max="<%= java.time.LocalDate.now() %>"
               required>

        <label for="documentFile">Upload Document</label>

        <input type="file"
               id="documentFile"
               name="documentFile"
               accept=".pdf,.png,.jpg,.jpeg"
               required>

        <p class="optional-note">
            Accepted file types: PDF, PNG, JPG and JPEG.
        </p>

        <button class="submit-button" type="submit">
            Register Document
        </button>

    </form>

    <div class="back-link-wrapper">
        <a class="back-link"
           href="${pageContext.request.contextPath}/dashboard">
            &larr; Back to Dashboard
        </a>
    </div>

</div>

</body>
</html>
