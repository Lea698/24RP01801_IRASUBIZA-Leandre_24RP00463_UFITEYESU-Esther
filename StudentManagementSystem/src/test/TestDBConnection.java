package test;

import java.sql.*;

public class TestDBConnection {
    public static void main(String[] args) {
        System.out.println("=== Testing MariaDB Connection ===\n");
        
        // Test driver
        System.out.println("1. Testing JDBC Driver...");
        try {
            Class.forName("org.mariadb.jdbc.Driver");
            System.out.println("   ✓ MariaDB JDBC Driver loaded");
        } catch (ClassNotFoundException e) {
            System.err.println("   ✗ Driver not found: " + e.getMessage());
            return;
        }
        
        // Test connection
        String url = "jdbc:mysql://localhost:3306/student_management";
        String user = "root";
        String pass = "";
        
        System.out.println("\n2. Connecting to: " + url);
        
        try (Connection conn = DriverManager.getConnection(url, user, pass)) {
            System.out.println("   ✓ Connected!");
            
            // Simple query
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT 1");
            if (rs.next()) {
                System.out.println("   ✓ Database responding");
            }
            
            // Check table
            rs = stmt.executeQuery("SHOW TABLES LIKE 'students'");
            if (rs.next()) {
                System.out.println("   ✓ 'students' table exists");
            } else {
                System.out.println("   ✗ 'students' table missing");
            }
            
        } catch (SQLException e) {
            System.err.println("   ✗ Connection failed: " + e.getMessage());
        }
    }
}