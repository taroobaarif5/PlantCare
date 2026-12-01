package com.plantcare.db;

import com.plantcare.model.Plant;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PlantDao {

    public Plant addPlant(Plant plant) throws SQLException {
        String sql = "INSERT INTO plants (user_id, plant_name, scientific_name, species_id, notes) VALUES (?, ?, ?, ?, ?);";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, plant.getUserId());
            stmt.setString(2, plant.getPlantName().trim());
            stmt.setString(3, plant.getScientificName() != null ? plant.getScientificName().trim() : "");
            stmt.setString(4, plant.getSpeciesId());
            stmt.setString(5, plant.getNotes() != null ? plant.getNotes().trim() : "");

            int affected = stmt.executeUpdate();
            if (affected == 0) {
                throw new SQLException("Adding plant failed, no rows affected.");
            }
            try (ResultSet gk = stmt.getGeneratedKeys()) {
                if (gk.next()) {
                    plant.setId(gk.getInt(1));
                }
            }
        }
        return plant;
    }

    public List<Plant> getPlantsForUser(int userId) {
        String sql = "SELECT * FROM plants WHERE user_id = ? ORDER BY plant_name ASC;";
        List<Plant> list = new ArrayList<>();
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

    public Plant getPlantById(int plantId, int userId) {
        String sql = "SELECT * FROM plants WHERE id = ? AND user_id = ?;";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, plantId);
            stmt.setInt(2, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public int countPlants(int userId) {
        String sql = "SELECT COUNT(*) FROM plants WHERE user_id = ?;";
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

    public boolean deletePlant(int plantId, int userId) {
        String sql = "DELETE FROM plants WHERE id = ? AND user_id = ?;";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, plantId);
            stmt.setInt(2, userId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Plant mapRow(ResultSet rs) throws SQLException {
        return new Plant(
            rs.getInt("id"),
            rs.getInt("user_id"),
            rs.getString("plant_name"),
            rs.getString("scientific_name"),
            rs.getString("species_id"),
            rs.getString("notes"),
            rs.getTimestamp("created_at")
        );
    }
}
