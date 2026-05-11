package school;

import java.awt.EventQueue;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Date;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

public class registration extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JTextField tfUsername;
    private JPasswordField tfPassword;
    private JPasswordField tfConfirmPassword;
    private JTextField tfEmail;
    private JTextField tfFirstName;
    private JTextField tfLastName;
    private JTextField tfDob;
    private JComboBox<String> cmbRole;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                registration frame = new registration();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public registration() {
        setTitle("Registration - Course Enrollment System");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(100, 100, 550, 650);
        contentPane = new JPanel();
        contentPane.setBackground(new Color(236, 240, 241));
        contentPane.setBorder(new EmptyBorder(20, 20, 20, 20));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        JLabel lblTitle = new JLabel("Create New Account");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 26));
        lblTitle.setForeground(new Color(41, 128, 185));
        lblTitle.setBounds(140, 20, 300, 35);
        contentPane.add(lblTitle);

        JLabel lblUsername = new JLabel("Username:");
        lblUsername.setFont(new Font("Arial", Font.BOLD, 14));
        lblUsername.setBounds(50, 80, 120, 25);
        contentPane.add(lblUsername);

        tfUsername = new JTextField();
        tfUsername.setFont(new Font("Arial", Font.PLAIN, 14));
        tfUsername.setBounds(180, 80, 300, 30);
        contentPane.add(tfUsername);

        JLabel lblPassword = new JLabel("Password:");
        lblPassword.setFont(new Font("Arial", Font.BOLD, 14));
        lblPassword.setBounds(50, 130, 120, 25);
        contentPane.add(lblPassword);

        tfPassword = new JPasswordField();
        tfPassword.setFont(new Font("Arial", Font.PLAIN, 14));
        tfPassword.setBounds(180, 130, 300, 30);
        contentPane.add(tfPassword);

        JLabel lblConfirmPassword = new JLabel("Confirm Password:");
        lblConfirmPassword.setFont(new Font("Arial", Font.BOLD, 14));
        lblConfirmPassword.setBounds(50, 180, 150, 25);
        contentPane.add(lblConfirmPassword);

        tfConfirmPassword = new JPasswordField();
        tfConfirmPassword.setFont(new Font("Arial", Font.PLAIN, 14));
        tfConfirmPassword.setBounds(180, 180, 300, 30);
        contentPane.add(tfConfirmPassword);

        JLabel lblEmail = new JLabel("Email:");
        lblEmail.setFont(new Font("Arial", Font.BOLD, 14));
        lblEmail.setBounds(50, 230, 120, 25);
        contentPane.add(lblEmail);

        tfEmail = new JTextField();
        tfEmail.setFont(new Font("Arial", Font.PLAIN, 14));
        tfEmail.setBounds(180, 230, 300, 30);
        contentPane.add(tfEmail);

        JLabel lblFirstName = new JLabel("First Name:");
        lblFirstName.setFont(new Font("Arial", Font.BOLD, 14));
        lblFirstName.setBounds(50, 280, 120, 25);
        contentPane.add(lblFirstName);

        tfFirstName = new JTextField();
        tfFirstName.setFont(new Font("Arial", Font.PLAIN, 14));
        tfFirstName.setBounds(180, 280, 300, 30);
        contentPane.add(tfFirstName);

        JLabel lblLastName = new JLabel("Last Name:");
        lblLastName.setFont(new Font("Arial", Font.BOLD, 14));
        lblLastName.setBounds(50, 330, 120, 25);
        contentPane.add(lblLastName);

        tfLastName = new JTextField();
        tfLastName.setFont(new Font("Arial", Font.PLAIN, 14));
        tfLastName.setBounds(180, 330, 300, 30);
        contentPane.add(tfLastName);

        JLabel lblDob = new JLabel("Date of Birth:");
        lblDob.setFont(new Font("Arial", Font.BOLD, 14));
        lblDob.setBounds(50, 380, 120, 25);
        contentPane.add(lblDob);

        tfDob = new JTextField();
        tfDob.setFont(new Font("Arial", Font.PLAIN, 14));
        tfDob.setBounds(180, 380, 300, 30);
        tfDob.setToolTipText("Format: YYYY-MM-DD (e.g., 2000-01-15)");
        contentPane.add(tfDob);

        JLabel lblRole = new JLabel("Role:");
        lblRole.setFont(new Font("Arial", Font.BOLD, 14));
        lblRole.setBounds(50, 430, 120, 25);
        contentPane.add(lblRole);

        cmbRole = new JComboBox<>(new String[]{"Student", "Admin"});
        cmbRole.setFont(new Font("Arial", Font.PLAIN, 14));
        cmbRole.setBounds(180, 430, 300, 30);
        contentPane.add(cmbRole);

        JButton btnRegister = new JButton("Register");
        btnRegister.setFont(new Font("Arial", Font.BOLD, 14));
        btnRegister.setBackground(new Color(46, 204, 113));
        btnRegister.setForeground(Color.WHITE);
        btnRegister.setFocusPainted(false);
        btnRegister.setBounds(50, 500, 130, 40);
        btnRegister.addActionListener(e -> performRegistration());
        contentPane.add(btnRegister);

        JButton btnClear = new JButton("Clear");
        btnClear.setFont(new Font("Arial", Font.BOLD, 14));
        btnClear.setBackground(new Color(52, 152, 219));
        btnClear.setForeground(Color.WHITE);
        btnClear.setFocusPainted(false);
        btnClear.setBounds(200, 500, 130, 40);
        btnClear.addActionListener(e -> {
            tfUsername.setText("");
            tfPassword.setText("");
            tfConfirmPassword.setText("");
            tfEmail.setText("");
            tfFirstName.setText("");
            tfLastName.setText("");
            tfDob.setText("");
        });
        contentPane.add(btnClear);

        JButton btnBack = new JButton("Back to Login");
        btnBack.setFont(new Font("Arial", Font.BOLD, 14));
        btnBack.setBackground(new Color(149, 165, 166));
        btnBack.setForeground(Color.WHITE);
        btnBack.setFocusPainted(false);
        btnBack.setBounds(350, 500, 130, 40);
        btnBack.addActionListener(e -> {
            dispose();
            Login.main(null);
        });
        contentPane.add(btnBack);

        JLabel lblInfo = new JLabel("All fields are required");
        lblInfo.setFont(new Font("Arial", Font.ITALIC, 11));
        lblInfo.setForeground(new Color(127, 140, 141));
        lblInfo.setBounds(180, 555, 200, 15);
        contentPane.add(lblInfo);
    }

    /**
     * Perform user registration
     */
    private void performRegistration() {
        String username = tfUsername.getText().trim();
        String password = new String(tfPassword.getPassword());
        String confirmPassword = new String(tfConfirmPassword.getPassword());
        String email = tfEmail.getText().trim();
        String firstName = tfFirstName.getText().trim();
        String lastName = tfLastName.getText().trim();
        String dob = tfDob.getText().trim();
        String role = cmbRole.getSelectedItem().toString().toLowerCase();

        if (username.isEmpty() || password.isEmpty() || email.isEmpty() ||
                firstName.isEmpty() || lastName.isEmpty() || dob.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all required fields!",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match!",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            tfPassword.setText("");
            tfConfirmPassword.setText("");
            tfPassword.requestFocus();
            return;
        }

        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this, "Password must be at least 6 characters long!",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address!",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            MongoDatabase database = MongoDBConnection.getDatabase();
            MongoCollection<Document> collection = database.getCollection("users");

            Document existingUser = collection.find(new Document("username", username)).first();
            if (existingUser != null) {
                JOptionPane.showMessageDialog(this,
                        "Username already exists! Please choose a different username.",
                        "Registration Failed", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String hashedPassword = PasswordUtil.hashPassword(password);

            Document userDoc = new Document()
                    .append("username", username)
                    .append("password", hashedPassword)
                    .append("email", email)
                    .append("firstName", firstName)
                    .append("lastName", lastName)
                    .append("dob", dob)
                    .append("role", role)
                    .append("enrollments", new ArrayList<>())
                    .append("createdAt", new Date());

            collection.insertOne(userDoc);

            JOptionPane.showMessageDialog(this,
                    "Registration successful! You can now login.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);

            dispose();
            Login.main(null);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "An error occurred during registration.\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
