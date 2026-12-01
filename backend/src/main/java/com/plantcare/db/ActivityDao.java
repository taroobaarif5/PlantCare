package com.plantcare.db;

import com.plantcare.model.ActivityLog;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ActivityDao {

    public void log(int userId, String activityType, String description) {
        String sql = "INSERT INTO activity_logs (user_id, activity_type, description) VALUES (?, ?, ?);";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, activityType);
            stmt.setString(3, description);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<ActivityLog> getRecentActivities(int userId, int limit) {
        String sql = "SELECT id, user_id, activity_type, description, timestamp " +
                     "FROM activity_logs WHERE user_id = ? ORDER BY timestamp DESC, id DESC LIMIT ?;";
        List<ActivityLog> list = new ArrayList<>();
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

    public List<ActivityLog> getAllActivities(int userId) {
        return searchActivities(userId, null, null);
    }

    public List<ActivityLog> searchActivities(int userId, String query, String typeFilter) {
        StringBuilder sql = new StringBuilder(
            "SELECT id, user_id, activity_type, description, timestamp FROM activity_logs WHERE user_id = ? "
        );
        List<Object> params = new ArrayList<>();
        params.add(userId);

        if (typeFilter != null && !typeFilter.trim().isEmpty() && !typeFilter.equalsIgnoreCase("ALL")) {
            sql.append("AND activity_type = ? ");
            params.add(typeFilter.trim());
        }

        if (query != null && !query.trim().isEmpty()) {
            sql.append("AND (description LIKE ? OR activity_type LIKE ?) ");
            String q = "%" + query.trim() + "%";
            params.add(q);
            params.add(q);
        }

        sql.append("ORDER BY timestamp DESC, id DESC;");

        List<ActivityLog> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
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

    public int countActivities(int userId) {
        String sql = "SELECT COUNT(*) FROM activity_logs WHERE user_id = ?;";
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

    private ActivityLog mapRow(ResultSet rs) throws SQLException {
        return new ActivityLog(
            rs.getInt("id"),
            rs.getInt("user_id"),
            rs.getString("activity_type"),
            rs.getString("description"),
            rs.getTimestamp("timestamp")
        );
    }
}
