/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package reservationtest;

import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object for User operations
 */
public class UserAccess {
    
    private static final Logger logger = Logger.getLogger(UserAccess.class.getName());
    
    /**
     * Authenticates a user
     */
    public User authenticate(String username, String password, String userType) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ? AND user_type = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            pstmt.setString(2, password); 
            pstmt.setString(3, userType);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setId(rs.getInt("id"));
                    user.setUsername(rs.getString("username"));
                    user.setUserType(rs.getString("user_type"));
                    return user;
                }
            }
            
        } catch (SQLException ex) {
            logger.log(Level.SEVERE, "Error authenticating user", ex);
        }
        
        return null;
    }
    
    /**
     * Registers a new user
     */
    public boolean registerUser(User user) {
       String sql = "INSERT INTO users (username, password, user_type) VALUES (?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword());
            pstmt.setString(3, user.getUserType());
            
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException ex) {
            logger.log(Level.SEVERE, "Error registering user", ex);
            return false;
        }
    }
    
    /**
     * Checks if username already exists
     */
    public boolean usernameExists(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
            
        } catch (SQLException ex) {
            logger.log(Level.SEVERE, "Error checking username", ex);
        }
        
        return false;
    }
}
