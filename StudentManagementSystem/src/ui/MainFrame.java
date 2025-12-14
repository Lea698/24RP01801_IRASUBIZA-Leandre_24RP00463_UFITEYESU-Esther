package ui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    
    public MainFrame() {
        initializeUI();
    }
    
    private void initializeUI() {
        setTitle("Student Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        // Set application icon
        try {
            ImageIcon icon = new ImageIcon("icon.png"); // Optional
            setIconImage(icon.getImage());
        } catch (Exception e) {
            // Use default icon if custom icon not found
        }
        
        // Create student form panel
        StudentForm studentForm = new StudentForm();
        add(studentForm, BorderLayout.CENTER);
        
        // Footer
        JLabel footer = new JLabel("Student Management System © 2024 | Java Swing + SQLite", 
                                  SwingConstants.CENTER);
        footer.setFont(new Font("Arial", Font.PLAIN, 11));
        footer.setForeground(Color.GRAY);
        footer.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        add(footer, BorderLayout.SOUTH);
        
        // Set frame properties
        pack();
        setSize(1000, 700);
        setLocationRelativeTo(null); // Center window
        setMinimumSize(new Dimension(900, 600));
    }
}