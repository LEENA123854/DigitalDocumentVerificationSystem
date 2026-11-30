
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Verify Document | Digital Document Verification</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">

    <style>
        body:has(.verify-container) {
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

        .verify-container {
            width: 100%;
            max-width: 650px;
            box-sizing: border-box;
            padding: 36px;
            background: linear-gradient(145deg, #12243a, #0c1828);
            border: 1px solid #294055;
            border-radius: 20px;
            box-shadow: 0 24px 70px rgba(0, 0, 0, 0.35);
        }

        .verify-brand {
            margin: 0 0 10px;
            color: #2dd4bf;
            font-size: 12px;
            font-weight: 700;
            letter-spacing: 1.5px;
            text-transform: uppercase;
        }

        .verify-header h1 {
            margin: 0;
            color: #f1f7ff;
            font-size: 29px;
            line-height: 1.4;
        }

        .verify-header p {
            margin: 12px 0 28px;
            color: #aebfd2;
            font-size: 14px;
            line-height: 1.7;
        }

        .verify-section {
            padding: 24px;
            background: #0d1b2b;
            border: 1px solid #294055;
            border-radius: 14px;
        }

        .verify-section h2 {
            margin: 0 0 8px;
            color: #f1f7ff;
            font-size: 21px;
        }

        .verify-description {
            margin: 0 0 22px;
            color: #aebfd2;
            font-size: 13px;
            line-height: 1.7;
        }

        .verify-form {
            display: flex;
            flex-direction: column;
            gap: 10px;
        }

        .verify-form label {
            margin-top: 10px;
            color: #c5d3e2;
            font-size: 14px;
            font-weight: 600;
        }

        .verify-form input[type="text"],
        .verify-form input[type="file"] {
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
        }

        .verify-form input:focus {
            border-color: #2dd4bf;
            box-shadow: 0 0 0 3px rgba(45, 212, 191, 0.12);
        }

        .verify-form input[type="file"] {
            color-scheme: dark;
        }

        .verify-form input[type="file"]::file-selector-button {
            margin-right: 12px;
            padding: 7px 10px;
            border: none;
            border-radius: 5px;
            background: #193b4c;
            color: #5eead4;
            cursor: pointer;
        }

        .verify-note {
            margin: 0;
            color: #8295aa;
            font-size: 12px;
            line-height: 1.6;
        }

        .verify-button {
            width: 100%;
            min-height: 48px;
            margin-top: 18px;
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

        .verify-button:hover {
            background: #5eead4;
        }

        .verify-footer {
            margin-top: 24px;
            padding-top: 20px;
            border-top: 1px solid #294055;
            text-align: center;
        }

        .verify-footer p {
            margin: 0 0 12px;
            color: #8295aa;
            font-size: 12px;
        }

        .verify-footer a {
            color: #5eead4;
            font-size: 14px;
            font-weight: 600;
            text-decoration: none;
        }

        .verify-footer a:hover {
            text-decoration: underline;
        }

        @media (max-width: 520px) {
            body:has(.verify-container) {
                padding: 14px;
            }

            .verify-container {
                padding: 24px 16px;
                border-radius: 14px;
            }

            .verify-header h1 {
                font-size: 25px;
            }

            .verify-section {
                padding: 18px 14px;
            }
        }
    </style>
</head>

<body>

<div class="verify-container">

    <header class="verify-header">
        <p class="verify-brand">Digital Document Verification</p>

        <h1>Verify Your Document</h1>

        <p>
            Check the authenticity of a document using its unique ID
            and uploaded file.
        </p>
    </header>

    <main class="verify-section">
        <h2>Document Verification</h2>

        <p class="verify-description">
            Enter the document ID and upload the document file
            to check whether its contents match the registered record.
        </p>

        <form class="verify-form"
              action="${pageContext.request.contextPath}/verify-file"
              method="post"
              enctype="multipart/form-data">

            <label for="docId">Document ID</label>

            <input type="text"
                   id="docId"
                   name="docId"
                   placeholder="e.g. DOC-379521"
                   required>

            <label for="documentFile">Upload Document</label>

            <input type="file"
                   id="documentFile"
                   name="documentFile"
                   accept=".pdf,.png,.jpg,.jpeg"
                   required>

            <p class="verify-note">
                Accepted file types: PDF, PNG, JPG and JPEG.
            </p>

            <button class="verify-button" type="submit">
                Verify Document
            </button>

        </form>
    </main>

    <footer class="verify-footer">
        <p>Digital Document Verification System</p>

        <a href="${pageContext.request.contextPath}/index.jsp">
            &larr; Back to Home
        </a>
    </footer>

</div>

</body>
</html>
