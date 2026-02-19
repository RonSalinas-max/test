
package reservationtest;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Model class representing a Reservation
 */
public class Reservation {
    
    private int id;
    private String fullName;
    private String yearSection;
    private String facility;
    private LocalDate date;
    private LocalTime time;
    private LocalTime endTime;
    private String appeal;
    private String userType;
    private String status;
    
    // Default constructor
    public Reservation() {}
    
    // Constructor with parameters
    public Reservation(String fullName, String yearSection, String facility, 
                       LocalDate date, LocalTime time, LocalTime endTime, String appeal, String userType) {
        this.fullName = fullName;
        this.yearSection = yearSection;
        this.facility = facility;
        this.date = date;
        this.time = time;
        this.endTime = endTime;
        this.appeal = appeal;
        this.userType = userType;
        this.status = "Pending";
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    
    public String getYearSection() { return yearSection; }
    public void setYearSection(String yearSection) { this.yearSection = yearSection; }
    
    public String getFacility() { return facility; }
    public void setFacility(String facility) { this.facility = facility; }
    
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    
    public LocalTime getTime() { return time; }
    public void setTime(LocalTime time) { this.time = time; }
    
    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }
    
    public String getAppeal() { return appeal; }
    public void setAppeal(String appeal) { this.appeal = appeal; }
    
    public String getUserType() { return userType; }
    public void setUserType(String userType) { this.userType = userType; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

