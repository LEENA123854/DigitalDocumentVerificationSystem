
package com.digitalverification.dao;

import com.digitalverification.model.Document;
import com.digitalverification.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class DocumentDAO {

    private Document mapResultSetToDocument(ResultSet rs)
            throws SQLException {

        Document doc = new Document();

        doc.setDocId(rs.getString("docid"));
        doc.setDocTypeId(rs.getInt("doctype_id"));
        doc.setHolderName(rs.getString("holder_name"));

        int holderId = rs.getInt("holder_id");

        if (rs.wasNull()) {
            doc.setHolderId(null);
        } else {
            doc.setHolderId(holderId);
        }

        doc.setIssueDate(rs.getDate("issue_date"));
        doc.setIssuerId(rs.getInt("issuer_id"));
        doc.setFileHash(rs.getString("file_hash"));
        doc.setQrCodePath(rs.getString("qr_code_path"));
        doc.setFilePath(rs.getString("file_path"));
        doc.setStatus(rs.getString("status"));
        doc.setCreatedAt(rs.getTimestamp("created_at"));

        // Optional field for joined queries
        try {
            doc.setDocTypeName(rs.getString("type_name"));
        } catch (SQLException ignored) {
            // type_name is not included in every query
        }

        return doc;
    }

    // Create a new document record
    public boolean createDocument(Document doc) {

        String sql = "INSERT INTO document " +
                "(docid, doctype_id, holder_name, holder_id, issue_date, " +
                "issuer_id, file_hash, qr_code_path, file_path, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, doc.getDocId());
            ps.setInt(2, doc.getDocTypeId());
            ps.setString(3, doc.getHolderName());

            if (doc.getHolderId() != null) {
                ps.setInt(4, doc.getHolderId());
            } else {
                ps.setNull(4, Types.INTEGER);
            }

            ps.setDate(5, doc.getIssueDate());
            ps.setInt(6, doc.getIssuerId());
            ps.setString(7, doc.getFileHash());
            ps.setString(8, doc.getQrCodePath());
            ps.setString(9, doc.getFilePath());
            ps.setString(10, doc.getStatus());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Find a document by its unique ID
    public Document getDocumentById(String docId) {

        String sql = "SELECT d.*, dt.type_name FROM document d " +
                "JOIN document_type dt ON d.doctype_id = dt.typeid " +
                "WHERE d.docid = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, docId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToDocument(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Get documents registered by an issuer
    public List<Document> getDocumentsByIssuer(int issuerId) {

        List<Document> docs = new ArrayList<>();

        String sql = "SELECT d.*, dt.type_name FROM document d " +
                "JOIN document_type dt ON d.doctype_id = dt.typeid " +
                "WHERE d.issuer_id = ? ORDER BY d.created_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, issuerId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    docs.add(mapResultSetToDocument(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return docs;
    }

    // Get documents associated with a holder
    public List<Document> getDocumentsByHolder(int holderId) {

        List<Document> docs = new ArrayList<>();

        String sql = "SELECT d.*, dt.type_name FROM document d " +
                "JOIN document_type dt ON d.doctype_id = dt.typeid " +
                "WHERE d.holder_id = ? ORDER BY d.created_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, holderId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    docs.add(mapResultSetToDocument(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return docs;
    }

    // Get all documents
    public List<Document> getAllDocuments() {

        List<Document> docs = new ArrayList<>();

        String sql = "SELECT d.*, dt.type_name FROM document d " +
                "JOIN document_type dt ON d.doctype_id = dt.typeid " +
                "ORDER BY d.created_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                docs.add(mapResultSetToDocument(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return docs;
    }

    // Update document status
    public boolean updateStatus(String docId, String newStatus) {

        String sql = "UPDATE document SET status = ? WHERE docid = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, newStatus);
            ps.setString(2, docId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
}
