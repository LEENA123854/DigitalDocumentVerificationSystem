
-- Migration: V2_001
-- Purpose: Add institution and institution-user management.
-- Existing tables and records remain unchanged.

CREATE TABLE institution (
                             institution_id INT NOT NULL AUTO_INCREMENT,
                             institution_name VARCHAR(200) NOT NULL,
                             institution_type ENUM(
        'UNIVERSITY',
        'COLLEGE',
        'EMPLOYER',
        'OTHER'
    ) NOT NULL DEFAULT 'OTHER',
                             registration_number VARCHAR(100) DEFAULT NULL,
                             email VARCHAR(150) DEFAULT NULL,
                             contact_number VARCHAR(15) DEFAULT NULL,
                             address VARCHAR(500) DEFAULT NULL,
                             status ENUM(
        'PENDING',
        'APPROVED',
        'REJECTED',
        'SUSPENDED'
    ) NOT NULL DEFAULT 'PENDING',
                             created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                             approved_by INT DEFAULT NULL,
                             approved_at TIMESTAMP NULL DEFAULT NULL,

                             PRIMARY KEY (institution_id),
                             UNIQUE KEY uk_institution_registration (registration_number),

                             CONSTRAINT fk_institution_approved_by
                                 FOREIGN KEY (approved_by)
                                     REFERENCES `user` (userid)
);

CREATE TABLE institution_user (
                                  institution_user_id INT NOT NULL AUTO_INCREMENT,
                                  institution_id INT NOT NULL,
                                  userid INT NOT NULL,
                                  institution_role ENUM(
        'INSTITUTION_ADMIN',
        'ISSUER'
    ) NOT NULL,
                                  status ENUM(
        'PENDING',
        'ACTIVE',
        'REJECTED'
    ) NOT NULL DEFAULT 'PENDING',
                                  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

                                  PRIMARY KEY (institution_user_id),
                                  UNIQUE KEY uk_institution_user (institution_id, userid),

                                  CONSTRAINT fk_institution_user_institution
                                      FOREIGN KEY (institution_id)
                                          REFERENCES institution (institution_id),

                                  CONSTRAINT fk_institution_user_user
                                      FOREIGN KEY (userid)
                                          REFERENCES `user` (userid)
);
