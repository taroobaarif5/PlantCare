package com.plantcare.db;

import com.plantcare.model.GrowthRecord;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class GrowthDao {

    public GrowthRecord addGrowthRecord(GrowthRecord record) throws SQLException {
        String sql = "INSERT INTO growth_records (user_id, plant_id, height_cm, notes, health_status) SELECT ?, ?, ?, ?, ? WHERE EXISTS (SELECT 1 FROM plants WHERE id = ? AND user_id = ?);";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, record.getUserId());
            stmt.setInt(2, record.getPlantId());
            stmt.setDouble(3, record.getHeightCm());
            stmt.setString(4, record.getNotes() != null ? record.getNotes().trim() : "");
            stmt.setString(5, record.getHealthStatus() != null ? record.getHealthStatus().trim() : "Healthy");

            stmt.setInt(6, record.getPlantId());
            stmt.setInt(7, record.getUserId());
            int affected = stmt.executeUpdate();
            if (affected == 0) {
                throw new SQLException("Adding growth record failed, no rows affected.");
            }
            try (ResultSet gk = stmt.getGeneratedKeys()) {
                if (gk.next()) {
                    record.setId(gk.getInt(1));
                }
            }
        }
        return record;
    }

    public List<GrowthRecord> getGrowthRecordsForPlant(int plantId, int userId) {
        String sql = """
            SELECT g.id, g.user_id, g.plant_id, p.plant_name, g.height_cm, g.notes, g.health_status, g.recorded_at
            FROM growth_records g
            JOIN plants p ON g.plant_id = p.id AND g.user_id = p.user_id
            WHERE g.plant_id = ? AND g.user_id = ?
            ORDER BY g.recorded_at ASC;
        """;
        List<GrowthRecord> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, plantId);
            stmt.setInt(2, userId);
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

    public List<GrowthRecord> getAllGrowthRecordsForUser(int userId) {
        String sql = """
            SELECT g.id, g.user_id, g.plant_id, p.plant_name, g.height_cm, g.notes, g.health_status, g.recorded_at
            FROM growth_records g
            JOIN plants p ON g.plant_id = p.id AND g.user_id = p.user_id
            WHERE g.user_id = ?
            ORDER BY g.recorded_at DESC;
        """;
        List<GrowthRecord> list = new ArrayList<>();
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

    public int countGrowthRecords(int userId) {
        String sql = "SELECT COUNT(*) FROM growth_records WHERE user_id = ?;";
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

    public boolean deleteGrowthRecord(int recordId, int userId) {
        String sql = "DELETE FROM growth_records WHERE id = ? AND user_id = ?;";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, recordId);
            stmt.setInt(2, userId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private GrowthRecord mapRow(ResultSet rs) throws SQLException {
        return new GrowthRecord(
            rs.getInt("id"),
            rs.getInt("user_id"),
            rs.getInt("plant_id"),
            rs.getString("plant_name"),
            rs.getDouble("height_cm"),
            rs.getString("notes"),
            rs.getString("health_status"),
            rs.getTimestamp("recorded_at")
        );
    }
}
