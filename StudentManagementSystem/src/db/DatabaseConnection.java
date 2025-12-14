package db;

import model.DatabaseConfig;
import javax.swing.*;
import java.sql.*;
import java.util.concurrent.locks.ReentrantLock;

public class DatabaseConnection {
    private static Connection connection = null;
    private static final ReentrantLock lock = new ReentrantLock();
    
    static {
        try {
            Class.forName("org.sqlite.JDBC");
            System.out.println("✓ SQLite JDBC Driver loaded successfully");
        } catch (ClassNotFoundException e) {
            System.err.println("✗ SQLite driver not found");
            showErrorMessage("Driver Error", "SQLite JDBC driver not found. Please add sqlite-jdbc.jar to project.");
        }
    }
    
    private DatabaseConnection() {}
    
    public static Connection getConnection() {
        lock.lock();
        try {
            if (connection == null || isConnectionClosed()) {
                try {
                    DatabaseConfig config = new DatabaseConfig();
                    String url = config.getUrl();
                    
                    System.out.println("Connecting to database: " + url);
                    connection = DriverManager.getConnection(url);
                    
                    if (connection != null && !connection.isClosed()) {
                        System.out.println("✓ Database connected successfully");
                        createTablesIfNotExist();
                    }
                } catch (SQLException e) {
                    System.err.println("✗ Connection failed: " + e.getMessage());
                    connection = null;
                }
            }
            return connection;
        } finally {
            lock.unlock();
        }
    }
    
    private static boolean isConnectionClosed() {
        try {
            return connection == null || connection.isClosed();
        } catch (SQLException e) {
            return true;
        }
    }
    
    private static void createTablesIfNotExist() {
        String createTableSQL = 
            "CREATE TABLE IF NOT EXISTS students (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "student_id TEXT UNIQUE NOT NULL, " +
            "first_name TEXT NOT NULL, " +
            "last_name TEXT NOT NULL, " +
            "email TEXT UNIQUE NOT NULL, " +
            "phone TEXT, " +
            "course TEXT, " +
            "enrollment_date TEXT, " +
            "gpa REAL CHECK (gpa >= 0.0 AND gpa <= 4.0)" +
            ")";
        
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createTableSQL);
            System.out.println("✓ Students table verified");
            
            // Create indexes for better performance
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_student_id ON students(student_id)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_email ON students(email)");
            
            // Insert sample data if table is empty
            insertSampleData();
            
        } catch (SQLException e) {
            System.err.println("Error creating table: " + e.getMessage());
        }
    }
    
    private static void insertSampleData() {
        String checkSQL = "SELECT COUNT(*) FROM students";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(checkSQL)) {
            
            if (rs.next() && rs.getInt(1) == 0) {
                System.out.println("Inserting sample data...");
                
                String insertSQL = 
                    "INSERT OR IGNORE INTO students (student_id, first_name, last_name, email, phone, course, enrollment_date, gpa) " +
                    "VALUES " +
                    "('STU001', 'John', 'Doe', 'john.doe@email.com', '123-456-7890', 'Computer Science', '2024-01-15', 3.75), " +
                    "('STU002', 'Jane', 'Smith', 'jane.smith@email.com', '234-567-8901', 'Mathematics', '2024-01-15', 3.90), " +
                    "('STU003', 'Bob', 'Johnson', 'bob.johnson@email.com', '345-678-9012', 'Physics', '2024-02-01', 3.45)";
                
                stmt.executeUpdate(insertSQL);
                System.out.println("✓ Sample data inserted (3 records)");
            }
            
        } catch (SQLException e) {
            System.err.println("Error inserting sample data: " + e.getMessage());
        }
    }
    
    public static void closeConnection() {
        lock.lock();
        try {
            if (connection != null) {
                try {
                    if (!connection.isClosed()) {
                        connection.close();
                        System.out.println("Database connection closed");
                    }
                } catch (SQLException e) {
                    System.err.println("Error closing connection: " + e.getMessage());
                } finally {
                    connection = null;
                }
            }
        } finally {
            lock.unlock();
        }
    }
    
    public static void closeResources(PreparedStatement ps, ResultSet rs) {
        try {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
        } catch (SQLException e) {
            System.err.println("Error closing resources: " + e.getMessage());
        }
    }
    
    private static void showErrorMessage(String title, String message) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(
                null, 
                message,
                title,
                JOptionPane.ERROR_MESSAGE
            );
        });
    }
    
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}