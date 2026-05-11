package school;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import org.bson.Document;
import org.bson.types.ObjectId;
import com.mongodb.client.*;
import java.util.ArrayList;
import java.util.Date;

public class AdminPanel extends JFrame {

    private String adminId;
    private String adminName;
    private JTabbedPane tabbedPane;

    // Course Management Components
    private JTable tblCourses;
    private DefaultTableModel courseModel;
    private JTextField txtCourseCode, txtCourseName, txtCredits;
    private JTextField txtMaxCapacity, txtScheduleTime, txtPrerequisites, txtDescription;
    private JComboBox<String> cmbSemester;
    private JComboBox<String> cmbTeacher;

    // Semester Management Components
    private JTable tblSemesters;
    private DefaultTableModel semesterModel;
    private JTextField txtSemesterName, txtStartDate, txtEndDate, txtRegStart, txtRegEnd;
    private JCheckBox chkActive;

    // Teacher Management Components
    private JTable tblTeachers;
    private DefaultTableModel teacherModel;
    private JTextField txtTeacherFirstName, txtTeacherLastName, txtTeacherEmail, txtDepartment, txtPhone;

    // Enrollment Management Components
    private JTable tblEnrollments;
    private DefaultTableModel enrollmentModel;

    // Reports Components
    private JTextArea txtReportArea;

    public AdminPanel(String adminId, String adminName) {
        this.adminId = adminId;
        this.adminName = adminName;
        initComponents();
        loadCourses();
        loadEnrollments();
        loadSemesters();
        loadTeachers();
    }

    private void initComponents() {
        setTitle("Admin Panel - Course Enrollment System");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(231, 76, 60));
        headerPanel.setPreferredSize(new Dimension(1200, 70));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel lblTitle = new JLabel("Administrator Dashboard");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle, BorderLayout.WEST);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setBackground(new Color(231, 76, 60));

        JLabel lblWelcome = new JLabel("Welcome, " + adminName);
        lblWelcome.setFont(new Font("Arial", Font.BOLD, 14));
        lblWelcome.setForeground(Color.WHITE);
        btnPanel.add(lblWelcome);

        JButton btnLogout = new JButton("Logout");
        btnLogout.setFont(new Font("Arial", Font.BOLD, 14));
        btnLogout.setBackground(new Color(192, 57, 43));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.addActionListener(e -> logout());
        btnPanel.add(btnLogout);

        headerPanel.add(btnPanel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // Tabbed Pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 14));

        // Add tabs
        tabbedPane.addTab("ðŸ“š Course Management", createCourseManagementPanel());
        tabbedPane.addTab("ðŸ“… Semester Management", createSemesterManagementPanel());
        tabbedPane.addTab("ðŸ‘¨â€ðŸ« Teacher Management", createTeacherManagementPanel());
        tabbedPane.addTab("ðŸ“ Enrollment Management", createEnrollmentManagementPanel());
        tabbedPane.addTab("ðŸ‘¥ User Management", createUserManagementPanel());
        tabbedPane.addTab("ðŸ“Š Reports", createReportsPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    // === COURSE MANAGEMENT PANEL ===
    private JPanel createCourseManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Top Panel - Add/Edit Course Form
        JPanel formPanel = new JPanel(new GridLayout(5, 4, 10, 10));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(52, 73, 94), 2),
                "Course Details",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 16),
                new Color(52, 73, 94)
        ));

        // Row 1
        formPanel.add(new JLabel("Course Code:"));
        txtCourseCode = new JTextField();
        txtCourseCode.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(txtCourseCode);

        formPanel.add(new JLabel("Course Name:"));
        txtCourseName = new JTextField();
        txtCourseName.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(txtCourseName);

        // Row 2
        formPanel.add(new JLabel("Assign Teacher:"));
        cmbTeacher = new JComboBox<>();
        cmbTeacher.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(cmbTeacher);

        formPanel.add(new JLabel("Credits:"));
        txtCredits = new JTextField();
        txtCredits.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(txtCredits);

        // Row 3
        formPanel.add(new JLabel("Select Semester:"));
        cmbSemester = new JComboBox<>();
        cmbSemester.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(cmbSemester);

        formPanel.add(new JLabel("Max Capacity:"));
        txtMaxCapacity = new JTextField();
        txtMaxCapacity.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(txtMaxCapacity);

        // Row 4
        formPanel.add(new JLabel("Schedule Time:"));
        txtScheduleTime = new JTextField();
        txtScheduleTime.setFont(new Font("Arial", Font.PLAIN, 14));
        txtScheduleTime.setToolTipText("e.g., Mon/Wed 10:00-11:30");
        formPanel.add(txtScheduleTime);

        formPanel.add(new JLabel("Prerequisites:"));
        txtPrerequisites = new JTextField();
        txtPrerequisites.setFont(new Font("Arial", Font.PLAIN, 14));
        txtPrerequisites.setToolTipText("Comma-separated, e.g., CS101,MATH100");
        formPanel.add(txtPrerequisites);

        // Row 5
        formPanel.add(new JLabel("Description:"));
        txtDescription = new JTextField();
        txtDescription.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(txtDescription);

        formPanel.add(new JLabel("")); // Empty cell
        formPanel.add(new JLabel("")); // Empty cell

        /* panel.add(formPanel, BorderLayout.NORTH); */

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JButton btnAddCourse = new JButton("Add Course");
        btnAddCourse.setFont(new Font("Arial", Font.BOLD, 14));
        btnAddCourse.setBackground(new Color(46, 204, 113));
        btnAddCourse.setForeground(Color.WHITE);
        btnAddCourse.setFocusPainted(false);
        btnAddCourse.setPreferredSize(new Dimension(120, 35));
        btnAddCourse.addActionListener(e -> addCourse());
        btnPanel.add(btnAddCourse);

        JButton btnUpdateCourse = new JButton("Update Course");
        btnUpdateCourse.setFont(new Font("Arial", Font.BOLD, 14));
        btnUpdateCourse.setBackground(new Color(52, 152, 219));
        btnUpdateCourse.setForeground(Color.WHITE);
        btnUpdateCourse.setFocusPainted(false);
        btnUpdateCourse.setPreferredSize(new Dimension(140, 35));
        btnUpdateCourse.addActionListener(e -> updateCourse());
        btnPanel.add(btnUpdateCourse);

        JButton btnDeleteCourse = new JButton("Delete Course");
        btnDeleteCourse.setFont(new Font("Arial", Font.BOLD, 14));
        btnDeleteCourse.setBackground(new Color(231, 76, 60));
        btnDeleteCourse.setForeground(Color.WHITE);
        btnDeleteCourse.setFocusPainted(false);
        btnDeleteCourse.setPreferredSize(new Dimension(140, 35));
        btnDeleteCourse.addActionListener(e -> deleteCourse());
        btnPanel.add(btnDeleteCourse);

        JButton btnClearForm = new JButton("Clear Form");
        btnClearForm.setFont(new Font("Arial", Font.BOLD, 14));
        btnClearForm.setBackground(new Color(149, 165, 166));
        btnClearForm.setForeground(Color.WHITE);
        btnClearForm.setFocusPainted(false);
        btnClearForm.setPreferredSize(new Dimension(120, 35));
        btnClearForm.addActionListener(e -> clearCourseForm());
        btnPanel.add(btnClearForm);

        JButton btnRefresh = new JButton("ðŸ”„ Refresh");
        btnRefresh.setFont(new Font("Arial", Font.BOLD, 14));
        btnRefresh.setBackground(new Color(155, 89, 182));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFocusPainted(false);
        btnRefresh.setPreferredSize(new Dimension(120, 35));
        btnRefresh.addActionListener(e -> {
            loadCourses();
            loadSemestersToComboBox();
            loadTeachersToComboBox();
        });
        btnPanel.add(btnRefresh);

        /* panel.add(btnPanel, BorderLayout.CENTER); */
        JPanel topPanel = new JPanel(new BorderLayout(0, 10));
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        topPanel.add(formPanel, BorderLayout.NORTH);
        topPanel.add(btnPanel, BorderLayout.CENTER);
        panel.add(topPanel, BorderLayout.NORTH);

        // Table Panel
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(52, 73, 94), 2),
                "All Courses",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 16),
                new Color(52, 73, 94)
        ));

        String[] columns = {"ID", "Code", "Name", "Teacher", "Credits", "Semester", "Enrolled/Capacity", "Schedule"};
        courseModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblCourses = new JTable(courseModel);
        tblCourses.setRowHeight(30);
        tblCourses.setFont(new Font("Arial", Font.PLAIN, 13));
        tblCourses.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        tblCourses.getTableHeader().setBackground(new Color(52, 73, 94));
        tblCourses.getTableHeader().setForeground(Color.WHITE);
        tblCourses.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Add click listener to populate form
        tblCourses.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = tblCourses.getSelectedRow();
                if (row >= 0) {
                    populateCourseForm(row);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tblCourses);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        panel.add(tablePanel, BorderLayout.SOUTH);

        // Load initial data
        loadSemestersToComboBox();
        loadTeachersToComboBox();

        return panel;
    }

    // === SEMESTER MANAGEMENT PANEL ===
    private JPanel createSemesterManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Form Panel
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(52, 73, 94), 2),
                "Add New Semester",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 16),
                new Color(52, 73, 94)
        ));

        formPanel.add(new JLabel("Semester Name:"));
        txtSemesterName = new JTextField();
        txtSemesterName.setFont(new Font("Arial", Font.PLAIN, 14));
        txtSemesterName.setToolTipText("e.g., Spring 2025, Fall 2025");
        formPanel.add(txtSemesterName);

        formPanel.add(new JLabel("Start Date:"));
        txtStartDate = new JTextField();
        txtStartDate.setFont(new Font("Arial", Font.PLAIN, 14));
        txtStartDate.setToolTipText("Format: YYYY-MM-DD");
        formPanel.add(txtStartDate);

        formPanel.add(new JLabel("End Date:"));
        txtEndDate = new JTextField();
        txtEndDate.setFont(new Font("Arial", Font.PLAIN, 14));
        txtEndDate.setToolTipText("Format: YYYY-MM-DD");
        formPanel.add(txtEndDate);

        formPanel.add(new JLabel("Registration Start:"));
        txtRegStart = new JTextField();
        txtRegStart.setFont(new Font("Arial", Font.PLAIN, 14));
        txtRegStart.setToolTipText("Format: YYYY-MM-DD");
        formPanel.add(txtRegStart);

        formPanel.add(new JLabel("Registration End:"));
        txtRegEnd = new JTextField();
        txtRegEnd.setFont(new Font("Arial", Font.PLAIN, 14));
        txtRegEnd.setToolTipText("Format: YYYY-MM-DD");
        formPanel.add(txtRegEnd);

        formPanel.add(new JLabel("Active:"));
        chkActive = new JCheckBox("Set as Active Semester");
        chkActive.setFont(new Font("Arial", Font.PLAIN, 14));
        chkActive.setBackground(Color.WHITE);
        chkActive.setSelected(true);
        formPanel.add(chkActive);

        /* panel.add(formPanel, BorderLayout.NORTH); */

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JButton btnAddSemester = new JButton("Add Semester");
        btnAddSemester.setFont(new Font("Arial", Font.BOLD, 14));
        btnAddSemester.setBackground(new Color(46, 204, 113));
        btnAddSemester.setForeground(Color.WHITE);
        btnAddSemester.setFocusPainted(false);
        btnAddSemester.setPreferredSize(new Dimension(140, 35));
        btnAddSemester.addActionListener(e -> addSemester());
        btnPanel.add(btnAddSemester);

        JButton btnClear = new JButton("Clear Form");
        btnClear.setFont(new Font("Arial", Font.BOLD, 14));
        btnClear.setBackground(new Color(149, 165, 166));
        btnClear.setForeground(Color.WHITE);
        btnClear.setFocusPainted(false);
        btnClear.setPreferredSize(new Dimension(120, 35));
        btnClear.addActionListener(e -> clearSemesterForm());
        btnPanel.add(btnClear);

        JButton btnRefresh = new JButton("ðŸ”„ Refresh");
        btnRefresh.setFont(new Font("Arial", Font.BOLD, 14));
        btnRefresh.setBackground(new Color(155, 89, 182));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFocusPainted(false);
        btnRefresh.setPreferredSize(new Dimension(120, 35));
        btnRefresh.addActionListener(e -> loadSemesters());
        btnPanel.add(btnRefresh);

        /* /* panel.add(btnPanel, BorderLayout.CENTER); */
        JPanel topPanel = new JPanel(new BorderLayout(0, 10));
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        topPanel.add(formPanel, BorderLayout.NORTH);
        topPanel.add(btnPanel, BorderLayout.CENTER);
        panel.add(topPanel, BorderLayout.NORTH);
        /* JPanel topPanel = new JPanel(new BorderLayout(0, 10)); */
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        topPanel.add(formPanel, BorderLayout.NORTH);
        topPanel.add(btnPanel, BorderLayout.CENTER);
        panel.add(topPanel, BorderLayout.NORTH);

        // Table Panel
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(52, 73, 94), 2),
                "All Semesters",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 16),
                new Color(52, 73, 94)
        ));

        String[] columns = {"ID", "Semester Name", "Start Date", "End Date", "Reg Start", "Reg End", "Active"};
        semesterModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblSemesters = new JTable(semesterModel);
        tblSemesters.setRowHeight(30);
        tblSemesters.setFont(new Font("Arial", Font.PLAIN, 13));
        tblSemesters.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        tblSemesters.getTableHeader().setBackground(new Color(52, 73, 94));
        tblSemesters.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(tblSemesters);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        JPanel deleteBtnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        deleteBtnPanel.setBackground(Color.WHITE);
        deleteBtnPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JButton btnDeleteSemester = new JButton("Delete Selected Semester");
        btnDeleteSemester.setFont(new Font("Arial", Font.BOLD, 14));
        btnDeleteSemester.setBackground(new Color(231, 76, 60));
        btnDeleteSemester.setForeground(Color.WHITE);
        btnDeleteSemester.setFocusPainted(false);
        btnDeleteSemester.setPreferredSize(new Dimension(200, 35));
        btnDeleteSemester.addActionListener(e -> deleteSemester());
        deleteBtnPanel.add(btnDeleteSemester);

        tablePanel.add(deleteBtnPanel, BorderLayout.SOUTH);
        panel.add(tablePanel, BorderLayout.SOUTH);

        return panel;
    }

    // === TEACHER MANAGEMENT PANEL ===
    private JPanel createTeacherManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Form Panel
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(52, 73, 94), 2),
                "Add New Teacher",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 16),
                new Color(52, 73, 94)
        ));

        formPanel.add(new JLabel("First Name:"));
        txtTeacherFirstName = new JTextField();
        txtTeacherFirstName.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(txtTeacherFirstName);

        formPanel.add(new JLabel("Last Name:"));
        txtTeacherLastName = new JTextField();
        txtTeacherLastName.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(txtTeacherLastName);

        formPanel.add(new JLabel("Email:"));
        txtTeacherEmail = new JTextField();
        txtTeacherEmail.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(txtTeacherEmail);

        formPanel.add(new JLabel("Department:"));
        txtDepartment = new JTextField();
        txtDepartment.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(txtDepartment);

        formPanel.add(new JLabel("Phone:"));
        txtPhone = new JTextField();
        txtPhone.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(txtPhone);

        /* panel.add(formPanel, BorderLayout.NORTH); */


        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JButton btnAddTeacher = new JButton("Add Teacher");
        btnAddTeacher.setFont(new Font("Arial", Font.BOLD, 14));
        btnAddTeacher.setBackground(new Color(46, 204, 113));
        btnAddTeacher.setForeground(Color.WHITE);
        btnAddTeacher.setFocusPainted(false);
        btnAddTeacher.setPreferredSize(new Dimension(140, 35));
        btnAddTeacher.addActionListener(e -> addTeacher());
        btnPanel.add(btnAddTeacher);

        JButton btnClear = new JButton("Clear Form");
        btnClear.setFont(new Font("Arial", Font.BOLD, 14));
        btnClear.setBackground(new Color(149, 165, 166));
        btnClear.setForeground(Color.WHITE);
        btnClear.setFocusPainted(false);
        btnClear.setPreferredSize(new Dimension(120, 35));
        btnClear.addActionListener(e -> clearTeacherForm());
        btnPanel.add(btnClear);

        JButton btnRefresh = new JButton("ðŸ”„ Refresh");
        btnRefresh.setFont(new Font("Arial", Font.BOLD, 14));
        btnRefresh.setBackground(new Color(155, 89, 182));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFocusPainted(false);
        btnRefresh.setPreferredSize(new Dimension(120, 35));
        btnRefresh.addActionListener(e -> loadTeachers());
        btnPanel.add(btnRefresh);

        /* panel.add(btnPanel, BorderLayout.CENTER); */
        JPanel topPanel = new JPanel(new BorderLayout(0, 10));
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        topPanel.add(formPanel, BorderLayout.NORTH);
        topPanel.add(btnPanel, BorderLayout.CENTER);
        panel.add(topPanel, BorderLayout.NORTH);
//        JPanel topPanel = new JPanel(new BorderLayout(0, 10));
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        topPanel.add(formPanel, BorderLayout.NORTH);
        topPanel.add(btnPanel, BorderLayout.CENTER);
        panel.add(topPanel, BorderLayout.NORTH);
//        JPanel topPanel = new JPanel(new BorderLayout(0, 10));
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        topPanel.add(formPanel, BorderLayout.NORTH);
        topPanel.add(btnPanel, BorderLayout.CENTER);
        panel.add(topPanel, BorderLayout.NORTH);

        // Table Panel
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(52, 73, 94), 2),
                "All Teachers",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 16),
                new Color(52, 73, 94)
        ));

        String[] columns = {"ID", "Name", "Email", "Department", "Phone", "Courses Assigned"};
        teacherModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblTeachers = new JTable(teacherModel);
        tblTeachers.setRowHeight(30);
        tblTeachers.setFont(new Font("Arial", Font.PLAIN, 13));
        tblTeachers.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        tblTeachers.getTableHeader().setBackground(new Color(52, 73, 94));
        tblTeachers.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(tblTeachers);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        // Delete button - FIXED: Now properly visible
        JPanel deleteBtnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        deleteBtnPanel.setBackground(Color.WHITE);
        deleteBtnPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JButton btnDeleteTeacher = new JButton("Delete Selected Teacher");
        btnDeleteTeacher.setFont(new Font("Arial", Font.BOLD, 14));
        btnDeleteTeacher.setBackground(new Color(231, 76, 60));
        btnDeleteTeacher.setForeground(Color.WHITE);
        btnDeleteTeacher.setFocusPainted(false);
        btnDeleteTeacher.setPreferredSize(new Dimension(200, 35));
        btnDeleteTeacher.addActionListener(e -> deleteTeacher());
        deleteBtnPanel.add(btnDeleteTeacher);

        tablePanel.add(deleteBtnPanel, BorderLayout.SOUTH);
        panel.add(tablePanel, BorderLayout.SOUTH);

        return panel;
    }

    
    // === ENROLLMENT MANAGEMENT PANEL ===
    private JPanel createEnrollmentManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Top Panel with filters
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        filterPanel.setBackground(new Color(236, 240, 241));
        filterPanel.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199)));

        JLabel lblFilter = new JLabel("Filter by:");
        lblFilter.setFont(new Font("Arial", Font.BOLD, 14));
        filterPanel.add(lblFilter);

        JComboBox<String> cmbFilterSemester = new JComboBox<>(new String[] {
                "All Semesters", "Spring 2025", "Fall 2024"
        });
        cmbFilterSemester.setFont(new Font("Arial", Font.PLAIN, 14));
        filterPanel.add(cmbFilterSemester);

        JComboBox<String> cmbFilterStatus = new JComboBox<>(new String[] {
                "All Status", "active", "completed", "dropped"
        });
        cmbFilterStatus.setFont(new Font("Arial", Font.PLAIN, 14));
        filterPanel.add(cmbFilterStatus);

        JButton btnFilterApply = new JButton("Apply Filter");
        btnFilterApply.setFont(new Font("Arial", Font.BOLD, 13));
        btnFilterApply.setBackground(new Color(52, 152, 219));
        btnFilterApply.setForeground(Color.WHITE);
        btnFilterApply.setFocusPainted(false);
        btnFilterApply.setPreferredSize(new Dimension(120, 30));
        btnFilterApply.addActionListener(e -> loadEnrollments());
        filterPanel.add(btnFilterApply);

        JButton btnClearFilters = new JButton("Clear Filters");
        btnClearFilters.setFont(new Font("Arial", Font.BOLD, 13));
        btnClearFilters.setBackground(new Color(149, 165, 166));
        btnClearFilters.setForeground(Color.WHITE);
        btnClearFilters.setFocusPainted(false);
        btnClearFilters.setPreferredSize(new Dimension(130, 30));
        btnClearFilters.addActionListener(e -> clearEnrollmentFilters(cmbFilterSemester, cmbFilterStatus));
        filterPanel.add(btnClearFilters);

        panel.add(filterPanel, BorderLayout.NORTH);

        // Table Panel
        String[] columns = {"Enrollment ID", "Student Name", "Username", "Course Code", "Course Name", "Semester", "Grade", "Score", "Enrollment Date", "Status"};
        enrollmentModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblEnrollments = new JTable(enrollmentModel);
        tblEnrollments.setRowHeight(30);
        tblEnrollments.setFont(new Font("Arial", Font.PLAIN, 13));
        tblEnrollments.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        tblEnrollments.getTableHeader().setBackground(new Color(52, 73, 94));
        tblEnrollments.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(tblEnrollments);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Button Panel
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JButton btnAddEnrollment = new JButton("Add Enrollment");
        btnAddEnrollment.setFont(new Font("Arial", Font.BOLD, 14));
        btnAddEnrollment.setBackground(new Color(46, 204, 113));
        btnAddEnrollment.setForeground(Color.WHITE);
        btnAddEnrollment.setFocusPainted(false);
        btnAddEnrollment.setPreferredSize(new Dimension(160, 35));
        btnAddEnrollment.addActionListener(e -> addEnrollment());
        btnPanel.add(btnAddEnrollment);

        JButton btnDeleteEnrollment = new JButton("Delete Enrollment");
        btnDeleteEnrollment.setFont(new Font("Arial", Font.BOLD, 14));
        btnDeleteEnrollment.setBackground(new Color(231, 76, 60));
        btnDeleteEnrollment.setForeground(Color.WHITE);
        btnDeleteEnrollment.setFocusPainted(false);
        btnDeleteEnrollment.setPreferredSize(new Dimension(180, 35));
        btnDeleteEnrollment.addActionListener(e -> deleteEnrollment());
        btnPanel.add(btnDeleteEnrollment);

        JButton btnDropEnrollment = new JButton("Drop Enrollment");
        btnDropEnrollment.setFont(new Font("Arial", Font.BOLD, 14));
        btnDropEnrollment.setBackground(new Color(241, 196, 15));
        btnDropEnrollment.setForeground(Color.WHITE);
        btnDropEnrollment.setFocusPainted(false);
        btnDropEnrollment.setPreferredSize(new Dimension(180, 35));
        btnDropEnrollment.addActionListener(e -> dropEnrollment());
        btnPanel.add(btnDropEnrollment);

        JButton btnViewDetails = new JButton("View Student Details");
        btnViewDetails.setFont(new Font("Arial", Font.BOLD, 14));
        btnViewDetails.setBackground(new Color(52, 152, 219));
        btnViewDetails.setForeground(Color.WHITE);
        btnViewDetails.setFocusPainted(false);
        btnViewDetails.setPreferredSize(new Dimension(180, 35));
        btnViewDetails.addActionListener(e -> viewStudentDetails());
        btnPanel.add(btnViewDetails);

        JButton btnAssignGrade = new JButton("📝 Assign Grade");
        btnAssignGrade.setFont(new Font("Arial", Font.BOLD, 14));
        btnAssignGrade.setBackground(new Color(155, 89, 182));
        btnAssignGrade.setForeground(Color.WHITE);
        btnAssignGrade.setFocusPainted(false);
        btnAssignGrade.setPreferredSize(new Dimension(150, 35));
        btnAssignGrade.addActionListener(e -> assignGrade());
        btnPanel.add(btnAssignGrade);

        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }


    // === USER MANAGEMENT PANEL ===
    private JPanel createUserManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblTitle = new JLabel("User Management");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        panel.add(lblTitle, BorderLayout.NORTH);

        // Table for users
        String[] columns = {"User ID", "Username", "Name", "Email", "Role", "Created Date"};
        DefaultTableModel userModel = new DefaultTableModel(columns, 0);
        JTable tblUsers = new JTable(userModel);
        tblUsers.setRowHeight(30);
        tblUsers.setFont(new Font("Arial", Font.PLAIN, 13));
        tblUsers.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        tblUsers.getTableHeader().setBackground(new Color(52, 73, 94));
        tblUsers.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(tblUsers);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Button Panel - FIXED: Now properly visible
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JButton btnRefresh = new JButton("ðŸ”„ Refresh");
        btnRefresh.setFont(new Font("Arial", Font.BOLD, 14));
        btnRefresh.setBackground(new Color(155, 89, 182));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFocusPainted(false);
        btnRefresh.setPreferredSize(new Dimension(120, 35));
        btnRefresh.addActionListener(e -> loadUsers(userModel));
        btnPanel.add(btnRefresh);

        JButton btnDeleteUser = new JButton("Delete Selected User");
        btnDeleteUser.setFont(new Font("Arial", Font.BOLD, 14));
        btnDeleteUser.setBackground(new Color(231, 76, 60));
        btnDeleteUser.setForeground(Color.WHITE);
        btnDeleteUser.setFocusPainted(false);
        btnDeleteUser.setPreferredSize(new Dimension(180, 35));
        btnDeleteUser.addActionListener(e -> {
            int row = tblUsers.getSelectedRow();
            if (row >= 0) {
                String userId = (String) userModel.getValueAt(row, 0);
                deleteUser(userId, userModel);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a user to delete!");
            }
        });
        btnPanel.add(btnDeleteUser);

        panel.add(btnPanel, BorderLayout.SOUTH);

        // Load users
        loadUsers(userModel);

        return panel;
    }

    // === REPORTS PANEL ===
    private JPanel createReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Button Panel - FIXED: Now properly visible
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JButton btnEnrollmentStats = new JButton("ðŸ“Š Enrollment Statistics");
        btnEnrollmentStats.setFont(new Font("Arial", Font.BOLD, 14));
        btnEnrollmentStats.setBackground(new Color(46, 204, 113));
        btnEnrollmentStats.setForeground(Color.WHITE);
        btnEnrollmentStats.setFocusPainted(false);
        btnEnrollmentStats.setPreferredSize(new Dimension(200, 35));
        btnEnrollmentStats.addActionListener(e -> generateEnrollmentStats());
        btnPanel.add(btnEnrollmentStats);

        JButton btnCourseReport = new JButton("ðŸ“š Course Report");
        btnCourseReport.setFont(new Font("Arial", Font.BOLD, 14));
        btnCourseReport.setBackground(new Color(52, 152, 219));
        btnCourseReport.setForeground(Color.WHITE);
        btnCourseReport.setFocusPainted(false);
        btnCourseReport.setPreferredSize(new Dimension(150, 35));
        btnCourseReport.addActionListener(e -> generateCourseReport());
        btnPanel.add(btnCourseReport);

        JButton btnStudentReport = new JButton("ðŸ‘¥ Student Report");
        btnStudentReport.setFont(new Font("Arial", Font.BOLD, 14));
        btnStudentReport.setBackground(new Color(155, 89, 182));
        btnStudentReport.setForeground(Color.WHITE);
        btnStudentReport.setFocusPainted(false);
        btnStudentReport.setPreferredSize(new Dimension(150, 35));
        btnStudentReport.addActionListener(e -> generateStudentReport());
        btnPanel.add(btnStudentReport);

        JButton btnClearReport = new JButton("Clear");
        btnClearReport.setFont(new Font("Arial", Font.BOLD, 14));
        btnClearReport.setBackground(new Color(149, 165, 166));
        btnClearReport.setForeground(Color.WHITE);
        btnClearReport.setFocusPainted(false);
        btnClearReport.setPreferredSize(new Dimension(100, 35));
        btnClearReport.addActionListener(e -> txtReportArea.setText(""));
        btnPanel.add(btnClearReport);

        panel.add(btnPanel, BorderLayout.NORTH);

        // Text Area for reports
        txtReportArea = new JTextArea();
        txtReportArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        txtReportArea.setEditable(false);
        txtReportArea.setLineWrap(true);
        txtReportArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(txtReportArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 2));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // === DATABASE CONNECTION METHOD ===
    private MongoDatabase getDatabase() {
        try {
            MongoClient mongoClient = MongoClients.create("mongodb://localhost:27017");
            return mongoClient.getDatabase("jv");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Database connection failed: " + e.getMessage());
            return null;
        }
    }

    // === COURSE MANAGEMENT METHODS ===
    private void loadSemestersToComboBox() {
        cmbSemester.removeAllItems();
        try {
            MongoDatabase database = getDatabase();
            if (database != null) {
                MongoCollection<Document> semesters = database.getCollection("semesters");

                for (Document semester : semesters.find()) {
                    cmbSemester.addItem(semester.getString("name"));
                }

                if (cmbSemester.getItemCount() == 0) {
                    cmbSemester.addItem("Spring 2025");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadTeachersToComboBox() {
        cmbTeacher.removeAllItems();
        try {
            MongoDatabase database = getDatabase();
            if (database != null) {
                MongoCollection<Document> teachers = database.getCollection("teachers");

                for (Document teacher : teachers.find()) {
                    String teacherName = teacher.getString("firstName") + " " + teacher.getString("lastName");
                    cmbTeacher.addItem(teacherName);
                }

                if (cmbTeacher.getItemCount() == 0) {
                    cmbTeacher.addItem("No Teachers Available");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadCourses() {
        try {
            MongoDatabase database = getDatabase();
            if (database != null) {
                MongoCollection<Document> courses = database.getCollection("courses");

                courseModel.setRowCount(0);

                for (Document course : courses.find()) {
                    courseModel.addRow(new Object[] {
                            course.getObjectId("_id").toString(),
                            course.getString("courseCode"),
                            course.getString("courseName"),
                            course.getString("instructor"),
                            course.getInteger("credits"),
                            course.getString("semester"),
                            course.getInteger("currentEnrolled", 0) + "/" + course.getInteger("maxCapacity"),
                            course.get("schedule", Document.class) != null ?
                                    course.get("schedule", Document.class).getString("time") : "TBA"
                    });
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading courses: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void addCourse() {
        try {
            // Validate inputs
            if (txtCourseCode.getText().trim().isEmpty() || txtCourseName.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in Course Code and Course Name!");
                return;
            }

            MongoDatabase database = getDatabase();
            if (database == null) return;

            MongoCollection<Document> courses = database.getCollection("courses");

            // Parse prerequisites
            ArrayList<String> prereqList = new ArrayList<>();
            String prereqs = txtPrerequisites.getText().trim();
            if (!prereqs.isEmpty()) {
                for (String p : prereqs.split(",")) {
                    prereqList.add(p.trim());
                }
            }

            // Create schedule document
            Document schedule = new Document()
                    .append("time", txtScheduleTime.getText().trim())
                    .append("days", new ArrayList<String>())
                    .append("room", "TBA");

            // Create course document
            Document courseDoc = new Document()
                    .append("courseCode", txtCourseCode.getText().trim())
                    .append("courseName", txtCourseName.getText().trim())
                    .append("instructor", cmbTeacher.getSelectedItem().toString())
                    .append("credits", Integer.parseInt(txtCredits.getText().trim()))
                    .append("semester", cmbSemester.getSelectedItem().toString())
                    .append("maxCapacity", Integer.parseInt(txtMaxCapacity.getText().trim()))
                    .append("currentEnrolled", 0)
                    .append("schedule", schedule)
                    .append("prerequisites", prereqList)
                    .append("isActive", true)
                    .append("description", txtDescription.getText().trim())
                    .append("createdAt", new Date());

            courses.insertOne(courseDoc);

            JOptionPane.showMessageDialog(this, "Course added successfully!");
            clearCourseForm();
            loadCourses();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for Credits and Max Capacity!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error adding course: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void updateCourse() {
        int row = tblCourses.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a course to update!");
            return;
        }

        try {
            String courseId = (String) courseModel.getValueAt(row, 0);

            MongoDatabase database = getDatabase();
            if (database == null) return;

            MongoCollection<Document> courses = database.getCollection("courses");

            // Parse prerequisites
            ArrayList<String> prereqList = new ArrayList<>();
            String prereqs = txtPrerequisites.getText().trim();
            if (!prereqs.isEmpty()) {
                for (String p : prereqs.split(",")) {
                    prereqList.add(p.trim());
                }
            }

            // Create schedule document
            Document schedule = new Document()
                    .append("time", txtScheduleTime.getText().trim())
                    .append("days", new ArrayList<String>())
                    .append("room", "TBA");

            // Update document
            Document updateDoc = new Document("$set", new Document()
                    .append("courseCode", txtCourseCode.getText().trim())
                    .append("courseName", txtCourseName.getText().trim())
                    .append("instructor", cmbTeacher.getSelectedItem().toString())
                    .append("credits", Integer.parseInt(txtCredits.getText().trim()))
                    .append("semester", cmbSemester.getSelectedItem().toString())
                    .append("maxCapacity", Integer.parseInt(txtMaxCapacity.getText().trim()))
                    .append("schedule", schedule)
                    .append("prerequisites", prereqList)
                    .append("description", txtDescription.getText().trim())
            );

            courses.updateOne(
                    new Document("_id", new ObjectId(courseId)),
                    updateDoc
            );

            JOptionPane.showMessageDialog(this, "Course updated successfully!");
            clearCourseForm();
            loadCourses();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error updating course: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void deleteCourse() {
        int row = tblCourses.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a course to delete!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this course?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                String courseId = (String) courseModel.getValueAt(row, 0);

                MongoDatabase database = getDatabase();
                if (database == null) return;

                MongoCollection<Document> courses = database.getCollection("courses");

                courses.deleteOne(new Document("_id", new ObjectId(courseId)));

                JOptionPane.showMessageDialog(this, "Course deleted successfully!");
                clearCourseForm();
                loadCourses();

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error deleting course: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private void populateCourseForm(int row) {
        txtCourseCode.setText((String) courseModel.getValueAt(row, 1));
        txtCourseName.setText((String) courseModel.getValueAt(row, 2));
        cmbTeacher.setSelectedItem(courseModel.getValueAt(row, 3));
        txtCredits.setText(courseModel.getValueAt(row, 4).toString());
        cmbSemester.setSelectedItem(courseModel.getValueAt(row, 5));

        String capacity = (String) courseModel.getValueAt(row, 6);
        String maxCap = capacity.split("/")[1];
        txtMaxCapacity.setText(maxCap);

        txtScheduleTime.setText((String) courseModel.getValueAt(row, 7));
    }

    private void clearCourseForm() {
        txtCourseCode.setText("");
        txtCourseName.setText("");
        txtCredits.setText("");
        txtMaxCapacity.setText("");
        txtScheduleTime.setText("");
        txtPrerequisites.setText("");
        txtDescription.setText("");
        if (cmbSemester.getItemCount() > 0) cmbSemester.setSelectedIndex(0);
        if (cmbTeacher.getItemCount() > 0) cmbTeacher.setSelectedIndex(0);
    }

    // === SEMESTER MANAGEMENT METHODS ===
    private void loadSemesters() {
        try {
            MongoDatabase database = getDatabase();
            if (database != null) {
                MongoCollection<Document> semesters = database.getCollection("semesters");

                semesterModel.setRowCount(0);

                for (Document semester : semesters.find()) {
                    semesterModel.addRow(new Object[] {
                            semester.getObjectId("_id").toString(),
                            semester.getString("name"),
                            semester.getDate("startDate") != null ?
                                    semester.getDate("startDate").toString().substring(0, 10) : "N/A",
                            semester.getDate("endDate") != null ?
                                    semester.getDate("endDate").toString().substring(0, 10) : "N/A",
                            semester.getDate("registrationStartDate") != null ?
                                    semester.getDate("registrationStartDate").toString().substring(0, 10) : "N/A",
                            semester.getDate("registrationEndDate") != null ?
                                    semester.getDate("registrationEndDate").toString().substring(0, 10) : "N/A",
                            semester.getBoolean("isActive") ? "Yes" : "No"
                    });
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading semesters: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void addSemester() {
        try {
            if (txtSemesterName.getText().trim().isEmpty() || txtStartDate.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in Semester Name and Start Date!");
                return;
            }

            MongoDatabase database = getDatabase();
            if (database == null) return;

            MongoCollection<Document> semesters = database.getCollection("semesters");

            // Parse dates
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");

            Document semesterDoc = new Document()
                    .append("name", txtSemesterName.getText().trim())
                    .append("startDate", sdf.parse(txtStartDate.getText().trim()))
                    .append("endDate", sdf.parse(txtEndDate.getText().trim()))
                    .append("registrationStartDate", sdf.parse(txtRegStart.getText().trim()))
                    .append("registrationEndDate", sdf.parse(txtRegEnd.getText().trim()))
                    .append("isActive", chkActive.isSelected())
                    .append("createdAt", new Date());

            semesters.insertOne(semesterDoc);

            JOptionPane.showMessageDialog(this, "Semester added successfully!");
            clearSemesterForm();
            loadSemesters();
            loadSemestersToComboBox();

        } catch (java.text.ParseException e) {
            JOptionPane.showMessageDialog(this, "Invalid date format! Use YYYY-MM-DD");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error adding semester: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void deleteSemester() {
        int row = tblSemesters.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a semester to delete!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this semester?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                String semesterId = (String) semesterModel.getValueAt(row, 0);

                MongoDatabase database = getDatabase();
                if (database == null) return;

                MongoCollection<Document> semesters = database.getCollection("semesters");

                semesters.deleteOne(new Document("_id", new ObjectId(semesterId)));

                JOptionPane.showMessageDialog(this, "Semester deleted successfully!");
                loadSemesters();
                loadSemestersToComboBox();

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error deleting semester: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private void clearSemesterForm() {
        txtSemesterName.setText("");
        txtStartDate.setText("");
        txtEndDate.setText("");
        txtRegStart.setText("");
        txtRegEnd.setText("");
        chkActive.setSelected(true);
    }

    // === TEACHER MANAGEMENT METHODS ===
    private void loadTeachers() {
        try {
            MongoDatabase database = getDatabase();
            if (database != null) {
                MongoCollection<Document> teachers = database.getCollection("teachers");
                MongoCollection<Document> courses = database.getCollection("courses");

                teacherModel.setRowCount(0);

                for (Document teacher : teachers.find()) {
                    String teacherId = teacher.getObjectId("_id").toString();
                    String fullName = teacher.getString("firstName") + " " + teacher.getString("lastName");

                    // Count courses assigned to this teacher
                    long courseCount = courses.countDocuments(new Document("instructor", fullName));

                    teacherModel.addRow(new Object[] {
                            teacherId,
                            fullName,
                            teacher.getString("email"),
                            teacher.getString("department"),
                            teacher.getString("phone"),
                            courseCount
                    });
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading teachers: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void addTeacher() {
        try {
            if (txtTeacherFirstName.getText().trim().isEmpty() || txtTeacherLastName.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in First Name and Last Name!");
                return;
            }

            MongoDatabase database = getDatabase();
            if (database == null) return;

            MongoCollection<Document> teachers = database.getCollection("teachers");

            Document teacherDoc = new Document()
                    .append("firstName", txtTeacherFirstName.getText().trim())
                    .append("lastName", txtTeacherLastName.getText().trim())
                    .append("email", txtTeacherEmail.getText().trim())
                    .append("department", txtDepartment.getText().trim())
                    .append("phone", txtPhone.getText().trim())
                    .append("createdAt", new Date());

            teachers.insertOne(teacherDoc);

            JOptionPane.showMessageDialog(this, "Teacher added successfully!");
            clearTeacherForm();
            loadTeachers();
            loadTeachersToComboBox();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error adding teacher: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void deleteTeacher() {
        int row = tblTeachers.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a teacher to delete!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this teacher?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                String teacherId = (String) teacherModel.getValueAt(row, 0);

                MongoDatabase database = getDatabase();
                if (database == null) return;

                MongoCollection<Document> teachers = database.getCollection("teachers");

                teachers.deleteOne(new Document("_id", new ObjectId(teacherId)));

                JOptionPane.showMessageDialog(this, "Teacher deleted successfully!");
                loadTeachers();
                loadTeachersToComboBox();

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error deleting teacher: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private void clearTeacherForm() {
        txtTeacherFirstName.setText("");
        txtTeacherLastName.setText("");
        txtTeacherEmail.setText("");
        txtDepartment.setText("");
        txtPhone.setText("");
    }

    // === ENROLLMENT MANAGEMENT METHODS ===
    private void loadEnrollments() {
        try {
            MongoDatabase database = getDatabase();
            if (database != null) {
                MongoCollection<Document> enrollments = database.getCollection("enrollments");
                MongoCollection<Document> users = database.getCollection("users");
                MongoCollection<Document> courses = database.getCollection("courses");

                enrollmentModel.setRowCount(0);

                for (Document enrollment : enrollments.find()) {
                    ObjectId userId = enrollment.getObjectId("userId");
                    ObjectId courseId = enrollment.getObjectId("courseId");

                    // Get user details
                    Document user = users.find(new Document("_id", userId)).first();
                    String studentName = user != null ?
                            user.getString("firstName") + " " + user.getString("lastName") : "Unknown";
                    String username = user != null ? user.getString("username") : "N/A";

                    // Get course details
                    Document course = courses.find(new Document("_id", courseId)).first();
                    String courseCode = course != null ? course.getString("courseCode") : "N/A";
                    String courseName = course != null ? course.getString("courseName") : "N/A";

                    // Get grade and score from enrollment
                    Object scoreObj = enrollment.get("score");
                    String scoreDisplay = "--";
                    if (scoreObj != null) {
                        double score = (scoreObj instanceof Integer) ? 
                            ((Integer) scoreObj).doubleValue() : (Double) scoreObj;
                        scoreDisplay = String.format("%.1f", score);
                    }

                    String grade = enrollment.getString("grade");
                    String gradeDisplay = (grade != null && !grade.isEmpty()) ? grade : "--";

                    enrollmentModel.addRow(new Object[] {
                            enrollment.getObjectId("_id").toString(),
                            studentName,
                            username,
                            courseCode,
                            courseName,
                            enrollment.getString("semester"),
                            gradeDisplay,
                            scoreDisplay,
                            enrollment.getDate("enrollmentDate") != null ?
                                    enrollment.getDate("enrollmentDate").toString() : "N/A",
                            enrollment.getString("status")
                    });
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading enrollments: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void dropEnrollment() {
        int row = tblEnrollments.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an enrollment to drop!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to drop this enrollment?",
                "Confirm Drop",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                String enrollmentId = (String) enrollmentModel.getValueAt(row, 0);

                MongoDatabase database = getDatabase();
                if (database == null) return;

                MongoCollection<Document> enrollments = database.getCollection("enrollments");

                // Update status to dropped
                enrollments.updateOne(
                        new Document("_id", new ObjectId(enrollmentId)),
                        new Document("$set", new Document("status", "dropped"))
                );

                JOptionPane.showMessageDialog(this, "Enrollment dropped successfully!");
                loadEnrollments();

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error dropping enrollment: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private void viewStudentDetails() {
        int row = tblEnrollments.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an enrollment to view details!");
            return;
        }

        String studentName = (String) enrollmentModel.getValueAt(row, 1);
        String username = (String) enrollmentModel.getValueAt(row, 2);
        String courseCode = (String) enrollmentModel.getValueAt(row, 3);
        String semester = (String) enrollmentModel.getValueAt(row, 5);
        String status = (String) enrollmentModel.getValueAt(row, 7);

        String details = "Student Details:\n\n" +
                "Name: " + studentName + "\n" +
                "Username: " + username + "\n" +
                "Course: " + courseCode + "\n" +
                "Semester: " + semester + "\n" +
                "Status: " + status;

        JOptionPane.showMessageDialog(this, details, "Student Details", JOptionPane.INFORMATION_MESSAGE);
    }

    // === USER MANAGEMENT METHODS ===
    private void loadUsers(DefaultTableModel userModel) {
        try {
            MongoDatabase database = getDatabase();
            if (database != null) {
                MongoCollection<Document> users = database.getCollection("users");

                userModel.setRowCount(0);

                for (Document user : users.find()) {
                    userModel.addRow(new Object[] {
                            user.getObjectId("_id").toString(),
                            user.getString("username"),
                            user.getString("firstName") + " " + user.getString("lastName"),
                            user.getString("email"),
                            user.getString("role"),
                            user.getDate("createdAt") != null ? user.getDate("createdAt").toString() : "N/A"
                    });
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading users: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void deleteUser(String userId, DefaultTableModel userModel) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this user?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                MongoDatabase database = getDatabase();
                if (database == null) return;

                MongoCollection<Document> users = database.getCollection("users");

                users.deleteOne(new Document("_id", new ObjectId(userId)));

                JOptionPane.showMessageDialog(this, "User deleted successfully!");
                loadUsers(userModel);

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error deleting user: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    // === REPORTS METHODS ===
    private void generateEnrollmentStats() {
        try {
            MongoDatabase database = getDatabase();
            if (database != null) {
                MongoCollection<Document> enrollments = database.getCollection("enrollments");
                MongoCollection<Document> courses = database.getCollection("courses");

                StringBuilder report = new StringBuilder();
                report.append("===============================================\n");
                report.append("        ENROLLMENT STATISTICS REPORT\n");
                report.append("===============================================\n\n");

                // Total enrollments
                long totalEnrollments = enrollments.countDocuments();
                report.append("Total Enrollments: ").append(totalEnrollments).append("\n");

                // Active enrollments
                long activeEnrollments = enrollments.countDocuments(new Document("status", "active"));
                report.append("Active Enrollments: ").append(activeEnrollments).append("\n");

                // Dropped enrollments
                long droppedEnrollments = enrollments.countDocuments(new Document("status", "dropped"));
                report.append("Dropped Enrollments: ").append(droppedEnrollments).append("\n");

                // Completed enrollments
                long completedEnrollments = enrollments.countDocuments(new Document("status", "completed"));
                report.append("Completed Enrollments: ").append(completedEnrollments).append("\n\n");

                // Course-wise enrollment
                report.append("Course-wise Enrollment:\n");
                report.append("-----------------------------------------------\n");

                for (Document course : courses.find()) {
                    String courseCode = course.getString("courseCode");
                    String courseName = course.getString("courseName");
                    int currentEnrolled = course.getInteger("currentEnrolled", 0);
                    int maxCapacity = course.getInteger("maxCapacity", 0);
                    double percentage = maxCapacity > 0 ? (currentEnrolled * 100.0 / maxCapacity) : 0;

                    report.append(String.format("%-10s %-30s: %3d/%3d (%.1f%%)\n",
                            courseCode, courseName, currentEnrolled, maxCapacity, percentage));
                }

                report.append("\n===============================================\n");
                report.append("Report Generated: ").append(new Date()).append("\n");
                report.append("===============================================\n");

                txtReportArea.setText(report.toString());
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error generating report: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void generateCourseReport() {
        try {
            MongoDatabase database = getDatabase();
            if (database != null) {
                MongoCollection<Document> courses = database.getCollection("courses");

                StringBuilder report = new StringBuilder();
                report.append("===============================================\n");
                report.append("           COURSE CATALOG REPORT\n");
                report.append("===============================================\n\n");

                for (Document course : courses.find()) {
                    report.append("Course Code: ").append(course.getString("courseCode")).append("\n");
                    report.append("Course Name: ").append(course.getString("courseName")).append("\n");
                    report.append("Instructor: ").append(course.getString("instructor")).append("\n");
                    report.append("Credits: ").append(course.getInteger("credits")).append("\n");
                    report.append("Semester: ").append(course.getString("semester")).append("\n");
                    report.append("Capacity: ").append(course.getInteger("currentEnrolled", 0))
                            .append("/").append(course.getInteger("maxCapacity")).append("\n");

                    Document schedule = course.get("schedule", Document.class);
                    if (schedule != null) {
                        report.append("Schedule: ").append(schedule.getString("time")).append("\n");
                    }

                    java.util.List<String> prereqs = course.getList("prerequisites", String.class);
                    if (prereqs != null && !prereqs.isEmpty()) {
                        report.append("Prerequisites: ").append(String.join(", ", prereqs)).append("\n");
                    }

                    report.append("-----------------------------------------------\n\n");
                }

                report.append("===============================================\n");
                report.append("Total Courses: ").append(courses.countDocuments()).append("\n");
                report.append("Report Generated: ").append(new Date()).append("\n");
                report.append("===============================================\n");

                txtReportArea.setText(report.toString());
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error generating report: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void generateStudentReport() {
        try {
            MongoDatabase database = getDatabase();
            if (database != null) {
                MongoCollection<Document> users = database.getCollection("users");
                MongoCollection<Document> enrollments = database.getCollection("enrollments");

                StringBuilder report = new StringBuilder();
                report.append("===============================================\n");
                report.append("           STUDENT ENROLLMENT REPORT\n");
                report.append("===============================================\n\n");

                for (Document user : users.find(new Document("role", "student"))) {
                    String fullName = user.getString("firstName") + " " + user.getString("lastName");
                    String username = user.getString("username");
                    ObjectId userId = user.getObjectId("_id");

                    report.append("Student: ").append(fullName).append(" (").append(username).append(")\n");
                    report.append("Email: ").append(user.getString("email")).append("\n");

                    // Count enrollments
                    long activeCount = enrollments.countDocuments(
                            new Document("userId", userId).append("status", "active")
                    );

                    report.append("Active Enrollments: ").append(activeCount).append("\n");
                    report.append("-----------------------------------------------\n\n");
                }

                long totalStudents = users.countDocuments(new Document("role", "student"));
                report.append("===============================================\n");
                report.append("Total Students: ").append(totalStudents).append("\n");
                report.append("Report Generated: ").append(new Date()).append("\n");
                report.append("===============================================\n");

                txtReportArea.setText(report.toString());
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error generating report: " + e.getMessage());
            e.printStackTrace();
        }
    }
    private void addEnrollment() {
        JDialog dialog = new JDialog(this, "Add Enrollment", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridLayout(5, 2, 10, 10));

        JComboBox<String> cmbStudent = new JComboBox<>();
        JComboBox<String> cmbCourse = new JComboBox<>();
        JComboBox<String> cmbSemester = new JComboBox<>(new String[]{"Spring 2025", "Fall 2024", "Summer 2024"});

        try {
            MongoDatabase database = getDatabase();
            if (database != null) {
                MongoCollection<Document> users = database.getCollection("users");
                for (Document user : users.find(new Document("role", "student"))) {
                    cmbStudent.addItem(user.getString("username"));
                }
                MongoCollection<Document> courses = database.getCollection("courses");
                for (Document course : courses.find()) {
                    cmbCourse.addItem(course.getString("courseCode"));
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading data: " + e.getMessage());
        }

        dialog.add(new JLabel("Select Student:"));
        dialog.add(cmbStudent);
        dialog.add(new JLabel("Select Course:"));
        dialog.add(cmbCourse);
        dialog.add(new JLabel("Select Semester:"));
        dialog.add(cmbSemester);

        JButton btnAdd = new JButton("Add");
        btnAdd.setBackground(new Color(46, 204, 113));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFocusPainted(false);
        dialog.add(btnAdd);

        JButton btnCancel = new JButton("Cancel");
        btnCancel.setBackground(new Color(149, 165, 166));
        btnCancel.setForeground(Color.WHITE);
        btnCancel.setFocusPainted(false);
        dialog.add(btnCancel);

        btnCancel.addActionListener(e -> dialog.dispose());
        btnAdd.addActionListener(e -> {
            try {
                MongoDatabase database = getDatabase();
                if (database == null) return;

                MongoCollection<Document> users = database.getCollection("users");
                MongoCollection<Document> courses = database.getCollection("courses");
                MongoCollection<Document> enrollments = database.getCollection("enrollments");

                String username = cmbStudent.getSelectedItem().toString();
                String courseCode = cmbCourse.getSelectedItem().toString();
                String semester = cmbSemester.getSelectedItem().toString();

                Document user = users.find(new Document("username", username)).first();
                Document course = courses.find(new Document("courseCode", courseCode)).first();

                if (user != null && course != null) {
                    Document enrollment = new Document()
                            .append("userId", user.getObjectId("_id"))
                            .append("courseId", course.getObjectId("_id"))
                            .append("semester", semester)
                            .append("status", "active")
                            .append("enrollmentDate", new java.util.Date());
                    enrollments.insertOne(enrollment);

                    courses.updateOne(new Document("_id", course.getObjectId("_id")),
                            new Document("$inc", new Document("currentEnrolled", 1)));

                    JOptionPane.showMessageDialog(this, "Enrollment added successfully!");
                    dialog.dispose();
                    loadEnrollments();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error adding enrollment: " + ex.getMessage());
            }
        });

        dialog.setVisible(true);
    }

    private void deleteEnrollment() {
        int row = tblEnrollments.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an enrollment to delete!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to permanently delete this enrollment?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                String enrollmentId = (String) enrollmentModel.getValueAt(row, 0);
                MongoDatabase database = getDatabase();
                if (database == null) return;

                MongoCollection<Document> enrollments = database.getCollection("enrollments");
                enrollments.deleteOne(new Document("_id", new org.bson.types.ObjectId(enrollmentId)));

                JOptionPane.showMessageDialog(this, "Enrollment deleted successfully!");
                loadEnrollments();

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error deleting enrollment: " + e.getMessage());
            }
        }
    }

    private void clearEnrollmentFilters(JComboBox<String> cmbSemester, JComboBox<String> cmbStatus) {
        cmbSemester.setSelectedIndex(0);
        cmbStatus.setSelectedIndex(0);
        loadEnrollments();
    }

    /**
     * Open grade assignment dialog for selected enrollment
     */
    private void assignGrade() {
        int row = tblEnrollments.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, 
                "Please select an enrollment to assign a grade!",
                "Selection Required", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // Get enrollment details from table
            String enrollmentId = (String) enrollmentModel.getValueAt(row, 0);
            String studentName = (String) enrollmentModel.getValueAt(row, 1);
            String courseCode = (String) enrollmentModel.getValueAt(row, 3);
            String status = (String) enrollmentModel.getValueAt(row, 9);

            // Check if enrollment is active
            if (!"active".equalsIgnoreCase(status)) {
                JOptionPane.showMessageDialog(this,
                    "Cannot assign grade to non-active enrollment!",
                    "Invalid Status",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Get current grade from database
            MongoDatabase database = getDatabase();
            if (database == null) return;

            MongoCollection<Document> enrollments = database.getCollection("enrollments");
            Document enrollment = enrollments.find(
                new Document("_id", new ObjectId(enrollmentId))
            ).first();

            Double currentScore = null;
            String currentGrade = null;

            if (enrollment != null) {
                Object scoreObj = enrollment.get("score");
                if (scoreObj instanceof Integer) {
                    currentScore = ((Integer) scoreObj).doubleValue();
                } else if (scoreObj instanceof Double) {
                    currentScore = (Double) scoreObj;
                }
                currentGrade = enrollment.getString("grade");
            }

            // Open grade management dialog
            GradeManagementDialog dialog = new GradeManagementDialog(
                this, 
                enrollmentId, 
                studentName, 
                courseCode, 
                currentScore, 
                currentGrade
            );
            dialog.setVisible(true);

            // Refresh table if grade was saved
            if (dialog.isSaved()) {
                loadEnrollments();
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error opening grade dialog: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }


    // ==================== UTILITY METHODS ====================
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            this.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new AdminPanel("507f1f77bcf86cd799439011", "Admin User").setVisible(true);
        });
    }
}