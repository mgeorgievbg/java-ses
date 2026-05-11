package school;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import org.bson.Document;
import org.bson.types.ObjectId;
import com.mongodb.client.*;
import java.util.ArrayList;

public class StudentDashboard extends JFrame {

    private String userId;
    private String username;
    private JLabel lblEnrolledCount;
    private JLabel lblCreditsCount;
    private JLabel lblSemester;
    private JLabel lblGPA;
    private JTable tblEnrolledCourses;
    private DefaultTableModel enrolledModel;

    public StudentDashboard(String userId, String username) {
        this.userId = userId;
        this.username = username;
        initComponents();
        loadDashboardData();
    }

    private void initComponents() {
        setTitle("Student Dashboard - Course Enrollment System");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(41, 128, 185));
        headerPanel.setPreferredSize(new Dimension(1200, 80));
        headerPanel.setLayout(new BorderLayout());

        JLabel lblWelcome = new JLabel("Welcome, " + username);
        lblWelcome.setFont(new Font("Arial", Font.BOLD, 24));
        lblWelcome.setForeground(Color.WHITE);
        lblWelcome.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        headerPanel.add(lblWelcome, BorderLayout.WEST);

        JButton btnLogout = new JButton("Logout");
        btnLogout.setFont(new Font("Arial", Font.BOLD, 14));
        btnLogout.setBackground(new Color(231, 76, 60));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.addActionListener(e -> logout());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setBackground(new Color(41, 128, 185));
        btnPanel.add(btnLogout);
        headerPanel.add(btnPanel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Main Content Panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(Color.WHITE);

        // Statistics Panel
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        statsPanel.setBackground(Color.WHITE);
        statsPanel.setPreferredSize(new Dimension(1200, 120));

        // Enrolled Courses Card
        JPanel enrolledCard = createStatCard("Enrolled Courses", "0", new Color(52, 152, 219));
        lblEnrolledCount = (JLabel) ((JPanel)enrolledCard.getComponent(1)).getComponent(0);
        statsPanel.add(enrolledCard);

        // Total Credits Card
        JPanel creditsCard = createStatCard("Total Credits", "0", new Color(46, 204, 113));
        lblCreditsCount = (JLabel) ((JPanel)creditsCard.getComponent(1)).getComponent(0);
        statsPanel.add(creditsCard);

        // GPA Card
        JPanel gpaCard = createStatCard("Current GPA", "0.00", new Color(230, 126, 34));
        lblGPA = (JLabel) ((JPanel)gpaCard.getComponent(1)).getComponent(0);
        statsPanel.add(gpaCard);

        // Current Semester Card
        JPanel semesterCard = createStatCard("Current Semester", "Spring 2025", new Color(155, 89, 182));
        lblSemester = (JLabel) ((JPanel)semesterCard.getComponent(1)).getComponent(0);
        statsPanel.add(semesterCard);

        mainPanel.add(statsPanel, BorderLayout.NORTH);

        // Enrolled Courses Table Panel
        JPanel tablePanel = new JPanel(new BorderLayout(0, 10));
        tablePanel.setBackground(Color.WHITE);

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(Color.WHITE);

        JLabel lblTitle = new JLabel("My Enrolled Courses");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        titlePanel.add(lblTitle, BorderLayout.WEST);

        JButton btnBrowseCourses = new JButton("📚 Browse & Enroll Courses");
        btnBrowseCourses.setFont(new Font("Arial", Font.BOLD, 14));
        btnBrowseCourses.setBackground(new Color(52, 152, 219));
        btnBrowseCourses.setForeground(Color.WHITE);
        btnBrowseCourses.setFocusPainted(false);
        btnBrowseCourses.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBrowseCourses.addActionListener(e -> openCourseBrowser());
        titlePanel.add(btnBrowseCourses, BorderLayout.EAST);

        tablePanel.add(titlePanel, BorderLayout.NORTH);

        // Table with Grade column added
        String[] columns = {"Course Code", "Course Name", "Instructor", "Credits", "Schedule", "Grade", "Score", "Status", "Action"};
        enrolledModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 8; // Only action column editable
            }
        };

        tblEnrolledCourses = new JTable(enrolledModel);
        tblEnrolledCourses.setRowHeight(35);
        tblEnrolledCourses.setFont(new Font("Arial", Font.PLAIN, 13));
        tblEnrolledCourses.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        tblEnrolledCourses.getTableHeader().setBackground(new Color(52, 73, 94));
        tblEnrolledCourses.getTableHeader().setForeground(Color.WHITE);

        // Set column widths
        tblEnrolledCourses.getColumnModel().getColumn(0).setPreferredWidth(100);
        tblEnrolledCourses.getColumnModel().getColumn(1).setPreferredWidth(200);
        tblEnrolledCourses.getColumnModel().getColumn(2).setPreferredWidth(150);
        tblEnrolledCourses.getColumnModel().getColumn(3).setPreferredWidth(70);
        tblEnrolledCourses.getColumnModel().getColumn(4).setPreferredWidth(150);
        tblEnrolledCourses.getColumnModel().getColumn(5).setPreferredWidth(70);
        tblEnrolledCourses.getColumnModel().getColumn(6).setPreferredWidth(70);
        tblEnrolledCourses.getColumnModel().getColumn(7).setPreferredWidth(90);
        tblEnrolledCourses.getColumnModel().getColumn(8).setPreferredWidth(120);

        // Add button column
        tblEnrolledCourses.getColumn("Action").setCellRenderer(new ButtonRenderer());
        tblEnrolledCourses.getColumn("Action").setCellEditor(new ButtonEditor(new JCheckBox()));

        JScrollPane scrollPane = new JScrollPane(tblEnrolledCourses);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        // Info Panel
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        infoPanel.setBackground(new Color(236, 240, 241));
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199)),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        JLabel lblInfo = new JLabel("ℹ️ Grade Scale: A (90-100), B (80-89), C (70-79), D (60-69), F (<60) | Pending grades show as '--'");
        lblInfo.setFont(new Font("Arial", Font.PLAIN, 12));
        lblInfo.setForeground(new Color(52, 73, 94));
        infoPanel.add(lblInfo);

        tablePanel.add(infoPanel, BorderLayout.SOUTH);

        mainPanel.add(tablePanel, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);
    }

    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout(10, 10));
        card.setBackground(color);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.darker(), 2),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Arial", Font.PLAIN, 14));
        lblTitle.setForeground(Color.WHITE);
        card.add(lblTitle, BorderLayout.NORTH);

        JPanel valuePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        valuePanel.setBackground(color);
        JLabel lblValue = new JLabel(value);
        lblValue.setFont(new Font("Arial", Font.BOLD, 36));
        lblValue.setForeground(Color.WHITE);
        valuePanel.add(lblValue);
        card.add(valuePanel, BorderLayout.CENTER);

        return card;
    }

    private void loadDashboardData() {
        try (MongoClient mongoClient = MongoClients.create("mongodb://localhost:27017")) {
            MongoDatabase database = mongoClient.getDatabase("jv");
            MongoCollection<Document> enrollments = database.getCollection("enrollments");
            MongoCollection<Document> courses = database.getCollection("courses");

            // Get user's enrollments
            FindIterable<Document> userEnrollments = enrollments.find(
                    new Document("userId", new ObjectId(userId))
                            .append("status", "active")
            );

            int totalCourses = 0;
            int totalCredits = 0;
            double totalGradePoints = 0;
            int gradedCourses = 0;
            
            enrolledModel.setRowCount(0);

            for (Document enrollment : userEnrollments) {
                ObjectId courseId = enrollment.getObjectId("courseId");
                Document course = courses.find(new Document("_id", courseId)).first();

                if (course != null) {
                    totalCourses++;
                    int credits = course.getInteger("credits", 0);
                    totalCredits += credits;

                    // Get grade and score
                    String grade = enrollment.getString("grade");
                    Object scoreObj = enrollment.get("score");
                    String scoreDisplay = "--";
                    String gradeDisplay = "--";

                    if (scoreObj != null) {
                        double score = 0;
                        if (scoreObj instanceof Integer) {
                            score = ((Integer) scoreObj).doubleValue();
                        } else if (scoreObj instanceof Double) {
                            score = (Double) scoreObj;
                        }
                        scoreDisplay = String.format("%.1f", score);
                        
                        // Calculate letter grade if not provided
                        if (grade == null || grade.isEmpty()) {
                            grade = calculateLetterGrade(score);
                        }
                        gradeDisplay = grade;
                        
                        // Calculate GPA contribution
                        double gradePoint = getGradePoint(grade);
                        if (gradePoint >= 0) {
                            totalGradePoints += gradePoint * credits;
                            gradedCourses += credits;
                        }
                    } else if (grade != null && !grade.isEmpty()) {
                        gradeDisplay = grade;
                    }

                    enrolledModel.addRow(new Object[] {
                            course.getString("courseCode"),
                            course.getString("courseName"),
                            course.getString("instructor"),
                            credits,
                            course.get("schedule", Document.class) != null ? 
                                course.get("schedule", Document.class).getString("time") : "TBA",
                            gradeDisplay,
                            scoreDisplay,
                            enrollment.getString("status"),
                            "Drop Course"
                    });
                }
            }

            lblEnrolledCount.setText(String.valueOf(totalCourses));
            lblCreditsCount.setText(String.valueOf(totalCredits));
            
            // Calculate and display GPA
            if (gradedCourses > 0) {
                double gpa = totalGradePoints / gradedCourses;
                lblGPA.setText(String.format("%.2f", gpa));
            } else {
                lblGPA.setText("N/A");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading dashboard data: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private String calculateLetterGrade(double score) {
        if (score >= 90) return "A";
        else if (score >= 80) return "B";
        else if (score >= 70) return "C";
        else if (score >= 60) return "D";
        else return "F";
    }

    private double getGradePoint(String grade) {
        if (grade == null) return -1;
        switch (grade.toUpperCase()) {
            case "A": return 4.0;
            case "B": return 3.0;
            case "C": return 2.0;
            case "D": return 1.0;
            case "F": return 0.0;
            default: return -1; // Not graded yet
        }
    }

    private void openCourseBrowser() {
        CourseBrowser browser = new CourseBrowser(userId, username);
        browser.setVisible(true);
        this.dispose();
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            Login.main(null);
            this.dispose();
        }
    }

    // Button Renderer for table
    class ButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }

        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            setText((value == null) ? "" : value.toString());
            setBackground(new Color(231, 76, 60));
            setForeground(Color.WHITE);
            setFont(new Font("Arial", Font.BOLD, 12));
            return this;
        }
    }

    // Button Editor for table
    class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private String label;
        private boolean isPushed;
        private int selectedRow;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }

        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            label = (value == null) ? "" : value.toString();
            button.setText(label);
            button.setBackground(new Color(231, 76, 60));
            button.setForeground(Color.WHITE);
            button.setFont(new Font("Arial", Font.BOLD, 12));
            isPushed = true;
            selectedRow = row;
            return button;
        }

        public Object getCellEditorValue() {
            if (isPushed) {
                dropCourse(selectedRow);
            }
            isPushed = false;
            return label;
        }

        private void dropCourse(int row) {
            String courseCode = (String) tblEnrolledCourses.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(StudentDashboard.this,
                    "Are you sure you want to drop " + courseCode + "?",
                    "Confirm Drop",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                try (MongoClient mongoClient = MongoClients.create("mongodb://localhost:27017")) {
                    MongoDatabase database = mongoClient.getDatabase("jv");
                    MongoCollection<Document> enrollments = database.getCollection("enrollments");
                    MongoCollection<Document> courses = database.getCollection("courses");

                    // Find course by code
                    Document course = courses.find(new Document("courseCode", courseCode)).first();
                    
                    if (course != null) {
                        ObjectId courseId = course.getObjectId("_id");
                        
                        // Update enrollment status to dropped
                        enrollments.updateOne(
                                new Document("userId", new ObjectId(userId))
                                        .append("courseId", courseId)
                                        .append("status", "active"),
                                new Document("$set", new Document("status", "dropped"))
                        );

                        // Decrease course enrollment count
                        courses.updateOne(
                                new Document("_id", courseId),
                                new Document("$inc", new Document("currentEnrolled", -1))
                        );

                        JOptionPane.showMessageDialog(StudentDashboard.this,
                                "Course dropped successfully!");
                        loadDashboardData();
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(StudentDashboard.this,
                            "Error dropping course: " + ex.getMessage(),
                            "Database Error", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Test with dummy userId
            new StudentDashboard("507f1f77bcf86cd799439011", "testuser").setVisible(true);
        });
    }
}
