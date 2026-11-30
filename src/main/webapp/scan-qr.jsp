
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>DocVerify | Scan QR Code</title>

    <script src="https://unpkg.com/html5-qrcode"></script>

    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }

        body {
            font-family: Arial, sans-serif;
            background: #0b1120;
            color: #e5e7eb;
            min-height: 100vh;
            padding: 30px 20px;
        }

        .container {
            max-width: 750px;
            margin: auto;
        }

        .header {
            text-align: center;
            margin-bottom: 30px;
        }

        .header h1 {
            color: #2dd4bf;
            margin-bottom: 12px;
        }

        .header p {
            color: #94a3b8;
            line-height: 1.6;
        }

        .card {
            background: #111c2e;
            border: 1px solid #26364d;
            border-radius: 14px;
            padding: 25px;
            margin-bottom: 20px;
        }

        #reader {
            width: 100%;
            max-width: 500px;
            margin: 20px auto;
            overflow: hidden;
            border-radius: 10px;
        }

        .buttons {
            display: flex;
            justify-content: center;
            gap: 12px;
            flex-wrap: wrap;
            margin-top: 20px;
        }

        button {
            padding: 12px 22px;
            border: none;
            border-radius: 8px;
            cursor: pointer;
            font-size: 15px;
            font-weight: bold;
        }

        .start-btn {
            background: #14b8a6;
            color: #06201e;
        }

        .stop-btn {
            background: #ef4444;
            color: white;
        }

        button:disabled {
            opacity: 0.5;
            cursor: not-allowed;
        }

        .result-box {
            display: none;
            margin-top: 20px;
            padding: 18px;
            background: #0b1120;
            border: 1px solid #2dd4bf;
            border-radius: 10px;
        }

        .result-box h3 {
            color: #2dd4bf;
            margin-bottom: 12px;
        }

        #qrResult {
            word-break: break-word;
            line-height: 1.6;
            color: #f1f5f9;
        }

        .open-btn {
            display: none;
            background: #2dd4bf;
            color: #0b1120;
            margin-top: 15px;
        }

        .status {
            text-align: center;
            margin-top: 15px;
            color: #94a3b8;
        }

        .error {
            color: #f87171;
        }

        .success {
            color: #34d399;
        }

        .back-link {
            display: inline-block;
            color: #2dd4bf;
            text-decoration: none;
            margin-top: 20px;
        }

        .back-link:hover {
            text-decoration: underline;
        }

        @media(max-width: 600px) {
            body {
                padding: 20px 12px;
            }

            .card {
                padding: 16px;
            }

            .header h1 {
                font-size: 25px;
            }
        }
    </style>
</head>

<body>

<div class="container">

    <div class="header">
        <h1>Scan QR Code</h1>
        <p>
            Scan a document QR code to read its information
            or open its verification page.
        </p>
    </div>

    <div class="card">

        <h2 style="text-align:center;">QR Scanner</h2>

        <div id="reader"></div>

        <div class="buttons">

            <button id="startBtn" class="start-btn"
                    onclick="startScanner()">
                Start Camera
            </button>

            <button id="stopBtn" class="stop-btn"
                    onclick="stopScanner()" disabled>
                Stop Camera
            </button>

        </div>

        <p id="status" class="status">
            Click Start Camera to begin scanning.
        </p>

        <div id="resultBox" class="result-box">

            <h3>QR Code Result</h3>

            <p id="qrResult"></p>

            <button id="openBtn" class="open-btn"
                    onclick="openVerification()">
                Open Verification Page
            </button>

        </div>

    </div>

    <a href="${pageContext.request.contextPath}/dashboard"
       class="back-link">
        ← Back to Dashboard
    </a>

</div>

<script>

    let scanner = null;
    let scannedData = "";
    let isScanning = false;

    function startScanner() {

        if (isScanning) {
            return;
        }

        scanner = new Html5Qrcode("reader");

        document.getElementById("status").innerText =
            "Requesting camera permission...";

        scanner.start(
            { facingMode: "environment" },
            {
                fps: 10,
                qrbox: { width: 250, height: 250 }
            },

            function(decodedText) {

                scannedData = decodedText;

                document.getElementById("qrResult").textContent =
                    decodedText;

                document.getElementById("resultBox").style.display =
                    "block";

                document.getElementById("status").innerText =
                    "QR code scanned successfully!";

                document.getElementById("status").className =
                    "status success";

                document.getElementById("startBtn").disabled = true;

                document.getElementById("openBtn").style.display =
                    "none";

                if (isVerificationUrl(decodedText)) {
                    document.getElementById("openBtn").style.display =
                        "inline-block";
                }

                stopScanner();

            },

            function(errorMessage) {
                // Normal scanning frame errors are ignored.
            }

        ).then(function() {

            isScanning = true;

            document.getElementById("startBtn").disabled = true;
            document.getElementById("stopBtn").disabled = false;

            document.getElementById("status").innerText =
                "Camera active. Point it at a QR code.";

        }).catch(function(error) {

            document.getElementById("status").innerText =
                "Camera error: " + error;

            document.getElementById("status").className =
                "status error";

        });

    }

    function stopScanner() {

        if (scanner && isScanning) {

            scanner.stop().then(function() {

                isScanning = false;

                document.getElementById("stopBtn").disabled = true;

                if (!scannedData) {
                    document.getElementById("startBtn").disabled = false;
                }

            }).catch(function(error) {

                console.log("Camera stop error:", error);

            });

        }

    }

    function isVerificationUrl(value) {

        try {

            const url = new URL(value);

            return url.searchParams.has("docId")
                && (
                    url.pathname.endsWith("/verify")
                    || url.pathname.endsWith("/verify.jsp")
                );

        } catch (error) {

            return false;

        }

    }

    function openVerification() {

        if (!scannedData) {
            return;
        }

        try {

            const scannedUrl = new URL(scannedData);

            // Only allow HTTP or HTTPS URLs.
            if (
                scannedUrl.protocol !== "http:"
                && scannedUrl.protocol !== "https:"
            ) {
                alert("Invalid verification URL.");
                return;
            }

            if (!isVerificationUrl(scannedData)) {
                alert("This QR code is not a recognized document verification QR.");
                return;
            }

            window.location.href = scannedData;

        } catch (error) {

            alert("Invalid QR code URL.");

        }

    }

</script>

</body>
</html>
