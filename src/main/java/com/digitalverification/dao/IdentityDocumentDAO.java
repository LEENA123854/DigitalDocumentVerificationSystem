
package com.digitalverification.dao;

import com.digitalverification.model.IdentityDocument;
import com.digitalverification.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class IdentityDocumentDAO {

    // Map database record to IdentityDocument object
    private IdentityDocument mapResultSetToIdentityDocument(
            ResultSet rs) throws SQLException {

        IdentityDocument document = new IdentityDocument();

        document.setIdentityDocumentId(
                rs.getLong("identity_document_id"));

        document.setUserId(rs.getInt("userid"));

        document.setIdentityType(
                rs.getString("identity_type"));

        document.setStorageKey(
                rs.getString("storage_key"));

        document.setFileHash(
                rs.getString("file_hash"));

        document.setMaskedDocumentNumber(
                rs.getString("masked_document_number"));

        document.setStatus(rs.getString("status"));

        document.setCurrent(rs.getBoolean("is_current"));

        document.setUploadedAt(
                rs.getTimestamp("uploaded_at"));

        document.setReviewedAt(
                rs.getTimestamp("reviewed_at"));

        int reviewedBy = rs.getInt("reviewed_by");

        if (rs.wasNull()) {
            document.setReviewedBy(null);
        } else {
            document.setReviewedBy(reviewedBy);
        }

        return document;
    }

    // Find identity document using document ID and owner ID
    public IdentityDocument getIdentityDocumentByIdAndUserId(
            long identityDocumentId, int userId) throws SQLException {

        String sql = "SELECT * FROM identity_document " +
                "WHERE identity_document_id = ? AND userid = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, identityDocumentId);
            ps.setInt(2, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapResultSetToIdentityDocument(rs);
                }
            }
        }

        return null;
    }

    // Find identity document by ID (used by ADMIN review)
    public IdentityDocument getIdentityDocumentById(
            long identityDocumentId) throws SQLException {

        if (identityDocumentId <= 0) {
            return null;
        }

        String sql = "SELECT * FROM identity_document " +
                "WHERE identity_document_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, identityDocumentId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapResultSetToIdentityDocument(rs);
                }
            }
        }

        return null;
    }

    // Save a newly uploaded identity document
    public long saveIdentityDocument(
            IdentityDocument document) throws SQLException {

        String sql = "INSERT INTO identity_document " +
                "(userid, identity_type, storage_key, file_hash, " +
                "masked_document_number, status, is_current) " +
                "VALUES (?, ?, ?, ?, ?, 'PENDING', 0)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, document.getUserId());
            ps.setString(2, document.getIdentityType());
            ps.setString(3, document.getStorageKey());
            ps.setString(4, document.getFileHash());
            ps.setString(5, document.getMaskedDocumentNumber());

            int affectedRows = ps.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException(
                        "Saving identity document failed.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {

                if (keys.next()) {
                    long generatedId = keys.getLong(1);
                    document.setIdentityDocumentId(generatedId);
                    return generatedId;
                }
            }
        }

        throw new SQLException(
                "Saving identity document failed. No ID generated.");
    }

    // Get all identity documents uploaded by a particular user
    public List<IdentityDocument> getIdentityDocumentsByUserId(
            int userId) throws SQLException {

        List<IdentityDocument> documents = new ArrayList<>();

        String sql = "SELECT * FROM identity_document " +
                "WHERE userid = ? ORDER BY uploaded_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    documents.add(
                            mapResultSetToIdentityDocument(rs));
                }
            }
        }

        return documents;
    }

    // Get all pending identity documents for ADMIN review
    public List<IdentityDocument> getPendingIdentityDocuments()
            throws SQLException {

        List<IdentityDocument> documents = new ArrayList<>();

        String sql = "SELECT * FROM identity_document " +
                "WHERE status = 'PENDING' " +
                "ORDER BY uploaded_at ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                documents.add(
                        mapResultSetToIdentityDocument(rs));
            }
        }

        return documents;
    }

    // Approve or reject a pending identity document
    public boolean reviewIdentityDocument(
            long identityDocumentId,
            int reviewerId,
            String decision) throws SQLException {

        if (!"VERIFIED".equals(decision)
                && !"REJECTED".equals(decision)) {

            throw new IllegalArgumentException(
                    "Decision must be VERIFIED or REJECTED.");
        }

        if (identityDocumentId <= 0 || reviewerId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid document ID or reviewer ID.");
        }

        String selectSql =
                "SELECT userid, identity_type, status " +
                        "FROM identity_document " +
                        "WHERE identity_document_id = ? FOR UPDATE";

        String replaceSql =
                "UPDATE identity_document " +
                        "SET status = 'REPLACED', is_current = 0 " +
                        "WHERE userid = ? AND identity_type = ? " +
                        "AND is_current = 1";

        String reviewSql =
                "UPDATE identity_document " +
                        "SET status = ?, is_current = ?, " +
                        "reviewed_by = ?, reviewed_at = CURRENT_TIMESTAMP " +
                        "WHERE identity_document_id = ? AND status = 'PENDING'";

        String auditSql =
                "INSERT INTO audit_log (userid, action, docid) " +
                        "VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                int userId;
                String identityType;
                String currentStatus;

                // Lock the document being reviewed
                try (PreparedStatement ps =
                             conn.prepareStatement(selectSql)) {

                    ps.setLong(1, identityDocumentId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }

                        userId = rs.getInt("userid");
                        identityType = rs.getString("identity_type");
                        currentStatus = rs.getString("status");
                    }
                }

                // Only pending documents can be reviewed
                if (!"PENDING".equals(currentStatus)) {
                    conn.rollback();
                    return false;
                }

                // When approving, replace the previous current document
                if ("VERIFIED".equals(decision)) {

                    try (PreparedStatement ps =
                                 conn.prepareStatement(replaceSql)) {

                        ps.setInt(1, userId);
                        ps.setString(2, identityType);
                        ps.executeUpdate();
                    }
                }

                // Update the document being reviewed
                try (PreparedStatement ps =
                             conn.prepareStatement(reviewSql)) {

                    ps.setString(1, decision);

                    ps.setBoolean(
                            2, "VERIFIED".equals(decision));

                    ps.setInt(3, reviewerId);
                    ps.setLong(4, identityDocumentId);

                    int updatedRows = ps.executeUpdate();

                    if (updatedRows != 1) {
                        conn.rollback();
                        return false;
                    }
                }

                // Insert audit log in the same transaction
                try (PreparedStatement ps =
                             conn.prepareStatement(auditSql)) {

                    ps.setInt(1, reviewerId);

                    ps.setString(
                            2,
                            "VERIFIED".equals(decision)
                                    ? "IDENTITY_DOCUMENT_APPROVED"
                                    : "IDENTITY_DOCUMENT_REJECTED"
                    );

                    ps.setString(
                            3,
                            "IDENTITY-" + identityDocumentId
                    );

                    int auditRows = ps.executeUpdate();

                    if (auditRows != 1) {
                        conn.rollback();
                        return false;
                    }
                }

                conn.commit();
                return true;

            } catch (SQLException | RuntimeException e) {

                conn.rollback();
                throw e;

            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}
