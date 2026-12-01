package com.plantcare;

import com.plantcare.config.Theme;
import com.plantcare.db.DatabaseManager;
import com.plantcare.db.UserDao;
import com.plantcare.service.AuthService;
import com.plantcare.ui.MainFrame;
import javax.swing.SwingUtilities;

/**
 * PlantCare — Cute, Smart & Professional Plant Care Application.
 * Main Application Entry Point.
 */
public class Main {

    public static void main(String[] args) {
        // 1. Initialize SQLite Database Schema
        DatabaseManager.initializeDatabase();

        // 2. Pre-seed default demo account if no users exist
        seedDefaultAccountIfNeeded();

        // 3. Launch UI on Swing Event Dispatch Thread with Botanical Theme
        SwingUtilities.invokeLater(() -> {
            try {
                System.out.println("Applying botanical theme...");
                Theme.applyTheme();
                System.out.println("Constructing PlantCare MainFrame...");
                MainFrame frame = new MainFrame();
                System.out.println("Showing PlantCare window on screen...");
                frame.setVisible(true);
                System.out.println("SUCCESS: PlantCare GUI window is now visible and active!");
            } catch (Throwable t) {
                System.err.println("FATAL ERROR launching GUI:");
                t.printStackTrace();
            }
        });
    }

    private static void seedDefaultAccountIfNeeded() {
        try {
            UserDao userDao = new UserDao();
            if (!userDao.emailExists("tarooba@plantcare.local")) {
                AuthService authService = new AuthService();
                authService.register(
                    "Tarooba",
                    "tarooba@plantcare.local",
                    "plant123",
                    "plant123"
                );
                System.out.println("Default demo account 'Tarooba' initialized for instant evaluation.");
            }
        } catch (Exception e) {
            // Non-critical, user can register their own account
            System.out.println("Account seed check completed: " + e.getMessage());
        }
    }
}
