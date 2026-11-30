package com.digitalverification.dao;

import com.digitalverification.model.DocumentType;
import com.digitalverification.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DocumentTypeDAO {

    private DocumentType mapResultSetToDocumentType(ResultSet rs) throws SQLException {
        DocumentType dt = new DocumentType();
        dt.setTypeId(rs.getInt("typeid"));
        dt.setTypeName(rs.getString("type_name"));
        dt.setDescription(rs.getString("description"));
        dt.setActive(rs.getBoolean("is_active"));
        return dt;
    }

    public List<DocumentType> getAllDocumentTypes() {
        List<DocumentType> types = new ArrayList<>();
        String sql = "SELECT * FROM document_type ORDER BY type_name ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                types.add(mapResultSetToDocumentType(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return types;
    }

    public List<DocumentType> getActiveDocumentTypes() {
        List<DocumentType> types = new ArrayList<>();
        String sql = "SELECT * FROM document_type WHERE is_active = 1 ORDER BY type_name ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                types.add(mapResultSetToDocumentType(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return types;
    }

    public DocumentType getDocumentTypeById(int typeId) {
        String sql = "SELECT * FROM document_type WHERE typeid = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, typeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToDocumentType(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean addDocumentType(DocumentType docType) {
        String sql = "INSERT INTO document_type (type_name, description, is_active) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, docType.getTypeName());
            ps.setString(2, docType.getDescription());
            ps.setBoolean(3, docType.isActive());

            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        docType.setTypeId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateDocumentType(DocumentType docType) {
        String sql = "UPDATE document_type SET type_name = ?, description = ?, is_active = ? WHERE typeid = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, docType.getTypeName());
            ps.setString(2, docType.getDescription());
            ps.setBoolean(3, docType.isActive());
            ps.setInt(4, docType.getTypeId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}