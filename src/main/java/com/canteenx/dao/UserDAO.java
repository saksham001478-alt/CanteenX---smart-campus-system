package com.canteenx.dao;

import com.canteenx.database.DBConnection;
import com.canteenx.exceptions.InvalidLoginException;
import com.canteenx.model.Admin;
import com.canteenx.model.Student;
import com.canteenx.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    public boolean registerStudent(Student student) throws SQLException {
        String sql = "INSERT INTO users (student_id, name, email, password, phone, role) VALUES (?, ?, ?, ?, ?, 'STUDENT')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, student.getStudentId());
            stmt.setString(2, student.getName());
            stmt.setString(3, student.getEmail());
            stmt.setString(4, student.getPassword());
            stmt.setString(5, student.getPhone());
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    public User login(String email, String hashedPassword) throws InvalidLoginException, SQLException {
        String sql = "SELECT * FROM users WHERE email = ? AND password = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            stmt.setString(2, hashedPassword);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    String userEmail = rs.getString("email");
                    String password = rs.getString("password");
                    String phone = rs.getString("phone");
                    String role = rs.getString("role");

                    if ("STUDENT".equalsIgnoreCase(role)) {
                        String studentId = rs.getString("student_id");
                        return new Student(id, studentId, name, userEmail, password, phone);
                    } else if ("ADMIN".equalsIgnoreCase(role)) {
                        return new Admin(id, name, userEmail, password, phone);
                    }
                }
                throw new InvalidLoginException("Invalid email or password. Please try again.");
            }
        }
    }

    public boolean isEmailExists(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
                return false;
            }
        }
    }
}
