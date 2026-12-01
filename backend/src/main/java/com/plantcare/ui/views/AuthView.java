package com.plantcare.ui.views;

import com.plantcare.config.Theme;
import com.plantcare.model.User;
import com.plantcare.service.AuthService;
import com.plantcare.ui.components.BotanicalButton;
import com.plantcare.ui.components.BotanicalCard;
import com.plantcare.ui.components.BotanicalIcons;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * AuthView provides a cute, calming botanical interface
 * for creating an account and logging in.
 */
public class AuthView extends JPanel {

    private final AuthService authService;
    private final Consumer<User> onLoginSuccess;

    private boolean isLoginMode = true;

    // Components
    private final JPanel formCard;
    private final JLabel headerTitle;
    private final JLabel headerSubtitle;
    private final JLabel errorLabel;

    // Fields
    private final JTextField nameField;
    private final JTextField emailField;
    private final JPasswordField passwordField;
    private final JPasswordField confirmPasswordField;
    private final JPanel namePanel;
    private final JPanel confirmPasswordPanel;
    private final BotanicalButton actionButton;
    private final JButton switchModeButton;

    public AuthView(AuthService authService, Consumer<User> onLoginSuccess) {
        this.authService = authService;
        this.onLoginSuccess = onLoginSuccess;

        setLayout(new GridBagLayout());
        setBackground(Theme.CREAM_BG);

        // Main Container Card
        formCard = new BotanicalCard(new BorderLayout(0, 16), Theme.WARM_IVORY_CARD);
        formCard.setBorder(new EmptyBorder(32, 40, 32, 40));
        formCard.setPreferredSize(new Dimension(460, 560));

        // 1. Header with botanical leaf icon
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);

        JLabel iconLabel = new JLabel(BotanicalIcons.createLeafIcon(44, Theme.FOREST_GREEN));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerTitle = new JLabel("Welcome to PlantCare");
        headerTitle.setFont(Theme.FONT_TITLE);
        headerTitle.setForeground(Theme.FOREST_GREEN);
        headerTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerSubtitle = new JLabel("Your botanical companion for flourishing greenery");
        headerSubtitle.setFont(Theme.FONT_SMALL);
        headerSubtitle.setForeground(Theme.TEXT_MUTED);
        headerSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(iconLabel);
        headerPanel.add(Box.createVerticalStrut(8));
        headerPanel.add(headerTitle);
        headerPanel.add(Box.createVerticalStrut(4));
        headerPanel.add(headerSubtitle);
        formCard.add(headerPanel, BorderLayout.NORTH);

        // 2. Form Inputs
        JPanel fieldsPanel = new JPanel();
        fieldsPanel.setLayout(new BoxLayout(fieldsPanel, BoxLayout.Y_AXIS));
        fieldsPanel.setOpaque(false);

        // Error message banner
        errorLabel = new JLabel(" ");
        errorLabel.setFont(Theme.FONT_SMALL_BOLD);
        errorLabel.setForeground(Theme.DANGER_ROSE);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        fieldsPanel.add(errorLabel);
        fieldsPanel.add(Box.createVerticalStrut(6));

        // Name Field (only in register mode)
        namePanel = createLabeledField("Full Name", nameField = new JTextField(20));
        fieldsPanel.add(namePanel);

        // Email Field
        JPanel emailPanel = createLabeledField("Email Address", emailField = new JTextField(20));
        fieldsPanel.add(emailPanel);

        // Password Field
        JPanel passwordPanel = createLabeledField("Password", passwordField = new JPasswordField(20));
        fieldsPanel.add(passwordPanel);

        // Confirm Password Field (only in register mode)
        confirmPasswordPanel = createLabeledField("Confirm Password", confirmPasswordField = new JPasswordField(20));
        fieldsPanel.add(confirmPasswordPanel);

        formCard.add(fieldsPanel, BorderLayout.CENTER);

        // 3. Footer Action Buttons
        JPanel footerPanel = new JPanel();
        footerPanel.setLayout(new BoxLayout(footerPanel, BoxLayout.Y_AXIS));
        footerPanel.setOpaque(false);

        actionButton = new BotanicalButton("Log In", BotanicalButton.Style.PRIMARY);
        actionButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        actionButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        actionButton.addActionListener(e -> handleAuthSubmit());

        switchModeButton = new JButton("Don't have an account? Create Account");
        switchModeButton.setFont(Theme.FONT_SMALL_BOLD);
        switchModeButton.setForeground(Theme.FOREST_GREEN);
        switchModeButton.setContentAreaFilled(false);
        switchModeButton.setBorderPainted(false);
        switchModeButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        switchModeButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        switchModeButton.addActionListener(e -> toggleAuthMode());

        footerPanel.add(actionButton);
        footerPanel.add(Box.createVerticalStrut(10));
        footerPanel.add(switchModeButton);

        formCard.add(footerPanel, BorderLayout.SOUTH);

        // Add Enter key listeners
        KeyAdapter enterSubmit = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    handleAuthSubmit();
                }
            }
        };
        nameField.addKeyListener(enterSubmit);
        emailField.addKeyListener(enterSubmit);
        passwordField.addKeyListener(enterSubmit);
        confirmPasswordField.addKeyListener(enterSubmit);

        add(formCard);

        // Start in login mode
        setLoginMode(true);
    }

    private JPanel createLabeledField(String labelText, JComponent field) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));

        JLabel label = new JLabel(labelText);
        label.setFont(Theme.FONT_BODY_BOLD);
        label.setForeground(Theme.TEXT_DARK);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setFont(Theme.FONT_BODY);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        panel.add(label);
        panel.add(Box.createVerticalStrut(4));
        panel.add(field);
        panel.add(Box.createVerticalStrut(8));
        return panel;
    }

    private void toggleAuthMode() {
        setLoginMode(!isLoginMode);
    }

    public void setLoginMode(boolean loginMode) {
        this.isLoginMode = loginMode;
        errorLabel.setText(" ");
        passwordField.setText("");
        confirmPasswordField.setText("");

        if (loginMode) {
            headerTitle.setText("Welcome to PlantCare");
            headerSubtitle.setText("Log in to access your personal botanical sanctuary");
            namePanel.setVisible(false);
            confirmPasswordPanel.setVisible(false);
            actionButton.setText("Log In");
            switchModeButton.setText("Don't have an account? Create Account");
            formCard.setPreferredSize(new Dimension(460, 480));
        } else {
            headerTitle.setText("Create PlantCare Account");
            headerSubtitle.setText("Join a calming world of smart, healthy plant care");
            namePanel.setVisible(true);
            confirmPasswordPanel.setVisible(true);
            actionButton.setText("Create Account");
            switchModeButton.setText("Already have an account? Log In");
            formCard.setPreferredSize(new Dimension(460, 580));
        }
        revalidate();
        repaint();
    }

    private void handleAuthSubmit() {
        errorLabel.setText(" ");
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (isLoginMode) {
            try {
                User user = authService.login(email, password);
                if (onLoginSuccess != null) {
                    onLoginSuccess.accept(user);
                }
            } catch (IllegalArgumentException ex) {
                errorLabel.setText("• " + ex.getMessage());
            } catch (Exception ex) {
                errorLabel.setText("• Error logging in: " + ex.getMessage());
            }
        } else {
            String fullName = nameField.getText().trim();
            String confirmPassword = new String(confirmPasswordField.getPassword());
            try {
                User user = authService.register(fullName, email, password, confirmPassword);
                if (onLoginSuccess != null) {
                    onLoginSuccess.accept(user);
                }
            } catch (IllegalArgumentException ex) {
                errorLabel.setText("• " + ex.getMessage());
            } catch (SQLException ex) {
                errorLabel.setText("• Database error during registration: " + ex.getMessage());
            } catch (Exception ex) {
                errorLabel.setText("• Registration error: " + ex.getMessage());
            }
        }
    }
}
