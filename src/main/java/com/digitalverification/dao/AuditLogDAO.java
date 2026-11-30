 package com.digitalverification.dao;

import com.digitalverification.model.AuditLog;
import com.digitalverification.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class AuditLogDAO {

    private AuditLog mapResultSetToAuditLog(ResultSet rs)
            throws SQLException {

        AuditLog log = new AuditLog();
        log.setLogId(rs.getInt("logid"));
        log.setUserId(rs.getInt("userid"));
        log.setAction(rs.getString("action"));
        log.setDocId(rs.getString("docid"));
        log.setLogDate(rs.getTimestamp("logdate"));

        try {
            log.setUserName(rs.getString("user_name"));
            log.setUserEmail(rs.getString("user_email"));
        } catch (SQLException ignored) {
            // Optional user details may not be present.
        }

        return log;
    }

    public boolean logAction(int userId, String action, String docId) {

        String sql = "INSERT INTO audit_log (userid, action, docid) "
                + "VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, action);

            if (docId != null) {
                ps.setString(3, docId);
            } else {
                ps.setNull(3, Types.VARCHAR);
            }

            int rows = ps.executeUpdate();

            System.out.println("AUDIT INSERT ROWS: " + rows);

            return rows > 0;

        } catch (SQLException e) {
            System.err.println("AUDIT LOG INSERT FAILED!");
            e.printStackTrace();
        }

        return false;
    }

    public List<AuditLog> getAllAuditLogs() {

        List<AuditLog> logs = new ArrayList<>();

        String sql =
                "SELECT a.*, u.name AS user_name, "
                        + "u.email AS user_email "
                        + "FROM audit_log a "
                        + "JOIN `user` u ON a.userid = u.userid "
                        + "ORDER BY a.logdate DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                logs.add(mapResultSetToAuditLog(rs));
            }

        } catch (SQLException e) {
            System.err.println("FAILED TO FETCH AUDIT LOGS!");
            e.printStackTrace();
        }

        return logs;
    }
}
