package school;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import org.bson.Document;
import org.bson.types.ObjectId;
import com.mongodb.client.*;

public class GradeManagementDialog extends JDialog {

    private String enrollmentId;
    private JTextField txtScore;
    private JComboBox<String> cmbGrade;
    private JTextArea txtComments;
    private boolean saved = false;

    public GradeManagementDialog(JFrame parent, String enrollmentId, String studentName, 
                                  String courseCode, Double currentScore, String currentGrade) {
        super(parent, "Assign Grade - " + studentName + " (" + courseCode + ")", true);
        this.enrollmentId = enrollmentId;
        
        setSize(450, 400);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        // Main Panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new GridLayout(4, 2, 10, 15));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        mainPanel.setBackground(Color.WHITE);

        // Student & Course Info
        JLabel lblStudent = new JLabel("Student:");
        lblStudent.setFont(new Font("Arial", Font.BOLD, 14));
        mainPanel.add(lblStudent);
        
        JLabel lblStudentValue = new JLabel(studentName);
        lblStudentValue.setFont(new Font("Arial", Font.PLAIN, 14));
        mainPanel.add(lblStudentValue);

        JLabel lblCourse = new JLabel("Course:");
        lblCourse.setFont(new Font("Arial", Font.BOLD, 14));
        mainPanel.add(lblCourse);
        
        JLabel lblCourseValue = new JLabel(courseCode);
        lblCourseValue.setFont(new Font("Arial", Font.PLAIN, 14));
        mainPanel.add(lblCourseValue);

        // Score Input
        JLabel lblScore = new JLabel("Score (0-100):");
        lblScore.setFont(new Font("Arial", Font.BOLD, 14));
        mainPanel.add(lblScore);

        txtScore = new JTextField();
        txtScore.setFont(new Font("Arial", Font.PLAIN, 14));
        if (currentScore != null) {
            txtScore.setText(String.format("%.1f", currentScore));
        }
        txtScore.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent e) {
                autoCalculateGrade();
            }
        });
        mainPanel.add(txtScore);

        // Grade Selection
        JLabel lblGrade = new JLabel("Letter Grade:");
        lblGrade.setFont(new Font("Arial", Font.BOLD, 14));
        mainPanel.add(lblGrade);

        cmbGrade = new JComboBox<>(new String[]{"A", "B", "C", "D", "F", "Incomplete", "Withdraw"});
        cmbGrade.setFont(new Font("Arial", Font.PLAIN, 14));
        if (currentGrade != null && !currentGrade.isEmpty()) {
            cmbGrade.setSelectedItem(currentGrade);
        }
        mainPanel.add(cmbGrade);

        add(mainPanel, BorderLayout.NORTH);

        // Comments Panel
        JPanel commentsPanel = new JPanel(new BorderLayout(5, 5));
        commentsPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        commentsPanel.setBackground(Color.WHITE);

        JLabel lblComments = new JLabel("Comments (Optional):");
        lblComments.setFont(new Font("Arial", Font.BOLD, 14));
        commentsPanel.add(lblComments, BorderLayout.NORTH);

        txtComments = new JTextArea(4, 30);
        txtComments.setFont(new Font("Arial", Font.PLAIN, 13));
        txtComments.setLineWrap(true);
        txtComments.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(txtComments);
        commentsPanel.add(scrollPane, BorderLayout.CENTER);

        add(commentsPanel, BorderLayout.CENTER);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JButton btnSave = new JButton("Save Grade");
        btnSave.setFont(new Font("Arial", Font.BOLD, 14));
        btnSave.setBackground(new Color(46, 204, 113));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFocusPainted(false);
        btnSave.setPreferredSize(new Dimension(130, 35));
        btnSave.addActionListener(e -> saveGrade());
        buttonPanel.add(btnSave);

        JButton btnClear = new JButton("Clear");
        btnClear.setFont(new Font("Arial", Font.BOLD, 14));
        btnClear.setBackground(new Color(52, 152, 219));
        btnClear.setForeground(Color.WHITE);
        btnClear.setFocusPainted(false);
        btnClear.setPreferredSize(new Dimension(100, 35));
        btnClear.addActionListener(e -> clearGrade());
        buttonPanel.add(btnClear);

        JButton btnCancel = new JButton("Cancel");
        btnCancel.setFont(new Font("Arial", Font.BOLD, 14));
        btnCancel.setBackground(new Color(149, 165, 166));
        btnCancel.setForeground(Color.WHITE);
        btnCancel.setFocusPainted(false);
        btnCancel.setPreferredSize(new Dimension(100, 35));
        btnCancel.addActionListener(e -> dispose());
        buttonPanel.add(btnCancel);

        add(buttonPanel, BorderLayout.SOUTH);

        // Info Label
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        infoPanel.setBackground(new Color(236, 240, 241));
        JLabel lblInfo = new JLabel("💡 Grade will be auto-calculated from score (A=90-100, B=80-89, C=70-79, D=60-69, F=<60)");
        lblInfo.setFont(new Font("Arial", Font.ITALIC, 11));
        lblInfo.setForeground(new Color(52, 73, 94));
        infoPanel.add(lblInfo);
        
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(infoPanel, BorderLayout.NORTH);
        bottomPanel.add(buttonPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void autoCalculateGrade() {
        try {
            String scoreText = txtScore.getText().trim();
            if (!scoreText.isEmpty()) {
                double score = Double.parseDouble(scoreText);
                if (score >= 0 && score <= 100) {
                    String grade = calculateLetterGrade(score);
                    cmbGrade.setSelectedItem(grade);
                }
            }
        } catch (NumberFormatException e) {
            // Invalid input, ignore
        }
    }

    private String calculateLetterGrade(double score) {
        if (score >= 90) return "A";
        else if (score >= 80) return "B";
        else if (score >= 70) return "C";
        else if (score >= 60) return "D";
        else return "F";
    }

    private void saveGrade() {
        try {
            String scoreText = txtScore.getText().trim();
            
            // Validate score
            if (scoreText.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please enter a score!",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double score = Double.parseDouble(scoreText);
            if (score < 0 || score > 100) {
                JOptionPane.showMessageDialog(this,
                        "Score must be between 0 and 100!",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String grade = cmbGrade.getSelectedItem().toString();
            String comments = txtComments.getText().trim();

            // Save to database
            try (MongoClient mongoClient = MongoClients.create("mongodb://localhost:27017")) {
                MongoDatabase database = mongoClient.getDatabase("jv");
                MongoCollection<Document> enrollments = database.getCollection("enrollments");

                Document updateDoc = new Document("$set", new Document()
                        .append("score", score)
                        .append("grade", grade)
                        .append("gradeComments", comments)
                        .append("gradedAt", new java.util.Date())
                );

                enrollments.updateOne(
                        new Document("_id", new ObjectId(enrollmentId)),
                        updateDoc
                );

                saved = true;
                JOptionPane.showMessageDialog(this,
                        "Grade saved successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid numeric score!",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error saving grade: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void clearGrade() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to clear this grade?",
                "Confirm Clear",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try (MongoClient mongoClient = MongoClients.create("mongodb://localhost:27017")) {
                MongoDatabase database = mongoClient.getDatabase("jv");
                MongoCollection<Document> enrollments = database.getCollection("enrollments");

                Document updateDoc = new Document("$unset", new Document()
                        .append("score", "")
                        .append("grade", "")
                        .append("gradeComments", "")
                        .append("gradedAt", "")
                );

                enrollments.updateOne(
                        new Document("_id", new ObjectId(enrollmentId)),
                        updateDoc
                );

                saved = true;
                JOptionPane.showMessageDialog(this,
                        "Grade cleared successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Error clearing grade: " + e.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    public boolean isSaved() {
        return saved;
    }
}
