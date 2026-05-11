package school;

import java.awt.EventQueue;
import javax.swing.JFrame;
import javax.swing.JButton;
import javax.swing.JLabel;
import java.awt.Font;
import java.awt.Color;
import javax.swing.JTextField;
import javax.swing.JPasswordField;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Filters.and;

public class Login {

    private JFrame frame;
    private JTextField txtUsername;
    private JPasswordField txtPassword;

    /**
     * Launch the application.
     */
    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    Login window = new Login();
                    window.frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    /**
     * Create the application.
     */
    public Login() {
        initialize();
    }

    /**
     * Initialize the contents of the frame.
     */
    private void initialize() {
        frame = new JFrame();
        frame.setTitle("Course Enrollment System - Login");
        frame.setBounds(100, 100, 500, 350);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setLayout(null);
        frame.getContentPane().setBackground(new Color(236, 240, 241));

        // Title Label
        JLabel lblTitle = new JLabel("Course Enrollment System");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setForeground(new Color(41, 128, 185));
        lblTitle.setBounds(90, 30, 350, 30);
        frame.getContentPane().add(lblTitle);

        JLabel lblSubtitle = new JLabel("Student Login Portal");
        lblSubtitle.setFont(new Font("Arial", Font.PLAIN, 16));
        lblSubtitle.setForeground(new Color(52, 73, 94));
        lblSubtitle.setBounds(170, 65, 200, 20);
        frame.getContentPane().add(lblSubtitle);

        // Username Label and Field
        JLabel lblUsername = new JLabel("Username:");
        lblUsername.setFont(new Font("Arial", Font.BOLD, 16));
        lblUsername.setBounds(70, 120, 120, 25);
        frame.getContentPane().add(lblUsername);

        txtUsername = new JTextField();
        txtUsername.setFont(new Font("Arial", Font.PLAIN, 14));
        txtUsername.setBounds(200, 120, 220, 30);
        frame.getContentPane().add(txtUsername);
        txtUsername.setColumns(10);

        // Password Label and Field
        JLabel lblPassword = new JLabel("Password:");
        lblPassword.setFont(new Font("Arial", Font.BOLD, 16));
        lblPassword.setBounds(70, 170, 120, 25);
        frame.getContentPane().add(lblPassword);

        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Arial", Font.PLAIN, 14));
        txtPassword.setBounds(200, 170, 220, 30);
        frame.getContentPane().add(txtPassword);

        // Sign-in Button
        JButton btnSignin = new JButton("Sign In");
        btnSignin.setFont(new Font("Arial", Font.BOLD, 14));
        btnSignin.setBackground(new Color(46, 204, 113));
        btnSignin.setForeground(Color.WHITE);
        btnSignin.setFocusPainted(false);
        btnSignin.setBounds(70, 230, 120, 35);
        btnSignin.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                performLogin();
            }
        });
        frame.getContentPane().add(btnSignin);

        // Add Enter key listener to password field
        txtPassword.addActionListener(e -> performLogin());

        // Registration Button
        JButton btnRegistration = new JButton("Register");
        btnRegistration.setFont(new Font("Arial", Font.BOLD, 14));
        btnRegistration.setBackground(new Color(52, 152, 219));
        btnRegistration.setForeground(Color.WHITE);
        btnRegistration.setFocusPainted(false);
        btnRegistration.setBounds(200, 230, 120, 35);
        btnRegistration.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                frame.dispose();
                registration reg = new registration();
                reg.setVisible(true);
            }
        });
        frame.getContentPane().add(btnRegistration);

        // Exit Button
        JButton btnExit = new JButton("Exit");
        btnExit.setFont(new Font("Arial", Font.BOLD, 14));
        btnExit.setBackground(new Color(231, 76, 60));
        btnExit.setForeground(Color.WHITE);
        btnExit.setFocusPainted(false);
        btnExit.setBounds(330, 230, 120, 35);
        btnExit.addActionListener(e -> {
            MongoDBConnection.closeConnection();
            System.exit(0);
        });
        frame.getContentPane().add(btnExit);

        // Footer Label
        JLabel lblFooter = new JLabel("New user? Click Register to create an account");
        lblFooter.setFont(new Font("Arial", Font.PLAIN, 11));
        lblFooter.setForeground(new Color(127, 140, 141));
        lblFooter.setBounds(130, 280, 300, 15);
        frame.getContentPane().add(lblFooter);
    }

    // Perform login authentication and open appropriate dashboard
    private void performLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        // Validate input
        if (username.isEmpty() || password.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(frame,
                    "Please enter both username and password!",
                    "Validation Error",
                    javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Hash the password
        String hashedPassword = PasswordUtil.hashPassword(password);

        try {
            MongoDatabase database = MongoDBConnection.getDatabase();
            MongoCollection<Document> collection = database.getCollection("users");

            // Find user with matching credentials
            Document user = collection.find(
                    and(eq("username", username), eq("password", hashedPassword))
            ).first();

            if (user != null) {
                // Get user details
                String userId = user.getObjectId("_id").toString();
                String userRole = user.getString("role");
                String firstName = user.getString("firstName");
                String lastName = user.getString("lastName");
                String fullName = firstName + " " + lastName;

                // Show success message
                javax.swing.JOptionPane.showMessageDialog(frame,
                        "Welcome back, " + firstName + "!",
                        "Login Successful",
                        javax.swing.JOptionPane.INFORMATION_MESSAGE);

                // Close login window
                frame.dispose();

                // Open appropriate dashboard based on role
                if ("admin".equalsIgnoreCase(userRole)) {
                    // Open Admin Panel
                    AdminPanel adminPanel = new AdminPanel(userId, fullName);
                    adminPanel.setVisible(true);
                } else {
                    // Open Student Dashboard (default)
                    StudentDashboard dashboard = new StudentDashboard(userId, username);
                    dashboard.setVisible(true);
                }

            } else {
                javax.swing.JOptionPane.showMessageDialog(frame,
                        "Invalid username or password!\nPlease try again.",
                        "Login Failed",
                        javax.swing.JOptionPane.ERROR_MESSAGE);

                // Clear password field
                txtPassword.setText("");
                txtPassword.requestFocus();
            }
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(frame,
                    "Database Error: " + ex.getMessage(),
                    "Connection Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
}