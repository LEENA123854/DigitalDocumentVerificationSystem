package com.digitalverification.dao;

import com.digitalverification.model.Verification;
import com.digitalverification.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class VerificationDAO {

    private Verification mapResultSetToVerification(ResultSet rs) throws SQLException {
        Verification v = new Verification();
        v.setVId(rs.getInt("vid"));
        v.setDocId(rs.getString("docid"));
        v.setVerifierName(rs.getString("verifier_name"));
        v.setVerifierEmail(rs.getString("verifier_email"));
        v.setVDate(rs.getTimestamp("vdate"));
        v.setResult(rs.getString("result"));
        return v;
    }

    public boolean addVerificationRecord(Verification verif) {
        String sql = "INSERT INTO verification (docid, verifier_name, verifier_email, result) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, verif.getDocId());
            ps.setString(2, verif.getVerifierName());
            ps.setString(3, verif.getVerifierEmail());
            ps.setString(4, verif.getResult());

            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        verif.setVId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Verification> getVerificationsByDocId(String docId) {
        List<Verification> list = new ArrayList<>();
        String sql = "SELECT * FROM verification WHERE docid = ? ORDER BY vdate DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, docId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToVerification(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public int getVerificationCountByDocId(String docId) {
        String sql = "SELECT COUNT(*) FROM verification WHERE docid = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, docId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}