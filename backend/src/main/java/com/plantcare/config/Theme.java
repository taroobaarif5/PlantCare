package com.plantcare.config;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.io.InputStream;
import javax.swing.UIManager;

/**
 * PlantCare Cute Botanical Design System & Palette.
 * Designed for a soft, calming, modern, and professional botanical aesthetic.
 */
public final class Theme {

    private Theme() {}

    // --- Soft Botanical Color Palette ---
    public static final Color FOREST_GREEN_DARK  = new Color(0x1B, 0x3B, 0x24); // #1B3B24 Primary Dark
    public static final Color FOREST_GREEN       = new Color(0x2A, 0x54, 0x34); // #2A5434 Primary
    public static final Color SAGE_GREEN         = new Color(0x6B, 0x8F, 0x71); // #6B8F71 Secondary
    public static final Color SAGE_GREEN_LIGHT   = new Color(0x9E, 0xBF, 0xA2); // #9EBFA2
    public static final Color PASTEL_GREEN_BG    = new Color(0xE8, 0xF1, 0xE7); // #E8F1E7 Soft Background
    public static final Color PASTEL_GREEN_CARD  = new Color(0xF1, 0xF7, 0xF0); // #F1F7F0 Card tint

    public static final Color CREAM_BG           = new Color(0xFA, 0xF9, 0xF5); // #FAF9F5 Main App Canvas
    public static final Color WARM_IVORY_CARD    = new Color(0xFF, 0xFE, 0xFA); // #FFFEFA Card Surfaces
    public static final Color CARD_BORDER        = new Color(0xDD, 0xE6, 0xDC); // #DDE6DC Subtle Border

    public static final Color FLORAL_PINK        = new Color(0xE2, 0x7E, 0x78); // #E27E78 Accent button & highlights
    public static final Color FLORAL_PINK_LIGHT  = new Color(0xFC, 0xEA, 0xE8); // #FCEAE8 Soft pink badge
    public static final Color FLORAL_PINK_HOVER  = new Color(0xD2, 0x6E, 0x68); // #D26E68 Accent hover

    public static final Color TEXT_DARK          = new Color(0x1B, 0x31, 0x20); // #1B3120 High contrast dark green text
    public static final Color TEXT_MUTED         = new Color(0x56, 0x70, 0x5C); // #56705C Secondary labels
    public static final Color TEXT_LIGHT         = new Color(0x82, 0x98, 0x86); // #829886 Dim helper text

    public static final Color SUCCESS_GREEN      = new Color(0x3B, 0x7A, 0x48); // #3B7A48
    public static final Color WARNING_AMBER      = new Color(0xCC, 0x85, 0x28); // #CC8528
    public static final Color DANGER_ROSE        = new Color(0xD6, 0x4D, 0x4D); // #D64D4D

    // --- Typography ---
    public static final Font FONT_TITLE          = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE       = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_SECTION        = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY           = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD      = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL          = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_SMALL_BOLD     = new Font("Segoe UI", Font.BOLD, 11);

    // Urdu Typography (Segoe UI, Tahoma, and Arial have excellent Arabic/Urdu unicode support built-in on Windows)
    public static final Font FONT_URDU_TITLE     = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_URDU_BODY      = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_URDU_BOLD      = new Font("Segoe UI", Font.BOLD, 14);

    /**
     * Initializes global look-and-feel using FlatLaf if available,
     * configured with botanical sage and cream defaults.
     */
    public static void applyTheme() {
        try {
            // Configure FlatLaf Light properties before install
            UIManager.put("Button.arc", 16);
            UIManager.put("Component.arc", 14);
            UIManager.put("ProgressBar.arc", 12);
            UIManager.put("TextComponent.arc", 12);
            UIManager.put("ScrollBar.thumbArc", 10);
            UIManager.put("ScrollBar.width", 10);

            UIManager.put("Panel.background", CREAM_BG);
            UIManager.put("RootPane.background", CREAM_BG);
            UIManager.put("Label.foreground", TEXT_DARK);
            UIManager.put("Button.background", SAGE_GREEN);
            UIManager.put("Button.foreground", Color.WHITE);
            UIManager.put("Button.font", FONT_BODY_BOLD);

            // Attempt FlatLightLaf
            Class<?> clazz = Class.forName("com.formdev.flatlaf.FlatLightLaf");
            clazz.getMethod("setup").invoke(null);
        } catch (Exception e) {
            // Fallback to system Look & Feel gracefully
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
        }
    }
}
