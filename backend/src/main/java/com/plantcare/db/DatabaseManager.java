package com.plantcare.db;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages SQLite database connection and schema lifecycle.
 */
public class DatabaseManager {

    private static String resolveDatabasePath() {
        String configured = System.getenv("PLANTCARE_DB_PATH");
        if (configured != null && !configured.isBlank()) {
            File file = new File(configured).getAbsoluteFile();
            File parent = file.getParentFile();
            if (parent != null && !parent.isDirectory() && !parent.mkdirs()) {
                throw new IllegalStateException("Cannot create database directory: " + parent);
            }
            return file.getPath();
        }
        File local = new File("plantcare.db");
        if (local.exists()) {
            return local.getAbsolutePath();
        }
        File inBackend = new File("backend", "plantcare.db");
        if (inBackend.exists()) {
            return inBackend.getAbsolutePath();
        }
        File backendDir = new File("backend");
        if (backendDir.isDirectory()) {
            return new File(backendDir, "plantcare.db").getAbsolutePath();
        }
        return local.getAbsolutePath();
    }

    private static final String DB_FILE = resolveDatabasePath();
    private static final String DB_URL = "jdbc:sqlite:" + DB_FILE;

    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("CRITICAL: SQLite JDBC Driver not found on classpath!");
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(DB_URL);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    /**
     * Initializes all database tables and indexes automatically.
     */
    public static void initializeDatabase() {
        String createUsersTable = """
            CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                full_name TEXT NOT NULL,
                email TEXT UNIQUE NOT NULL COLLATE NOCASE,
                password_hash TEXT NOT NULL,
                salt TEXT NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            );
        """;

        String createPlantsTable = """
            CREATE TABLE IF NOT EXISTS plants (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                plant_name TEXT NOT NULL,
                scientific_name TEXT,
                species_id TEXT NOT NULL,
                notes TEXT,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
            );
        """;

        String createScansTable = """
            CREATE TABLE IF NOT EXISTS scan_history (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                plant_species TEXT NOT NULL,
                image_path TEXT,
                problem_en TEXT NOT NULL,
                problem_ur TEXT NOT NULL,
                diagnosis_en TEXT NOT NULL,
                diagnosis_ur TEXT NOT NULL,
                causes_en TEXT,
                causes_ur TEXT,
                remedy_en TEXT NOT NULL,
                remedy_ur TEXT NOT NULL,
                prevention_en TEXT,
                prevention_ur TEXT,
                scanned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
            );
        """;

        String createActivitiesTable = """
            CREATE TABLE IF NOT EXISTS activity_logs (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                activity_type TEXT NOT NULL,
                description TEXT NOT NULL,
                timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
            );
        """;

        String createGrowthTable = """
            CREATE TABLE IF NOT EXISTS growth_records (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                plant_id INTEGER NOT NULL,
                height_cm REAL NOT NULL,
                notes TEXT,
                health_status TEXT,
                recorded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
                FOREIGN KEY (plant_id) REFERENCES plants(id) ON DELETE CASCADE
            );
        """;

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(createUsersTable);
            stmt.execute(createPlantsTable);
            stmt.execute(createScansTable);
            stmt.execute(createActivitiesTable);
            stmt.execute(createGrowthTable);

            // Indexes for fast querying and isolation
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_plants_user ON plants(user_id);");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_scans_user ON scan_history(user_id);");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_activity_user ON activity_logs(user_id);");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_growth_plant ON growth_records(plant_id);");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_growth_user ON growth_records(user_id);");

            System.out.println("SQLite database initialized successfully at: " + new File(DB_FILE).getAbsolutePath());
        } catch (SQLException e) {
            System.err.println("Database initialization error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
