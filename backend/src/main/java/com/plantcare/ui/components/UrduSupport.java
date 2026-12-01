package com.plantcare.ui.components;

import com.plantcare.config.Theme;
import java.awt.ComponentOrientation;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTextArea;

/**
 * Utility to optimize Urdu script rendering in Java Swing.
 */
public class UrduSupport {

    private static Font urduFontRegular;
    private static Font urduFontBold;

    static {
        // Detect best installed font supporting Urdu
        Set<String> installedFonts = new HashSet<>(
            Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames())
        );

        String preferredFamily = "Segoe UI";
        if (installedFonts.contains("Noto Nastaliq Urdu")) {
            preferredFamily = "Noto Nastaliq Urdu";
        } else if (installedFonts.contains("Urdu Typesetting")) {
            preferredFamily = "Urdu Typesetting";
        } else if (installedFonts.contains("Tahoma")) {
            preferredFamily = "Tahoma";
        } else if (installedFonts.contains("Arial")) {
            preferredFamily = "Arial";
        }

        urduFontRegular = new Font(preferredFamily, Font.PLAIN, 14);
        urduFontBold = new Font(preferredFamily, Font.BOLD, 15);
    }

    public static Font getUrduFont(boolean bold, int size) {
        return (bold ? urduFontBold : urduFontRegular).deriveFont((float) size);
    }

    public static JLabel createUrduLabel(String text, boolean bold, int size) {
        JLabel label = new JLabel(text);
        label.setFont(getUrduFont(bold, size));
        label.setForeground(Theme.TEXT_DARK);
        label.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        label.setHorizontalAlignment(JLabel.RIGHT);
        return label;
    }

    public static JTextArea createUrduTextArea(String text, int size) {
        JTextArea area = new JTextArea(text);
        area.setFont(getUrduFont(false, size));
        area.setForeground(Theme.TEXT_DARK);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setOpaque(false);
        area.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        return area;
    }

    public static void applyUrdu(JComponent component) {
        component.setFont(urduFontRegular);
        component.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
    }
}
