package model;

public class DatabaseConfig {
    // SQLite database configuration
    private String url = "jdbc:sqlite:student_management.db";
    
    public String getUrl() {
        return url;
    }
    
    public String getUsername() {
        return ""; // SQLite doesn't need username
    }
    
    public String getPassword() {
        return ""; // SQLite doesn't need password
    }
}