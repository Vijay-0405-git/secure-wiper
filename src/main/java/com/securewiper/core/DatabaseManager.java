package com.securewiper.core;

import java.sql.*;
import java.util.Map;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:securewiper.db";

    public DatabaseManager() {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS certificates (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "fileName TEXT," +
                    "wipedAt TEXT," +
                    "signature TEXT)");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void saveCertificate(Map<String, Object> cert) {
        String sql = "INSERT INTO certificates(fileName, wipedAt, signature) VALUES(?,?,?)";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, cert.get("fileName").toString());
            pstmt.setString(2, cert.get("wipedAt").toString());
            pstmt.setString(3, cert.get("signature").toString());
            pstmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
