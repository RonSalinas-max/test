package reservationtest;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object for Reservation operations
 */
public class ReservationDao {
    
    private static final Logger logger = Logger.getLogger(ReservationDao.class.getName());
    
    /**
     * Creates a new reservation in the database
     */
    public boolean createReservation(Reservation reservation) {
    String sql = "INSERT INTO reservations (full_name, year_section, facility, " +
                 "reservation_date, reservation_time, end_time, appeal, user_type, status, username) " +
                 "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    // ... update PreparedStatement to setTime(6, Time.valueOf(reservation.getEndTime())) ...
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            User currentUser = SessionManager.getInstance().getCurrentUser();
            
            pstmt.setString(1, reservation.getFullName());
            pstmt.setString(2, reservation.getYearSection());
            pstmt.setString(3, reservation.getFacility());
            pstmt.setDate(4, Date.valueOf(reservation.getDate()));
            pstmt.setTime(5, Time.valueOf(reservation.getTime()));    
            pstmt.setTime(6, Time.valueOf(reservation.getEndTime()));
            pstmt.setString(7, reservation.getAppeal());
            pstmt.setString(8, reservation.getUserType());
            pstmt.setString(9, "Pending");
            pstmt.setString(10, currentUser.getUsername());
            
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException ex) {
            logger.log(Level.SEVERE, "Error creating reservation", ex);
            return false;
        }
    }
    
    /**
     * Retrieves all reservations from the database
     */
    public List<Reservation> getAllReservations() {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservations ORDER BY reservation_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Reservation r = mapResultSetToReservation(rs);
                reservations.add(r);
            }
            
        } catch (SQLException ex) {
            logger.log(Level.SEVERE, "Error retrieving reservations", ex);
        }
        
        return reservations;
    }
    
    /**
     * Retrieves pending reservations for admin approval
     */
    public List<Reservation> getPendingReservations() {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservations WHERE status = 'Pending' ORDER BY reservation_date ASC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Reservation r = mapResultSetToReservation(rs);
                reservations.add(r);
            }
            
        } catch (SQLException ex) {
            logger.log(Level.SEVERE, "Error retrieving pending reservations", ex);
        }
        
        return reservations;
    }
    
    /**
     * Retrieves approved reservations
     */
    public List<Reservation> getApprovedReservations() {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservations WHERE status = 'Approved' ORDER BY reservation_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Reservation r = mapResultSetToReservation(rs);
                reservations.add(r);
            }
            
        } catch (SQLException ex) {
            logger.log(Level.SEVERE, "Error retrieving approved reservations", ex);
        }
        
        return reservations;
    }
    
    /**
     * Retrieves reservations by user type
     */
    public List<Reservation> getReservationsByUserType(String userType) {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservations WHERE user_type = ? ORDER BY reservation_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, userType);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Reservation r = mapResultSetToReservation(rs);
                    reservations.add(r);
                }
            }
            
        } catch (SQLException ex) {
            logger.log(Level.SEVERE, "Error retrieving reservations by user type", ex);
        }
        
        return reservations;
    }
    
    /**
     * Checks if a facility is available at a specific date and time
     */
   public boolean isFacilityAvailable(String facility, LocalDate date, LocalTime newStart, LocalTime newEnd) {

    String sql = "SELECT COUNT(*) FROM reservations WHERE facility = ? " +
                 "AND reservation_date = ? AND status = 'Approved' " +
                 "AND (? < end_time AND ? > reservation_time)";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {

        pstmt.setString(1, facility);
        pstmt.setDate(2, Date.valueOf(date));
        pstmt.setTime(3, Time.valueOf(newStart));
        pstmt.setTime(4, Time.valueOf(newEnd));

        ResultSet rs = pstmt.executeQuery();
        if (rs.next()) {
            return rs.getInt(1) == 0;
        }

    } catch (SQLException ex) {
        logger.log(Level.SEVERE, "Availability check failed", ex);
    }

    return false;
}

   public void rejectConflictingPending(Reservation approvedReservation) {

    String sql = "UPDATE reservations SET status = 'Rejected' " +
                 "WHERE facility = ? AND reservation_date = ? " +
                 "AND reservation_time = ? AND end_time = ? " +
                 "AND status = 'Pending' AND id != ?";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {

        pstmt.setString(1, approvedReservation.getFacility());
        pstmt.setDate(2, Date.valueOf(approvedReservation.getDate()));
        pstmt.setTime(3, Time.valueOf(approvedReservation.getTime()));
        pstmt.setTime(4, Time.valueOf(approvedReservation.getEndTime()));
        pstmt.setInt(5, approvedReservation.getId());

        pstmt.executeUpdate();

    } catch (SQLException ex) {
        logger.log(Level.SEVERE, "Error rejecting conflicts", ex);
    }
}

    
    /**
     * Updates reservation status (Approved/Rejected)
     */
    public boolean updateReservationStatus(int reservationId, String status) {
        String sql = "UPDATE reservations SET status = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            pstmt.setInt(2, reservationId);
            
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException ex) {
            logger.log(Level.SEVERE, "Error updating reservation status", ex);
            return false;
        }
    }
    
    /**
     * Deletes a reservation
     */
    public boolean deleteReservation(int reservationId) {
        String sql = "DELETE FROM reservations WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, reservationId);
            
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException ex) {
            logger.log(Level.SEVERE, "Error deleting reservation", ex);
            return false;
        }
    }
    
   public List<Reservation> getReservationsByUsername(String username) {
    List<Reservation> reservations = new ArrayList<>();
    String sql = "SELECT * FROM reservations WHERE username = ? ORDER BY reservation_date DESC";
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        
        pstmt.setString(1, username);
        ResultSet rs = pstmt.executeQuery();
        
        while (rs.next()) {
            reservations.add(mapResultSetToReservation(rs));
        }
    } catch (SQLException ex) {
        logger.log(Level.SEVERE, "Error retrieving user reservations", ex);
    }
    return reservations;
}
    
    private Reservation mapResultSetToReservation(ResultSet rs) throws SQLException {
    Reservation r = new Reservation();
    r.setId(rs.getInt("id"));
    r.setFullName(rs.getString("full_name"));
    r.setYearSection(rs.getString("year_section"));
    r.setFacility(rs.getString("facility"));
    r.setDate(rs.getDate("reservation_date").toLocalDate());
    r.setTime(rs.getTime("reservation_time").toLocalTime());
    r.setEndTime(rs.getTime("end_time").toLocalTime()); 
    r.setAppeal(rs.getString("appeal"));
    r.setUserType(rs.getString("user_type"));
    r.setStatus(rs.getString("status"));
    return r;
}
}
