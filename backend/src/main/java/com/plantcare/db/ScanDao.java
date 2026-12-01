package com.plantcare.db;

import com.plantcare.model.ScanRecord;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ScanDao {

    public ScanRecord saveScan(ScanRecord record) throws SQLException {
        String sql = """
            INSERT INTO scan_history (
                user_id, plant_species, image_path, problem_en, problem_ur,
                diagnosis_en, diagnosis_ur, causes_en, causes_ur,
                remedy_en, remedy_ur, prevention_en, prevention_ur
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);
        """;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, record.getUserId());
            stmt.setString(2, record.getPlantSpecies());
            stmt.setString(3, record.getImagePath());
            stmt.setString(4, record.getProblemEn());
            stmt.setString(5, record.getProblemUr());
            stmt.setString(6, record.getDiagnosisEn());
            stmt.setString(7, record.getDiagnosisUr());
            stmt.setString(8, record.getCausesEn());
            stmt.setString(9, record.getCausesUr());
            stmt.setString(10, record.getRemedyEn());
            stmt.setString(11, record.getRemedyUr());
            stmt.setString(12, record.getPreventionEn());
            stmt.setString(13, record.getPreventionUr());

            int affected = stmt.executeUpdate();
            if (affected == 0) {
                throw new SQLException("Saving scan failed, no rows affected.");
            }
            try (ResultSet gk = stmt.getGeneratedKeys()) {
                if (gk.next()) {
                    record.setId(gk.getInt(1));
                }
            }
        }
        return record;
    }

    public List<ScanRecord> getScansForUser(int userId) {
        String sql = "SELECT * FROM scan_history WHERE user_id = ? ORDER BY scanned_at DESC;";
        List<ScanRecord> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<ScanRecord> getRecentScans(int userId, int limit) {
        String sql = "SELECT * FROM scan_history WHERE user_id = ? ORDER BY scanned_at DESC LIMIT ?;";
        List<ScanRecord> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, limit);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public int countScans(int userId) {
        String sql = "SELECT COUNT(*) FROM scan_history WHERE user_id = ?;";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private ScanRecord mapRow(ResultSet rs) throws SQLException {
        return new ScanRecord(
            rs.getInt("id"),
            rs.getInt("user_id"),
            rs.getString("plant_species"),
            rs.getString("image_path"),
            rs.getString("problem_en"),
            rs.getString("problem_ur"),
            rs.getString("diagnosis_en"),
            rs.getString("diagnosis_ur"),
            rs.getString("causes_en"),
            rs.getString("causes_ur"),
            rs.getString("remedy_en"),
            rs.getString("remedy_ur"),
            rs.getString("prevention_en"),
            rs.getString("prevention_ur"),
            rs.getTimestamp("scanned_at")
        );
    }
}
