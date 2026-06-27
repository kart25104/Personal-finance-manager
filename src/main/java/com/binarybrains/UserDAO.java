package com.binarybrains;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import org.mindrot.jbcrypt.BCrypt;

public class UserDAO {

    // Register new user (password is hashed before storing)
    public boolean registerUser(String username, String password, String email) {
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
        String query = "INSERT INTO users (username, password, email) VALUES (?, ?, ?)";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, username);
            ps.setString(2, hashedPassword);
            ps.setString(3, email);
            ps.executeUpdate();
            System.out.println("User registered!");
            return true;
        } catch (Exception e) {
            System.out.println("Register failed: " + e.getMessage());
            return false;
        }
    }

    // Login existing user - returns user_id if successful, -1 if not
    public int loginUser(String username, String password) {
        String query = "SELECT user_id, password FROM users WHERE username = ?";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String storedHash = rs.getString("password");
                if (BCrypt.checkpw(password, storedHash)) {
                    return rs.getInt("user_id");
                }
            }
            return -1;
        } catch (Exception e) {
            System.out.println("Login failed: " + e.getMessage());
            return -1;
        }
    }

    // Check if username + email match (identity verification before reset)
    public boolean verifyUserForReset(String username, String email) {
        String query = "SELECT user_id FROM users WHERE username = ? AND email = ?";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, username);
            ps.setString(2, email);
            ResultSet rs = ps.executeQuery();
            return rs.next(); // true if a matching user exists
        } catch (Exception e) {
            System.out.println("Verification failed: " + e.getMessage());
            return false;
        }
    }

    // Set a new password for a verified user
    public boolean resetPassword(String username, String email, String newPassword) {
        String hashedPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt());
        String query = "UPDATE users SET password = ? WHERE username = ? AND email = ?";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, hashedPassword);
            ps.setString(2, username);
            ps.setString(3, email);
            int rowsUpdated = ps.executeUpdate();
            return rowsUpdated > 0;
        } catch (Exception e) {
            System.out.println("Reset failed: " + e.getMessage());
            return false;
        }
    }
}