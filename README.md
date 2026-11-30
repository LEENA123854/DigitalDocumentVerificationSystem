# Digital Document Verification System

A Java-based web application designed to register, verify, and manage digital documents securely. The system provides document verification using unique document IDs and file hashing, along with QR code generation and identity document management.

## Features

- User registration and login
- Role-based access for Admin, Issuer, and Holder
- Digital document registration
- File integrity verification using hashing
- QR code generation and scanning
- Identity document upload and management
- Admin review and approval/rejection of identity documents
- Audit logs for tracking verification activities
- Secure storage of uploaded identity documents

## Technologies Used

| Technology | Purpose |
|---|---|
| Java 17 | Backend development |
| JSP & Servlets | Web application |
| JDBC | Database connectivity |
| MySQL 8 | Database |
| HTML, CSS, JavaScript | Frontend |
| Apache Tomcat 10.1 | Application server |
| Maven | Build and dependency management |
| ZXing | QR code generation |
| BCrypt | Password hashing |

## Project Structure

```text
DigitalDocumentVerificationSystem/
├── database/
│   ├── migrations/
│   ├── sample-data.sql
│   └── schema.sql
├── src/
│   ├── main/
│   │   ├── java/
│   │   └── webapp/
│   └── test/
├── pom.xml
├── .gitignore
└── project-structure.txt
```

## Prerequisites

- JDK 17
- Apache Tomcat 10.1
- MySQL 8.0
- Maven
- IntelliJ IDEA or another Java IDE

## Setup and Installation

1. Clone the repository:

```bash
git clone https://github.com/LEENA123854/DigitalDocumentVerificationSystem.git
```

2. Open the project in IntelliJ IDEA.

3. Create the MySQL database using the provided SQL files in the `database` folder. Review `schema.sql` before executing it because it contains table-drop statements.

4. Configure the database environment variables:

```text
DOCVERIFY_DB_URL
DOCVERIFY_DB_USER
DOCVERIFY_DB_PASSWORD
```

5. Configure the identity document encryption key:

```text
DOCVERIFY_IDENTITY_ENCRYPTION_KEY_BASE64
```

Use your own secure key. Never commit passwords or encryption keys to GitHub.

6. Build the project:

```bash
mvn clean package
```

7. Deploy the generated WAR file to Apache Tomcat 10.1.

8. Open the application:

```text
http://localhost:8080/DigitalDocumentVerification/
```

## Security Notes

- Do not upload real identity documents or personal information to the repository.
- Use environment variables for database credentials and encryption keys.
- Sample database accounts are for local testing only. Change demo credentials before use.

## Author

**Leena Sahu**

GitHub: https://github.com/LEENA123854

## Project Status

Academic MCA project – developed using Java, JSP, Servlets, JDBC, and MySQL.
