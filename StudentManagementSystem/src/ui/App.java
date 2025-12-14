package ui;

import db.DatabaseConnection;
import javax.swing.*;

public class App {
    public static void main(String[] args) {
        // Set system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Error setting look and feel: " + e.getMessage());
        }
        
        // Start application on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                System.out.println("🚀 Starting Student Management System...");
                
                // Test database connection
                if (DatabaseConnection.testConnection()) {
                    System.out.println("✅ Database connection successful");
                } else {
                    System.out.println("⚠️ Database connection issues - continuing with limited functionality");
                }
                
                // Create and show main window
                MainFrame frame = new MainFrame();
                frame.setVisible(true);
                
                System.out.println("✅ Application started successfully!");
                
                // Add shutdown hook to close database connection
                Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                    System.out.println("🔒 Closing database connection...");
                    DatabaseConnection.closeConnection();
                    System.out.println("👋 Application shutdown complete");
                }));
                
            } catch (Exception e) {
                System.err.println("❌ Failed to start application: " + e.getMessage());
                e.printStackTrace();
                
                JOptionPane.showMessageDialog(null,
                    "Failed to start application:\n" + e.getMessage(),
                    "Startup Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}