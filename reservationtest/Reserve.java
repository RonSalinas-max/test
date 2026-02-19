/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package reservationtest;

import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

/**
 * Main entry point for the Facility Reservation System
 * 
 * @author Admin
 */
public class Reserve {
    
    private static final Logger logger = Logger.getLogger(Reserve.class.getName());

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        
        // Set Nimbus Look and Feel
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException | InstantiationException | 
                 IllegalAccessException | UnsupportedLookAndFeelException ex) {
            logger.log(Level.SEVERE, "Failed to set Look and Feel", ex);
        }
        
        // Test database connection on startup
        if (!testDatabaseConnection()) {
            javax.swing.JOptionPane.showMessageDialog(null, 
                "Cannot connect to database!\nPlease check your database settings.", 
                "Database Error", 
                javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Launch the Welcome/Login screen
        java.awt.EventQueue.invokeLater(() -> {
            new Welcome().setVisible(true);
        });
    }
    
    /**
     * Tests if database connection is working
     */
    private static boolean testDatabaseConnection() {
        try {
            java.sql.Connection conn = DatabaseConnection.getConnection();
            if (conn != null && !conn.isClosed()) {
                logger.log(Level.INFO, "Database connection successful!");
                return true;
            }
        } catch (java.sql.SQLException ex) {
            logger.log(Level.SEVERE, "Database connection failed", ex);
        }
        return false;
    }
}
