
package com.digitalverification.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
            System.getenv().getOrDefault(
                    "DOCVERIFY_DB_URL",
                    "jdbc:mysql://localhost:3307/digital_doc_verification_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
            );

    private static final String USER =
            System.getenv().getOrDefault("DOCVERIFY_DB_USER", "root");

    private static final String PASSWORD =
            System.getenv("DOCVERIFY_DB_PASSWORD");

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(
                    "MySQL JDBC Driver missing! Check pom.xml."
            );
        }
    }

    public static Connection getConnection() throws SQLException {

        if (PASSWORD == null || PASSWORD.isBlank()) {
            throw new SQLException(
                    "Database password is missing. Set DOCVERIFY_DB_PASSWORD environment variable."
            );
        }

        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
