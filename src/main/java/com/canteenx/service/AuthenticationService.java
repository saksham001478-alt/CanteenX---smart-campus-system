package com.canteenx.service;

import com.canteenx.dao.UserDAO;
import com.canteenx.exceptions.InvalidLoginException;
import com.canteenx.model.Student;
import com.canteenx.model.User;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;

public class AuthenticationService {

    private final UserDAO userDAO = new UserDAO();

    public Student registerStudent(String studentId, String name, String email, String password, String phone) throws Exception {
        // Validate inputs
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be empty.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be empty.");
        }
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException("Invalid email format.");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone number cannot be empty.");
        }

        // Check if email already exists
        if (userDAO.isEmailExists(email)) {
            throw new Exception("An account with this email already exists.");
        }

        // Hash the password
        String hashedPassword = hashPassword(password);

        // Create Student object and register
        Student student = new Student(studentId, name, email, hashedPassword, phone);
        boolean registered = userDAO.registerStudent(student);

        if (!registered) {
            throw new SQLException("Failed to register student. Please try again.");
        }

        return student;
    }

    public User login(String email, String password) throws InvalidLoginException {
        try {
            String hashedPassword = hashPassword(password);
            return userDAO.login(email, hashedPassword);
        } catch (SQLException e) {
            throw new InvalidLoginException("Login failed due to a system error: " + e.getMessage());
        }
    }

    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available.", e);
        }
    }
}
