package service;

import model.Student;
import db.DatabaseConnection;
import javax.swing.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class StudentService {
    
    // CREATE - Add new student
    public boolean addStudent(Student student) {
        String sql = "INSERT OR IGNORE INTO students (student_id, first_name, last_name, email, phone, course, enrollment_date, gpa) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, student.getStudentId());
            ps.setString(2, student.getFirstName());
            ps.setString(3, student.getLastName());
            ps.setString(4, student.getEmail());
            ps.setString(5, student.getPhone());
            ps.setString(6, student.getCourse());
            ps.setString(7, student.getEnrollmentDate().toString());
            ps.setDouble(8, student.getGpa());
            
            int rowsAffected = ps.executeUpdate();
            
            if (rowsAffected > 0) {
                return true;
            } else {
                // Check if it's a duplicate
                if (isStudentIdExists(student.getStudentId())) {
                    showError("Duplicate Student ID", "Student ID '" + student.getStudentId() + "' already exists.");
                } else if (isEmailExists(student.getEmail())) {
                    showError("Duplicate Email", "Email '" + student.getEmail() + "' already exists.");
                }
                return false;
            }
            
        } catch (SQLException e) {
            showError("Database Error", "Failed to add student: " + e.getMessage());
            return false;
        }
    }
    
    // READ - Get all students
    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students ORDER BY id";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                students.add(extractStudentFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching students: " + e.getMessage());
        }
        
        return students;
    }
    
    // READ - Get student by ID
    public Student getStudentById(int id) {
        String sql = "SELECT * FROM students WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractStudentFromResultSet(rs);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching student: " + e.getMessage());
        }
        
        return null;
    }
    
    // UPDATE - Update student
    public boolean updateStudent(Student student) {
        String sql = "UPDATE students SET first_name = ?, last_name = ?, email = ?, " +
                    "phone = ?, course = ?, enrollment_date = ?, gpa = ? " +
                    "WHERE id = ? AND student_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, student.getFirstName());
            ps.setString(2, student.getLastName());
            ps.setString(3, student.getEmail());
            ps.setString(4, student.getPhone());
            ps.setString(5, student.getCourse());
            ps.setString(6, student.getEnrollmentDate().toString());
            ps.setDouble(7, student.getGpa());
            ps.setInt(8, student.getId());
            ps.setString(9, student.getStudentId());
            
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            showError("Update Error", "Failed to update student: " + e.getMessage());
            return false;
        }
    }
    
    // DELETE - Delete student
    public boolean deleteStudent(int id) {
        String sql = "DELETE FROM students WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            showError("Delete Error", "Failed to delete student: " + e.getMessage());
            return false;
        }
    }
    
    // Search students by name, ID, or email
    public List<Student> searchStudents(String searchTerm) {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students WHERE " +
                    "first_name LIKE ? OR last_name LIKE ? OR " +
                    "student_id LIKE ? OR email LIKE ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            String pattern = "%" + searchTerm + "%";
            for (int i = 1; i <= 4; i++) {
                ps.setString(i, pattern);
            }
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    students.add(extractStudentFromResultSet(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error searching students: " + e.getMessage());
        }
        
        return students;
    }
    
    // Helper method to extract Student from ResultSet
    private Student extractStudentFromResultSet(ResultSet rs) throws SQLException {
        Student student = new Student();
        student.setId(rs.getInt("id"));
        student.setStudentId(rs.getString("student_id"));
        student.setFirstName(rs.getString("first_name"));
        student.setLastName(rs.getString("last_name"));
        student.setEmail(rs.getString("email"));
        student.setPhone(rs.getString("phone"));
        student.setCourse(rs.getString("course"));
        
        // Parse date from string (SQLite stores dates as strings)
        String dateStr = rs.getString("enrollment_date");
        if (dateStr != null && !dateStr.isEmpty()) {
            student.setEnrollmentDate(LocalDate.parse(dateStr));
        }
        
        student.setGpa(rs.getDouble("gpa"));
        return student;
    }
    
    // Check if student ID exists
    private boolean isStudentIdExists(String studentId) {
        String sql = "SELECT COUNT(*) FROM students WHERE student_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            return false;
        }
    }
    
    // Check if email exists
    private boolean isEmailExists(String email) {
        String sql = "SELECT COUNT(*) FROM students WHERE email = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            return false;
        }
    }
    
    // Helper method to show error dialog
    private void showError(String title, String message) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(null, message, title, JOptionPane.ERROR_MESSAGE);
        });
    }
}