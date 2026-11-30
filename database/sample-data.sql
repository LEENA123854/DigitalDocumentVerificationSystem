USE digital_doc_verification_db;

-- 1. Insert Initial Document Types
INSERT INTO document_type (type_name, description, is_active) VALUES
                                                                  ('Marksheet', 'Official academic statement of marks', 1),
                                                                  ('Degree Certificate', 'University degree completion certificate', 1),
                                                                  ('Offer Letter', 'Employment offer letter from organization', 1),
                                                                  ('Experience Letter', 'Work experience certificate from employer', 1),
                                                                  ('Other Approved Document', 'General verified official document', 1)
    ON DUPLICATE KEY UPDATE description = VALUES(description);

-- 2. Insert Test Users (Password for all 3 users is: Password@123)
-- BCrypt Hash: $2a$10$wOaA3I8f4uA3/vL8YpP1yeBvKqZ7qgR8fX3yH2rG9sK1wE4tL6eWi
INSERT INTO `user` (name, email, mobileno, password, role) VALUES
                                                               ('System Administrator', 'admin@verification.com', '9876543210', '$2a$10$wOaA3I8f4uA3/vL8YpP1yeBvKqZ7qgR8fX3yH2rG9sK1wE4tL6eWi', 'ADMIN'),
                                                               ('ABC University Issuer', 'issuer@university.com', '9876543211', '$2a$10$wOaA3I8f4uA3/vL8YpP1yeBvKqZ7qgR8fX3yH2rG9sK1wE4tL6eWi', 'ISSUER'),
                                                               ('John Doe Student', 'holder@example.com', '9876543212', '$2a$10$wOaA3I8f4uA3/vL8YpP1yeBvKqZ7qgR8fX3yH2rG9sK1wE4tL6eWi', 'HOLDER')
    ON DUPLICATE KEY UPDATE name = VALUES(name);