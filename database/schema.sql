-- Create Database
CREATE DATABASE IF NOT EXISTS digital_doc_verification_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE digital_doc_verification_db;

-- Disable foreign key checks temporarily
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS audit_log;
DROP TABLE IF EXISTS verification;
DROP TABLE IF EXISTS document;
DROP TABLE IF EXISTS document_type;
DROP TABLE IF EXISTS `user`;

SET FOREIGN_KEY_CHECKS = 1;


-- 1. USER TABLE
CREATE TABLE `user` (
                        userid INT AUTO_INCREMENT PRIMARY KEY,
                        name VARCHAR(100) NOT NULL,
                        email VARCHAR(150) NOT NULL UNIQUE,
                        mobileno VARCHAR(15) NOT NULL,
                        password VARCHAR(255) NOT NULL,
                        role ENUM('ADMIN', 'ISSUER', 'HOLDER') NOT NULL,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;


-- 2. DOCUMENT_TYPE TABLE
CREATE TABLE document_type (
                               typeid INT AUTO_INCREMENT PRIMARY KEY,
                               type_name VARCHAR(100) NOT NULL UNIQUE,
                               description VARCHAR(255),
                               is_active TINYINT(1) DEFAULT 1
) ENGINE=InnoDB;


-- 3. DOCUMENT TABLE
CREATE TABLE document (
                          docid VARCHAR(60) PRIMARY KEY,
                          doctype_id INT NOT NULL,
                          holder_name VARCHAR(100) NOT NULL,
                          holder_id INT NULL,
                          issue_date DATE NOT NULL,
                          issuer_id INT NOT NULL,
                          file_hash VARCHAR(64) NOT NULL,
                          qr_code_path VARCHAR(255) NOT NULL,
                          status ENUM('ACTIVE', 'REVOKED') DEFAULT 'ACTIVE',
                          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

                          CONSTRAINT fk_doc_type
                              FOREIGN KEY (doctype_id)
                                  REFERENCES document_type(typeid),

                          CONSTRAINT fk_doc_issuer
                              FOREIGN KEY (issuer_id)
                                  REFERENCES `user`(userid),

                          CONSTRAINT fk_doc_holder
                              FOREIGN KEY (holder_id)
                                  REFERENCES `user`(userid)
                                  ON DELETE SET NULL
) ENGINE=InnoDB;


-- 4. VERIFICATION TABLE
CREATE TABLE verification (
                              vid INT AUTO_INCREMENT PRIMARY KEY,
                              docid VARCHAR(60) NOT NULL,
                              verifier_name VARCHAR(100) DEFAULT 'Public Verifier',
                              verifier_email VARCHAR(150) DEFAULT 'N/A',
                              vdate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                              result ENUM('AUTHENTIC', 'TAMPERED', 'REVOKED', 'NOT_FOUND') NOT NULL,

                              CONSTRAINT fk_verif_doc
                                  FOREIGN KEY (docid)
                                      REFERENCES document(docid)
                                      ON DELETE CASCADE
) ENGINE=InnoDB;


-- 5. AUDIT_LOG TABLE
CREATE TABLE audit_log (
                           logid INT AUTO_INCREMENT PRIMARY KEY,
                           userid INT NOT NULL,
                           action VARCHAR(255) NOT NULL,
                           docid VARCHAR(60) NULL,
                           logdate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

                           CONSTRAINT fk_audit_user
                               FOREIGN KEY (userid)
                                   REFERENCES `user`(userid),

                           CONSTRAINT fk_audit_doc



                               FOREIGN KEY (docid)
                                   REFERENCES document(docid)
                                   ON DELETE SET NULL
) ENGINE=InnoDB;


-- Performance Indexes
CREATE INDEX idx_user_email ON `user`(email);
CREATE INDEX idx_doc_hash ON document(file_hash);
CREATE INDEX idx_verif_docid ON verification(docid);