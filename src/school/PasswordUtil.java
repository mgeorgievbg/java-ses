package school;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Password Utility Class
 * Handles password hashing using SHA-256
 */

public class PasswordUtil {

    private static final String ALGORITHM = "SHA-256";

    /**
     * Hash password using SHA-256
     * @param password Plain text password
     * @return Hashed password as hex string
     */

    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance(ALGORITHM);
            byte[] hash = digest.digest(password.getBytes("UTF-8"));

            // Convert byte array to hex string
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }

            return hexString.toString();

        } catch (Exception e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }

    /**
     * Verify if a plain password matches a hashed password
     * @param plainPassword Plain text password
     * @param hashedPassword Hashed password to compare against
     * @return true if passwords match
     */
    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        String hashedInput = hashPassword(plainPassword);
        return hashedInput.equals(hashedPassword);
    }

    /**
     * Generate a random salt (for future enhancement)
     * @return Base64 encoded salt
     */
    public static String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    /**
     * Hash password with salt (for future enhancement)
     * @param password Plain text password
     * @param salt Salt value
     * @return Hashed password
     */
    public static String hashPasswordWithSalt(String password, String salt) {
        return hashPassword(password + salt);
    }

    /**
     * Test the password hashing
     */
    public static void main(String[] args) {
        System.out.println("=== Password Hashing Test ===\n");

        String[] testPasswords = {"password123", "admin", "student2025"};

        for (String pwd : testPasswords) {
            String hashed = hashPassword(pwd);
            System.out.println("Password: " + pwd);
            System.out.println("Hashed:   " + hashed);
            System.out.println("Verify:   " + verifyPassword(pwd, hashed));
            System.out.println();
        }

        // Test with salt
        System.out.println("=== With Salt ===");
        String password = "mypassword";
        String salt = generateSalt();
        String hashedWithSalt = hashPasswordWithSalt(password, salt);

        System.out.println("Password: " + password);
        System.out.println("Salt:     " + salt);
        System.out.println("Hashed:   " + hashedWithSalt);
    }
}