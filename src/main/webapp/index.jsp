
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>DocVerify | Digital Document Verification System</title>
    <meta name="description"
          content="Securely verify digital documents and identity documents with DocVerify.">

    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }

        :root {
            --bg: #08111f;
            --surface: #0d1b2b;
            --card: #102238;
            --border: #26394d;
            --primary: #2dd4bf;
            --primary-light: #5eead4;
            --text: #f1f7ff;
            --muted: #a6b5c8;
        }

        html { scroll-behavior: smooth; }

        body {
            font-family: "Segoe UI", Arial, sans-serif;
            background: var(--bg);
            color: var(--text);
            min-height: 100vh;
            line-height: 1.6;
        }

        a { text-decoration: none; }

        .navbar {
            min-height: 86px;
            display: flex;
            justify-content: space-between;
            align-items: center;
            gap: 24px;
            padding: 16px 7%;
            background: #0b1626;
            border-bottom: 1px solid var(--border);
        }

        .brand {
            display: flex;
            align-items: center;
            gap: 12px;
        }

        .brand-icon {
            width: 44px;
            height: 44px;
            display: grid;
            place-items: center;
            background: #123c40;
            border: 1px solid #20565a;
            border-radius: 12px;
            color: var(--primary-light);
            font-size: 24px;
        }

        .brand-name {
            font-size: 22px;
            font-weight: 750;
            color: var(--primary-light);
            line-height: 1.2;
        }

        .brand-subtitle {
            color: #b7c7d9;
            font-size: 11px;
            margin-top: 4px;
        }

        .nav-links {
            display: flex;
            align-items: center;
            gap: 26px;
        }

        .nav-link {
            color: #c1cddd;
            font-size: 14px;
            transition: color 0.2s ease;
        }

        .nav-link:hover,
        .nav-link.active {
            color: var(--primary-light);
        }

        .nav-cta {
            padding: 10px 15px;
            border: 1px solid #287f76;
            border-radius: 8px;
            color: var(--primary-light);
        }

        .nav-cta:hover { background: #123c40; }

        .hero {
            padding: 85px 20px 75px;
            text-align: center;
            background: radial-gradient(
                ellipse at 50% 0%,
                rgba(45, 212, 191, 0.10), transparent 62%
            );
        }

        .hero-content {
            max-width: 850px;
            margin: 0 auto;
        }

        .tag {
            display: inline-block;
            margin-bottom: 25px;
            padding: 8px 14px;
            border: 1px solid #20565a;
            border-radius: 30px;
            background: #10343a;
            color: var(--primary-light);
            font-size: 11px;
            font-weight: 650;
            letter-spacing: 1.2px;
        }

        h1 {
            margin-bottom: 22px;
            font-size: clamp(36px, 5vw, 58px);
            line-height: 1.15;
            letter-spacing: -1.5px;
        }

        h1 span { color: var(--primary); }

        .description {
            max-width: 680px;
            margin: 0 auto;
            color: var(--muted);
            font-size: 16px;
            line-height: 1.9;
        }

        .hero-actions {
            display: flex;
            justify-content: center;
            flex-wrap: wrap;
            gap: 13px;
            margin-top: 30px;
        }

        .btn {
            display: inline-flex;
            justify-content: center;
            align-items: center;
            gap: 8px;
            padding: 13px 20px;
            border: 1px solid transparent;
            border-radius: 8px;
            font-family: inherit;
            font-size: 14px;
            font-weight: 650;
            cursor: pointer;
            transition: 0.2s ease;
        }

        .btn-primary {
            background: var(--primary);
            color: #06211f;
        }

        .btn-primary:hover {
            background: var(--primary-light);
            transform: translateY(-1px);
        }

        .btn-outline {
            border-color: #287f76;
            color: var(--primary-light);
            background: transparent;
        }

        .btn-outline:hover { background: #123c40; }

        .login-note {
            margin-top: 20px;
            color: #91a6ba;
            font-size: 12px;
        }

        .features-section {
            padding: 65px 7% 80px;
            background: #0b1626;
            border-top: 1px solid #1d3045;
        }

        .section-heading {
            margin-bottom: 12px;
            text-align: center;
            font-size: clamp(25px, 3vw, 34px);
            letter-spacing: -0.5px;
        }

        .section-description {
            max-width: 650px;
            margin: 0 auto 38px;
            color: var(--muted);
            text-align: center;
            font-size: 14px;
        }

        .module-heading {
            max-width: 1100px;
            margin: 42px auto 20px;
            color: var(--primary-light);
            font-size: 21px;
        }

        .features-grid {
            max-width: 1100px;
            margin: 0 auto;
            display: grid;
            grid-template-columns: repeat(4, minmax(0, 1fr));
            gap: 18px;
        }

        .feature-link {
            display: block;
            color: inherit;
            text-decoration: none;
        }

        .feature-card {
            min-width: 0;
            height: 100%;
            padding: 24px 20px;
            border: 1px solid var(--border);
            border-radius: 13px;
            background: linear-gradient(145deg, #12243a, #0d1a2a);
            transition: transform 0.2s ease, border-color 0.2s ease;
        }

        .feature-card:hover {
            transform: translateY(-4px);
            border-color: #287f76;
        }

        .feature-icon {
            width: 48px;
            height: 48px;
            display: grid;
            place-items: center;
            margin-bottom: 20px;
            border-radius: 12px;
            background: #123c40;
            color: var(--primary-light);
            font-size: 24px;
        }

        .feature-card h3 {
            margin-bottom: 10px;
            font-size: 16px;
        }

        .feature-card p {
            color: var(--muted);
            font-size: 13px;
            line-height: 1.8;
        }

        .card-note {
            display: inline-block;
            margin-top: 14px;
            color: var(--primary-light);
            font-size: 12px;
            font-weight: 600;
        }

        .login-strip {
            max-width: 1100px;
            margin: 45px auto 0;
            padding: 25px;
            border: 1px solid #294258;
            border-radius: 13px;
            background: #102238;
            text-align: center;
        }

        .login-strip h3 {
            margin-bottom: 8px;
            font-size: 19px;
        }

        .login-strip p {
            margin-bottom: 18px;
            color: var(--muted);
            font-size: 13px;
        }

        .footer {
            padding: 25px 20px;
            border-top: 1px solid var(--border);
            background: var(--bg);
            text-align: center;
        }

        .footer-brand {
            margin-bottom: 4px;
            color: var(--primary-light);
            font-size: 16px;
            font-weight: 700;
        }

        .footer p {
            color: #8295aa;
            font-size: 12px;
        }

        @media (max-width: 900px) {
            .navbar { padding: 16px 5%; }
            .nav-links { gap: 15px; }

            .features-grid {
                grid-template-columns: repeat(2, minmax(0, 1fr));
            }
        }

        @media (max-width: 600px) {
            .navbar {
                flex-direction: column;
                align-items: flex-start;
                gap: 18px;
            }

            .nav-links {
                width: 100%;
                flex-wrap: wrap;
                gap: 13px 18px;
            }

            .nav-link { font-size: 13px; }

            .hero { padding: 60px 18px 55px; }

            h1 {
                font-size: 38px;
                letter-spacing: -1px;
            }

            .description { font-size: 14px; }

            .features-section { padding: 50px 18px 60px; }

            .features-grid {
                grid-template-columns: 1fr;
                gap: 14px;
            }

            .feature-card { padding: 21px; }
        }
    </style>
</head>

<body>

<%
    String ctx = request.getContextPath();
%>

<header class="navbar">
    <a class="brand" href="<%= ctx %>/index.jsp">
        <div class="brand-icon">&#128274;</div>
        <div>
            <div class="brand-name">DocVerify</div>
            <div class="brand-subtitle">
                Digital Document Verification System
            </div>
        </div>
    </a>

    <nav class="nav-links" aria-label="Main navigation">
        <a class="nav-link active" href="<%= ctx %>/index.jsp">Home</a>
        <a class="nav-link" href="#features">Services</a>
        <a class="nav-link" href="<%= ctx %>/login">Login</a>
        <a class="nav-link nav-cta"
           href="<%= ctx %>/login">Get Started</a>
    </nav>
</header>

<main>
    <section class="hero">
        <div class="hero-content">
            <div class="tag">SECURE DOCUMENT & IDENTITY VERIFICATION</div>

            <h1>
                Trust Every Document.<br>
                <span>Verify with Confidence.</span>
            </h1>

            <p class="description">
                A secure digital platform to verify document authenticity,
                check file integrity, and validate identity documents
                through a simple and reliable process.
            </p>

            <div class="hero-actions">
                <a class="btn btn-primary" href="<%= ctx %>/login">
                    Login to Get Started &rarr;
                </a>
                <a class="btn btn-outline" href="#features">
                    Explore Services
                </a>
            </div>

            <div class="login-note">
                &#128274; Login is required to access all verification services.
            </div>
        </div>
    </section>

    <section class="features-section" id="features">
        <h2 class="section-heading">Our Verification Services</h2>

        <p class="section-description">
            DocVerify provides two important verification modules
            to help check document authenticity and identity information.
        </p>

        <h3 class="module-heading">01. Document Verification</h3>

        <div class="features-grid">

            <a class="feature-link" href="<%= ctx %>/verify.jsp">
                <article class="feature-card">
                    <div class="feature-icon">&#128269;</div>
                    <h3>Document ID Verification</h3>
                    <p>
                        Check a registered document using its unique
                        identification number.
                    </p>
                    <span class="card-note">Login required</span>
                </article>
            </a>

            <!-- Updated: QR Code Verification card is now clickable -->
            <a class="feature-link" href="<%= ctx %>/verify.jsp">
                <article class="feature-card">
                    <div class="feature-icon">&#9638;</div>
                    <h3>QR Code Verification</h3>
                    <p>
                        Access document verification details through
                        the associated QR code.
                    </p>
                    <span class="card-note">Verify Document</span>
                </article>
            </a>

            <a class="feature-link" href="<%= ctx %>/verify.jsp">
                <article class="feature-card">
                    <div class="feature-icon">&#128196;</div>
                    <h3>File Integrity</h3>
                    <p>
                        Compare an uploaded document's SHA-256 hash
                        with its registered file hash.
                    </p>
                    <span class="card-note">Login required</span>
                </article>
            </a>

            <a class="feature-link" href="<%= ctx %>/my-identity-documents">
                <article class="feature-card">
                    <div class="feature-icon">&#128737;</div>
                    <h3>Document Status</h3>
                    <p>
                        Check whether a registered document is active,
                        verified, or revoked.
                    </p>
                    <span class="card-note">Login required</span>
                </article>
            </a>

        </div>

        <h3 class="module-heading">02. Identity Verification</h3>

        <div class="features-grid">

            <a class="feature-link" href="<%= ctx %>/upload-identity">
                <article class="feature-card">
                    <div class="feature-icon">&#128100;</div>
                    <h3>PAN Card Verification</h3>
                    <p>
                        Submit PAN identity documents for review
                        and verification.
                    </p>
                    <span class="card-note">Login required</span>
                </article>
            </a>

            <a class="feature-link" href="<%= ctx %>/upload-identity">
                <article class="feature-card">
                    <div class="feature-icon">&#127968;</div>
                    <h3>Aadhaar Verification</h3>
                    <p>
                        Upload Aadhaar identity documents through
                        the secure identity verification module.
                    </p>
                    <span class="card-note">Login required</span>
                </article>
            </a>

            <a class="feature-link" href="<%= ctx %>/upload-identity">
                <article class="feature-card">
                    <div class="feature-icon">&#128196;</div>
                    <h3>Passport Verification</h3>
                    <p>
                        Submit passport documents for identity
                        review and verification.
                    </p>
                    <span class="card-note">Login required</span>
                </article>
            </a>

            <a class="feature-link" href="<%= ctx %>/upload-identity">
                <article class="feature-card">
                    <div class="feature-icon">&#128663;</div>
                    <h3>Driving Licence</h3>
                    <p>
                        Upload driving licence documents for
                        identity verification and review.
                    </p>
                    <span class="card-note">Login required</span>
                </article>
            </a>

        </div>

        <div class="login-strip">
            <h3>Ready to Verify Your Documents?</h3>
            <p>
                Login to your DocVerify account to access
                document and identity verification services.
            </p>
            <a class="btn btn-primary" href="<%= ctx %>/login">
                Login Now &rarr;
            </a>
        </div>
    </section>
</main>

<footer class="footer">
    <div class="footer-brand">DocVerify</div>
    <p>Digital Document Verification System</p>
    <p>&copy; 2026 DocVerify. All rights reserved.</p>
</footer>

</body>
</html>
