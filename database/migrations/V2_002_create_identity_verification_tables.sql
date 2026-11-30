
-- DocVerify Identity Verification Module
-- Migration: V2_002
-- MySQL 8.0+
-- Existing tables and records are not modified.

CREATE TABLE identity_document (
                                   identity_document_id BIGINT NOT NULL AUTO_INCREMENT,
                                   userid INT NOT NULL,

                                   identity_type ENUM(
        'PASSPORT',
        'DRIVING_LICENSE',
        'VOTER_ID',
        'PAN',
        'AADHAAR'
    ) NOT NULL,

                                   storage_key VARCHAR(500) NOT NULL,
                                   file_hash CHAR(64) NOT NULL,
                                   masked_document_number VARCHAR(50),

                                   status ENUM(
        'PENDING',
        'VERIFIED',
        'REJECTED',
        'REPLACED'
    ) NOT NULL DEFAULT 'PENDING',

                                   is_current BOOLEAN NOT NULL DEFAULT FALSE,
                                   current_identity_type VARCHAR(30)
                                       GENERATED ALWAYS AS (
                                           CASE
                                               WHEN is_current = TRUE THEN identity_type
                                               ELSE NULL
                                               END
                                           ) STORED,

                                   uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                   reviewed_at TIMESTAMP NULL,
                                   reviewed_by INT NULL,

                                   PRIMARY KEY (identity_document_id),

                                   UNIQUE KEY uk_current_identity (
                                       userid,
                                       current_identity_type
                                       ),

                                   KEY idx_identity_user (userid),
                                   KEY idx_identity_status (status),

                                   CONSTRAINT fk_identity_user
                                       FOREIGN KEY (userid) REFERENCES user(userid),

                                   CONSTRAINT fk_identity_reviewer
                                       FOREIGN KEY (reviewed_by) REFERENCES user(userid),

                                   CONSTRAINT chk_identity_current_status
                                       CHECK (
                                           is_current = FALSE
                                               OR status = 'VERIFIED'
                                           )

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;


CREATE TABLE identity_verification (
                                       identity_verification_id BIGINT NOT NULL AUTO_INCREMENT,
                                       identity_document_id BIGINT NOT NULL,

                                       encrypted_ocr_details MEDIUMTEXT,
                                       encrypted_entered_details MEDIUMTEXT,

                                       name_match BOOLEAN NULL,
                                       dob_match BOOLEAN NULL,

                                       result ENUM(
        'PENDING',
        'MATCHED',
        'MISMATCH',
        'MANUAL_REVIEW',
        'APPROVED',
        'REJECTED'
    ) NOT NULL DEFAULT 'PENDING',

                                       reviewer_id INT NULL,
                                       review_notes TEXT,
                                       verified_at TIMESTAMP NULL,
                                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

                                       PRIMARY KEY (identity_verification_id),

                                       KEY idx_identity_verification_document (
        identity_document_id
    ),

                                       KEY idx_identity_verification_result (result),

                                       CONSTRAINT fk_identity_verification_document
                                           FOREIGN KEY (identity_document_id)
                                               REFERENCES identity_document(identity_document_id),

                                       CONSTRAINT fk_identity_verification_reviewer
                                           FOREIGN KEY (reviewer_id) REFERENCES user(userid)

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;


CREATE TABLE identity_access_log (
                                     identity_access_log_id BIGINT NOT NULL AUTO_INCREMENT,
                                     identity_document_id BIGINT NOT NULL,
                                     accessed_by INT NOT NULL,

                                     action ENUM(
        'VIEW',
        'DOWNLOAD',
        'UPLOAD',
        'UPDATE',
        'REVIEW',
        'REPLACE'
    ) NOT NULL,

                                     purpose VARCHAR(255) NOT NULL,
                                     accessed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

                                     PRIMARY KEY (identity_access_log_id),

                                     KEY idx_identity_access_document (
        identity_document_id
    ),

                                     KEY idx_identity_access_user (accessed_by),

                                     CONSTRAINT fk_identity_access_document
                                         FOREIGN KEY (identity_document_id)
                                             REFERENCES identity_document(identity_document_id),

                                     CONSTRAINT fk_identity_access_user
                                         FOREIGN KEY (accessed_by) REFERENCES user(userid)

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;
