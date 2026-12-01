package com.plantcare.service;

import com.plantcare.db.ActivityDao;
import com.plantcare.db.UserDao;
import com.plantcare.model.User;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.sql.SQLException;
import java.util.Base64;
import java.util.regex.Pattern;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class AuthService {

    private static final int ITERATIONS = 65536;
    private static final int KEY_LENGTH = 256;
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final UserDao userDao;
    private final ActivityDao activityDao;
    private User currentUser;

    public AuthService() {
        this.userDao = new UserDao();
        this.activityDao = new ActivityDao();
    }

    public synchronized User getCurrentUser() {
        return currentUser;
    }

    public synchronized boolean isLoggedIn() {
        return currentUser != null;
    }

    public synchronized void logout() {
        if (currentUser != null) {
            activityDao.log(currentUser.getId(), "LOGOUT", "User logged out successfully.");
            currentUser = null;
        }
    }

    /**
     * Registers a new user with PBKDF2 salted password hash.
     */
    public synchronized User register(String fullName, String email, String password, String confirmPassword) throws IllegalArgumentException, SQLException {
        if (fullName == null || fullName.trim().length() < 2) {
            throw new IllegalArgumentException("Please enter a valid full name (minimum 2 characters).");
        }
        if (email == null || !EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new IllegalArgumentException("Please enter a valid email address (e.g., user@example.com).");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters long.");
        }
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Password and confirmation password do not match.");
        }
        if (userDao.emailExists(email)) {
            throw new IllegalArgumentException("An account with this email address already exists. Please login instead.");
        }

        String salt = generateSalt();
        String hash = hashPassword(password, salt);

        User newUser = userDao.createUser(fullName.trim(), email.trim(), hash, salt);
        if (newUser != null) {
            this.currentUser = newUser;
            activityDao.log(newUser.getId(), "REGISTER", "Account created successfully for " + newUser.getFullName());
        }
        return newUser;
    }

    /**
     * Authenticates user credentials.
     */
    public synchronized User login(String email, String password) throws IllegalArgumentException {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter your email address.");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Please enter your password.");
        }

        User user = userDao.findByEmail(email.trim());
        if (user == null) {
            throw new IllegalArgumentException("Invalid email or password. Please check your credentials.");
        }

        String calculatedHash = hashPassword(password, user.getSalt());
        if (!calculatedHash.equals(user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password. Please check your credentials.");
        }

        this.currentUser = user;
        activityDao.log(user.getId(), "LOGIN", "User logged in to PlantCare dashboard.");
        return user;
    }

    private String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    private String hashPassword(String password, String salt) {
        try {
            byte[] saltBytes = Base64.getDecoder().decode(salt);
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), saltBytes, ITERATIONS, KEY_LENGTH);
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] hash = factory.generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException("Error hashing password with PBKDF2", e);
        }
    }
}
