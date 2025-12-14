package ui;

import model.Student;
import service.StudentService;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.regex.Pattern;

public class StudentForm extends JPanel {
    // Form components
    private JTextField txtStudentId;
    private JTextField txtFirstName;
    private JTextField txtLastName;
    private JTextField txtEmail;
    private JTextField txtPhone;
    private JComboBox<String> cmbCourse;
    private JTextField txtEnrollmentDate;
    private JTextField txtGpa;
    private JTextField txtSearch;
    
    private JButton btnAdd;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnClear;
    private JButton btnLoad;
    private JButton btnSearch;
    private JButton btnRefresh;
    
    private JTable studentTable;
    private DefaultTableModel tableModel;
    
    // Service reference
    private StudentService studentService;
    
    // Regular expressions for validation
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = 
        Pattern.compile("^(\\+?\\d{1,3}[- ]?)?\\d{3}[- ]?\\d{3,4}[- ]?\\d{3,4}$|^\\d{10,15}$");
    private static final Pattern STUDENT_ID_PATTERN = 
        Pattern.compile("^[A-Z]{3}\\d{3,}$");
    private static final Pattern DATE_PATTERN = 
        Pattern.compile("^\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12][0-9]|3[01])$");
    private static final Pattern NAME_PATTERN = 
        Pattern.compile("^[A-Za-z]{2,50}$");
    
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    public StudentForm() {
        studentService = new StudentService();
        initializeUI();
        loadStudents();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setBackground(new Color(240, 245, 250));
        
        // Title panel
        add(createTitlePanel(), BorderLayout.NORTH);
        
        // Center panel with form and table
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.add(createFormPanel(), BorderLayout.NORTH);
        centerPanel.add(createTablePanel(), BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
        
        // Button panel
        add(createButtonPanel(), BorderLayout.SOUTH);
    }
    
    private JPanel createTitlePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(25, 118, 210));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        JLabel title = new JLabel("🎓 Student Management System", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        panel.add(title, BorderLayout.CENTER);
        
        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        searchPanel.setOpaque(false);
        
        txtSearch = new JTextField(20);
        txtSearch.setFont(new Font("Arial", Font.PLAIN, 12));
        txtSearch.setToolTipText("Search by name, student ID, or email");
        
        btnSearch = createStyledButton("🔍 Search", new Color(33, 150, 243));
        btnSearch.addActionListener(e -> searchStudents());
        
        btnRefresh = createStyledButton("🔄 Refresh", new Color(156, 39, 176));
        btnRefresh.addActionListener(e -> loadStudents());
        
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);
        
        panel.add(searchPanel, BorderLayout.EAST);
        
        return panel;
    }
    
    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(33, 150, 243), 2),
            "📝 Student Information",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 13),
            new Color(33, 150, 243)
        ));
        panel.setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Row 0
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(createRequiredLabel("Student ID*:"), gbc);
        gbc.gridx = 1;
        txtStudentId = createTextField();
        txtStudentId.setToolTipText("Format: STU001 (3 letters followed by numbers)");
        panel.add(txtStudentId, gbc);
        
        gbc.gridx = 2;
        panel.add(createRequiredLabel("First Name*:"), gbc);
        gbc.gridx = 3;
        txtFirstName = createTextField();
        panel.add(txtFirstName, gbc);
        
        // Row 1
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(createRequiredLabel("Last Name*:"), gbc);
        gbc.gridx = 1;
        txtLastName = createTextField();
        panel.add(txtLastName, gbc);
        
        gbc.gridx = 2;
        panel.add(createRequiredLabel("Email*:"), gbc);
        gbc.gridx = 3;
        txtEmail = createTextField();
        txtEmail.setToolTipText("Format: example@domain.com");
        panel.add(txtEmail, gbc);
        
        // Row 2
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1;
        txtPhone = createTextField();
        txtPhone.setToolTipText("Format: 0791082890 or 079-108-2890");
        panel.add(txtPhone, gbc);
        
        gbc.gridx = 2;
        panel.add(new JLabel("Course:"), gbc);
        gbc.gridx = 3;
        String[] courses = {"Select Course", "Computer Science", "Mathematics", "Physics", 
                           "Chemistry", "Biology", "Engineering", "Business", "Arts", "Medicine"};
        cmbCourse = new JComboBox<>(courses);
        cmbCourse.setFont(new Font("Arial", Font.PLAIN, 12));
        cmbCourse.setBackground(Color.WHITE);
        panel.add(cmbCourse, gbc);
        
        // Row 3
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(createRequiredLabel("Enrollment Date*:"), gbc);
        gbc.gridx = 1;
        txtEnrollmentDate = createTextField();
        txtEnrollmentDate.setText(LocalDate.now().toString());
        txtEnrollmentDate.setToolTipText("Format: YYYY-MM-DD (e.g., 2024-12-12)");
        panel.add(txtEnrollmentDate, gbc);
        
        gbc.gridx = 2;
        panel.add(createRequiredLabel("GPA*:"), gbc);
        gbc.gridx = 3;
        txtGpa = createTextField();
        txtGpa.setToolTipText("Enter GPA between 0.0 and 4.0");
        panel.add(txtGpa, gbc);
        
        return panel;
    }
    
    private JLabel createRequiredLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 12));
        label.setForeground(new Color(183, 28, 28));
        return label;
    }
    
    private JTextField createTextField() {
        JTextField field = new JTextField(15);
        field.setFont(new Font("Arial", Font.PLAIN, 12));
        field.setBackground(Color.WHITE);
        return field;
    }
    
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(76, 175, 80), 2),
            "📊 Student Records",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 13),
            new Color(76, 175, 80)
        ));
        panel.setBackground(Color.WHITE);
        
        // Table columns
        String[] columns = {"ID", "Student ID", "First Name", "Last Name", 
                           "Email", "Phone", "Course", "Enrollment Date", "GPA"};
        
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int column) {
                switch (column) {
                    case 0: return Integer.class;
                    case 8: return Double.class;
                    default: return String.class;
                }
            }
        };
        
        studentTable = new JTable(tableModel);
        studentTable.setFont(new Font("Arial", Font.PLAIN, 11));
        studentTable.setRowHeight(25);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentTable.setGridColor(new Color(224, 224, 224));
        
        // Set column widths
        int[] widths = {40, 80, 100, 100, 150, 100, 120, 100, 50};
        for (int i = 0; i < widths.length; i++) {
            studentTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        
        // Add selection listener
        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedStudent();
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.setPreferredSize(new Dimension(900, 250));
        
        // Status label
        JLabel statusLabel = new JLabel(" Total records: 0");
        statusLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        // Update status when table changes
        tableModel.addTableModelListener(e -> {
            statusLabel.setText(" Total records: " + tableModel.getRowCount());
        });
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(statusLabel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panel.setBackground(new Color(250, 250, 250));
        
        btnAdd = createStyledButton("➕ Add Student", new Color(33, 150, 243));
        btnUpdate = createStyledButton("✏️ Update", new Color(76, 175, 80));
        btnDelete = createStyledButton("🗑️ Delete", new Color(244, 67, 54));
        btnClear = createStyledButton("🧹 Clear", new Color(255, 152, 0));
        btnLoad = createStyledButton("📥 Load All", new Color(156, 39, 176));
        
        // Tooltips
        btnAdd.setToolTipText("Add new student record");
        btnUpdate.setToolTipText("Update selected student");
        btnDelete.setToolTipText("Delete selected student");
        btnClear.setToolTipText("Clear all form fields");
        btnLoad.setToolTipText("Reload all students from database");
        
        // Action listeners
        btnAdd.addActionListener(e -> addStudent());
        btnUpdate.addActionListener(e -> updateStudent());
        btnDelete.addActionListener(e -> deleteStudent());
        btnClear.addActionListener(e -> clearForm());
        btnLoad.addActionListener(e -> loadStudents());
        
        panel.add(btnAdd);
        panel.add(btnUpdate);
        panel.add(btnDelete);
        panel.add(btnClear);
        panel.add(btnLoad);
        
        return panel;
    }
    
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(color);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });
        
        return button;
    }
    
    // ============ VALIDATION METHODS ============
    
    private boolean validateForm() {
        StringBuilder errors = new StringBuilder();
        
        // Student ID validation
        String studentId = txtStudentId.getText().trim();
        if (studentId.isEmpty()) {
            errors.append("• Student ID is required\n");
        } else if (!STUDENT_ID_PATTERN.matcher(studentId).matches()) {
            errors.append("• Student ID format: 3 letters + numbers (e.g., STU001)\n");
        }
        
        // First Name validation
        String firstName = txtFirstName.getText().trim();
        if (firstName.isEmpty()) {
            errors.append("• First Name is required\n");
        } else if (!NAME_PATTERN.matcher(firstName).matches()) {
            errors.append("• First Name: 2-50 letters only\n");
        }
        
        // Last Name validation
        String lastName = txtLastName.getText().trim();
        if (lastName.isEmpty()) {
            errors.append("• Last Name is required\n");
        } else if (!NAME_PATTERN.matcher(lastName).matches()) {
            errors.append("• Last Name: 2-50 letters only\n");
        }
        
        // Email validation
        String email = txtEmail.getText().trim();
        if (email.isEmpty()) {
            errors.append("• Email is required\n");
        } else if (!EMAIL_PATTERN.matcher(email).matches()) {
            errors.append("• Invalid email format\n");
        }
        
        // Phone validation (optional)
        String phone = txtPhone.getText().trim();
        if (!phone.isEmpty() && !PHONE_PATTERN.matcher(phone).matches()) {
            errors.append("• Phone: 10-15 digits or with dashes (e.g., 0791082890)\n");
        }
        
        // Course validation
        if (cmbCourse.getSelectedIndex() == 0) {
            errors.append("• Please select a course\n");
        }
        
        // Enrollment Date validation
        String dateStr = txtEnrollmentDate.getText().trim();
        if (dateStr.isEmpty()) {
            errors.append("• Enrollment Date is required\n");
        } else if (!DATE_PATTERN.matcher(dateStr).matches()) {
            errors.append("• Date format: YYYY-MM-DD (e.g., 2024-12-12)\n");
        } else {
            try {
                LocalDate date = LocalDate.parse(dateStr);
                if (date.isAfter(LocalDate.now())) {
                    errors.append("• Enrollment date cannot be in the future\n");
                }
            } catch (DateTimeParseException e) {
                errors.append("• Invalid date\n");
            }
        }
        
        // GPA validation
        String gpaStr = txtGpa.getText().trim();
        if (gpaStr.isEmpty()) {
            errors.append("• GPA is required\n");
        } else {
            try {
                double gpa = Double.parseDouble(gpaStr);
                if (gpa < 0.0 || gpa > 4.0) {
                    errors.append("• GPA must be between 0.0 and 4.0\n");
                }
            } catch (NumberFormatException e) {
                errors.append("• GPA must be a number (e.g., 3.5)\n");
            }
        }
        
        if (errors.length() > 0) {
            showError("Validation Errors", errors.toString());
            return false;
        }
        
        return true;
    }
    
    // ============ CRUD OPERATIONS ============
    
    private void addStudent() {
        if (!validateForm()) return;
        
        try {
            Student student = createStudentFromForm();
            
            if (studentService.addStudent(student)) {
                showMessage("Success ✅", "Student added successfully!");
                loadStudents();
                clearForm();
            }
        } catch (Exception e) {
            showError("Error", "Failed to add student: " + e.getMessage());
        }
    }
    
    private void updateStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            showError("No Selection", "Please select a student to update");
            return;
        }
        
        if (!validateForm()) return;
        
        try {
            Student student = createStudentFromForm();
            int id = (int) tableModel.getValueAt(selectedRow, 0);
            student.setId(id);
            
            if (studentService.updateStudent(student)) {
                showMessage("Success ✅", "Student updated successfully!");
                loadStudents();
                clearForm();
            } else {
                showError("Error", "Failed to update student");
            }
        } catch (Exception e) {
            showError("Error", "Failed to update student: " + e.getMessage());
        }
    }
    
    private void deleteStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            showError("No Selection", "Please select a student to delete");
            return;
        }
        
        String studentName = tableModel.getValueAt(selectedRow, 2) + " " + 
                           tableModel.getValueAt(selectedRow, 3);
        String studentId = tableModel.getValueAt(selectedRow, 1).toString();
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this student?\n\n" +
            "Student: " + studentName + "\n" +
            "ID: " + studentId,
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            int id = (int) tableModel.getValueAt(selectedRow, 0);
            
            if (studentService.deleteStudent(id)) {
                showMessage("Success ✅", "Student deleted successfully!");
                loadStudents();
                clearForm();
            } else {
                showError("Error", "Failed to delete student");
            }
        }
    }
    
    private void clearForm() {
        txtStudentId.setText("");
        txtFirstName.setText("");
        txtLastName.setText("");
        txtEmail.setText("");
        txtPhone.setText("");
        cmbCourse.setSelectedIndex(0);
        txtEnrollmentDate.setText(LocalDate.now().toString());
        txtGpa.setText("");
        txtSearch.setText("");
        studentTable.clearSelection();
    }
    
    private void loadStudents() {
        try {
            List<Student> students = studentService.getAllStudents();
            tableModel.setRowCount(0);
            
            for (Student student : students) {
                Object[] row = {
                    student.getId(),
                    student.getStudentId(),
                    student.getFirstName(),
                    student.getLastName(),
                    student.getEmail(),
                    student.getPhone() != null ? student.getPhone() : "",
                    student.getCourse(),
                    student.getEnrollmentDate().format(dateFormatter),
                    student.getGpa()
                };
                tableModel.addRow(row);
            }
            
        } catch (Exception e) {
            showError("Database Error", "Failed to load students: " + e.getMessage());
        }
    }
    
    private void searchStudents() {
        String searchTerm = txtSearch.getText().trim();
        
        if (searchTerm.isEmpty()) {
            loadStudents();
            return;
        }
        
        try {
            List<Student> students = studentService.searchStudents(searchTerm);
            tableModel.setRowCount(0);
            
            if (students.isEmpty()) {
                showMessage("Search Results", "No students found matching: " + searchTerm);
            }
            
            for (Student student : students) {
                Object[] row = {
                    student.getId(),
                    student.getStudentId(),
                    student.getFirstName(),
                    student.getLastName(),
                    student.getEmail(),
                    student.getPhone() != null ? student.getPhone() : "",
                    student.getCourse(),
                    student.getEnrollmentDate().format(dateFormatter),
                    student.getGpa()
                };
                tableModel.addRow(row);
            }
            
        } catch (Exception e) {
            showError("Search Error", "Failed to search students: " + e.getMessage());
        }
    }
    
    private void loadSelectedStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow != -1) {
            try {
                txtStudentId.setText(tableModel.getValueAt(selectedRow, 1).toString());
                txtFirstName.setText(tableModel.getValueAt(selectedRow, 2).toString());
                txtLastName.setText(tableModel.getValueAt(selectedRow, 3).toString());
                txtEmail.setText(tableModel.getValueAt(selectedRow, 4).toString());
                
                Object phone = tableModel.getValueAt(selectedRow, 5);
                txtPhone.setText(phone != null ? phone.toString() : "");
                
                Object course = tableModel.getValueAt(selectedRow, 6);
                if (course != null) {
                    cmbCourse.setSelectedItem(course.toString());
                }
                
                txtEnrollmentDate.setText(tableModel.getValueAt(selectedRow, 7).toString());
                txtGpa.setText(tableModel.getValueAt(selectedRow, 8).toString());
                
            } catch (Exception e) {
                // Ignore selection errors
            }
        }
    }
    
    private Student createStudentFromForm() {
        Student student = new Student();
        student.setStudentId(txtStudentId.getText().trim());
        student.setFirstName(txtFirstName.getText().trim());
        student.setLastName(txtLastName.getText().trim());
        student.setEmail(txtEmail.getText().trim());
        student.setPhone(txtPhone.getText().trim());
        student.setCourse(cmbCourse.getSelectedItem().toString());
        student.setEnrollmentDate(LocalDate.parse(txtEnrollmentDate.getText().trim()));
        student.setGpa(Double.parseDouble(txtGpa.getText().trim()));
        
        return student;
    }
    
    // ============ HELPER METHODS ============
    
    private void showMessage(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showError(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }
}