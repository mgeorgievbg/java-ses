package school;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.*;
import org.bson.Document;
import org.bson.types.ObjectId;
import com.mongodb.client.*;
import java.util.Date;

public class CourseBrowser extends JFrame {

    private String userId;
    private String username;
    private JTextField txtSearch;
    private JComboBox<String> cmbSemester;
    private JTable tblCourses;
    private DefaultTableModel courseModel;
    private TableRowSorter<DefaultTableModel> sorter;

    public CourseBrowser(String userId, String username) {
        this.userId = userId;
        this.username = username;
        initComponents();
        loadCourses();
    }

    private void initComponents() {
        setTitle("Browse & Enroll Courses");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // FIXED: Combined Header and Filter Panel in a top panel
        JPanel topPanel = new JPanel(new BorderLayout(0, 0));

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(142, 68, 173));
        headerPanel.setPreferredSize(new Dimension(1200, 80));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel lblTitle = new JLabel("Browse & Enroll Courses");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle, BorderLayout.WEST);

        JButton btnBack = new JButton("← Back to Dashboard");
        btnBack.setFont(new Font("Arial", Font.BOLD, 14));
        btnBack.setBackground(new Color(52, 73, 94));
        btnBack.setForeground(Color.WHITE);
        btnBack.setFocusPainted(false);
        btnBack.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBack.addActionListener(e -> backToDashboard());
        headerPanel.add(btnBack, BorderLayout.EAST);

        topPanel.add(headerPanel, BorderLayout.NORTH);

        // Search and Filter Panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        filterPanel.setBackground(Color.WHITE);
        filterPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(189, 195, 199)),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));

        JLabel lblSearch = new JLabel("Search:");
        lblSearch.setFont(new Font("Arial", Font.BOLD, 14));
        filterPanel.add(lblSearch);

        txtSearch = new JTextField(25);
        txtSearch.setFont(new Font("Arial", Font.PLAIN, 14));
        txtSearch.setPreferredSize(new Dimension(250, 35));
        txtSearch.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                searchCourses();
            }
        });
        filterPanel.add(txtSearch);

        JLabel lblSemester = new JLabel("Semester:");
        lblSemester.setFont(new Font("Arial", Font.BOLD, 14));
        filterPanel.add(lblSemester);

        cmbSemester = new JComboBox<>(new String[] {
                "All Semesters", "Spring 2025", "Fall 2024", "Summer 2024"
        });
        cmbSemester.setFont(new Font("Arial", Font.PLAIN, 14));
        cmbSemester.setPreferredSize(new Dimension(150, 35));
        cmbSemester.addActionListener(e -> filterBySemester());
        filterPanel.add(cmbSemester);

        JButton btnRefresh = new JButton("🔄 Refresh");
        btnRefresh.setFont(new Font("Arial", Font.BOLD, 14));
        btnRefresh.setBackground(new Color(52, 152, 219));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFocusPainted(false);
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRefresh.addActionListener(e -> loadCourses());
        filterPanel.add(btnRefresh);

        topPanel.add(filterPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        // Main Content Panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(Color.WHITE);

        // Info Panel
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        infoPanel.setBackground(new Color(236, 240, 241));
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199)),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        JLabel lblInfo = new JLabel("ℹ Click 'Enroll' to register for a course. Check prerequisites before enrolling.");
        lblInfo.setFont(new Font("Arial", Font.PLAIN, 13));
        lblInfo.setForeground(new Color(52, 73, 94));
        infoPanel.add(lblInfo);

        mainPanel.add(infoPanel, BorderLayout.NORTH);

        // Courses Table
        String[] columns = {"Code", "Course Name", "Instructor", "Credits", "Seats Available", "Schedule", "Prerequisites", "Action"};
        courseModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 7; // Only action column editable
            }
        };

        tblCourses = new JTable(courseModel);
        tblCourses.setRowHeight(40);
        tblCourses.setFont(new Font("Arial", Font.PLAIN, 13));
        tblCourses.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        tblCourses.getTableHeader().setBackground(new Color(52, 73, 94));
        tblCourses.getTableHeader().setForeground(Color.WHITE);
        tblCourses.getTableHeader().setPreferredSize(new Dimension(0, 40));

        // Set column widths
        tblCourses.getColumnModel().getColumn(0).setPreferredWidth(80);
        tblCourses.getColumnModel().getColumn(1).setPreferredWidth(250);
        tblCourses.getColumnModel().getColumn(2).setPreferredWidth(150);
        tblCourses.getColumnModel().getColumn(3).setPreferredWidth(70);
        tblCourses.getColumnModel().getColumn(4).setPreferredWidth(120);
        tblCourses.getColumnModel().getColumn(5).setPreferredWidth(150);
        tblCourses.getColumnModel().getColumn(6).setPreferredWidth(120);
        tblCourses.getColumnModel().getColumn(7).setPreferredWidth(100);

        // Add button column
        tblCourses.getColumn("Action").setCellRenderer(new EnrollButtonRenderer());
        tblCourses.getColumn("Action").setCellEditor(new EnrollButtonEditor(new JCheckBox()));

        // Add row sorter
        sorter = new TableRowSorter<>(courseModel);
        tblCourses.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(tblCourses);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);
    }

    private void loadCourses() {
        try (MongoClient mongoClient = MongoClients.create("mongodb://localhost:27017")) {
            MongoDatabase database = mongoClient.getDatabase("jv");
            MongoCollection<Document> courses = database.getCollection("courses");

            courseModel.setRowCount(0);

            FindIterable<Document> allCourses = courses.find(new Document("isActive", true));

            for (Document course : allCourses) {
                String courseCode = course.getString("courseCode");
                String courseName = course.getString("courseName");
                String instructor = course.getString("instructor");
                int credits = course.getInteger("credits", 0);
                int maxCapacity = course.getInteger("maxCapacity", 0);
                int currentEnrolled = course.getInteger("currentEnrolled", 0);
                int seatsAvailable = maxCapacity - currentEnrolled;

                Document schedule = course.get("schedule", Document.class);
                String scheduleStr = schedule != null ? schedule.getString("time") : "TBA";

                java.util.List<String> prereqs = course.getList("prerequisites", String.class);
                String prereqStr = (prereqs != null && !prereqs.isEmpty()) ?
                        String.join(", ", prereqs) : "None";

                String buttonText = seatsAvailable > 0 ? "Enroll" : "Full";

                courseModel.addRow(new Object[] {
                        courseCode,
                        courseName,
                        instructor,
                        credits,
                        seatsAvailable + "/" + maxCapacity,
                        scheduleStr,
                        prereqStr,
                        buttonText
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading courses: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void searchCourses() {
        String searchText = txtSearch.getText().trim();
        if (searchText.length() == 0) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + searchText));
        }
    }

    private void filterBySemester() {
        String semester = (String) cmbSemester.getSelectedItem();
        if (semester.equals("All Semesters")) {
            loadCourses();
        } else {
            // Filter by semester logic
            loadCourses(); // Reload with semester filter
        }
    }

    private void enrollCourse(int row) {
        String courseCode = (String) tblCourses.getValueAt(row, 0);
        String buttonText = (String) tblCourses.getValueAt(row, 7);

        if (buttonText.equals("Full")) {
            JOptionPane.showMessageDialog(this,
                    "This course is full. No seats available.",
                    "Enrollment Failed", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Do you want to enroll in " + courseCode + "?",
                "Confirm Enrollment",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try (MongoClient mongoClient = MongoClients.create("mongodb://localhost:27017")) {
                MongoDatabase database = mongoClient.getDatabase("jv");
                MongoCollection<Document> courses = database.getCollection("courses");
                MongoCollection<Document> enrollments = database.getCollection("enrollments");

                // Get course
                Document course = courses.find(new Document("courseCode", courseCode)).first();

                if (course != null) {
                    int currentEnrolled = course.getInteger("currentEnrolled", 0);
                    int maxCapacity = course.getInteger("maxCapacity", 0);

                    if (currentEnrolled >= maxCapacity) {
                        JOptionPane.showMessageDialog(this,
                                "Course is now full!",
                                "Enrollment Failed", JOptionPane.WARNING_MESSAGE);
                        return;
                    }

                    // Create enrollment
                    Document enrollment = new Document()
                            .append("userId", new ObjectId(userId))
                            .append("courseId", course.getObjectId("_id"))
                            .append("semester", "Spring 2025")
                            .append("enrollmentDate", new Date())
                            .append("status", "active")
                            .append("grade", null);

                    enrollments.insertOne(enrollment);

                    // Update course enrollment count
                    courses.updateOne(
                            new Document("_id", course.getObjectId("_id")),
                            new Document("$inc", new Document("currentEnrolled", 1))
                    );

                    JOptionPane.showMessageDialog(this,
                            "Successfully enrolled in " + courseCode + "!",
                            "Enrollment Successful", JOptionPane.INFORMATION_MESSAGE);

                    loadCourses();
                }

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Error enrolling in course: " + e.getMessage(),
                        "Enrollment Error", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    private void backToDashboard() {
        StudentDashboard dashboard = new StudentDashboard(userId, username);
        dashboard.setVisible(true);
        this.dispose();
    }

    // Button Renderer
    class EnrollButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public EnrollButtonRenderer() {
            setOpaque(true);
        }

        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            String text = (value == null) ? "" : value.toString();
            setText(text);

            if (text.equals("Full")) {
                setBackground(new Color(149, 165, 166));
                setEnabled(false);
            } else {
                setBackground(new Color(46, 204, 113));
                setEnabled(true);
            }

            setForeground(Color.WHITE);
            setFont(new Font("Arial", Font.BOLD, 12));
            return this;
        }
    }

    // Button Editor
    class EnrollButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private String label;
        private boolean isPushed;
        private int selectedRow;

        public EnrollButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }

        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            label = (value == null) ? "" : value.toString();
            button.setText(label);

            if (label.equals("Full")) {
                button.setBackground(new Color(149, 165, 166));
                button.setEnabled(false);
            } else {
                button.setBackground(new Color(46, 204, 113));
                button.setEnabled(true);
            }

            button.setForeground(Color.WHITE);
            button.setFont(new Font("Arial", Font.BOLD, 12));
            isPushed = true;
            selectedRow = row;
            return button;
        }

        public Object getCellEditorValue() {
            if (isPushed && !label.equals("Full")) {
                enrollCourse(selectedRow);
            }
            isPushed = false;
            return label;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new CourseBrowser("", "").setVisible(true);
        });
    }
}