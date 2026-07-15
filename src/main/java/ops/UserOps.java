package ops;

import model.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.*;

public class UserOps {


    private static final String URL ="jdbc:mysql://localhost:3306/smms?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "root"; // change if your local MySQL root password differs
    private static final int HASH_ITERATIONS = 10_000;

    // Get DB Connection
    private static Connection getConnection() {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Password hashing helpers


    /** Generates a random 16-byte salt, returned as a 32-character hex string. */
    private static String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] saltBytes = new byte[16];
        random.nextBytes(saltBytes);
        return bytesToHex(saltBytes);
    }


    private static byte[] hashPasswordBytes(String plainPassword, String saltHex) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] data = (saltHex + plainPassword).getBytes("UTF-8");
            for (int i = 0; i < HASH_ITERATIONS; i++) {
                digest.reset();
                data = digest.digest(data);
            }
            return data;
        } catch (NoSuchAlgorithmException | java.io.UnsupportedEncodingException e) {
            // SHA-256 and UTF-8 exist on every JVM, so this cannot happen in
            // practice - wrapping it keeps calling code free of a checked
            // exception for something that will never actually occur.
            throw new IllegalStateException("Required algorithm/encoding missing from JVM", e);
        }
    }

    /** Convenience wrapper: hash a password and return it as a hex string ready for storage. */
    private static String hashPassword(String plainPassword, String saltHex) {
        return bytesToHex(hashPasswordBytes(plainPassword, saltHex));
    }

    /**
     * Re-hashes the supplied plain-text password with the stored salt and
     * compares it against the stored hash using MessageDigest.isEqual(),
     * which compares every byte regardless of where the first mismatch is.
     * A plain array/string == or .equals() comparison can return slightly
     * faster the moment it finds a mismatched byte, which leaks timing
     * information an attacker could exploit ("timing attack"); isEqual()
     * is specifically designed to avoid that.
     */
    private static boolean verifyPassword(String plainPassword, String saltHex, String storedHashHex) {
        byte[] computed = hashPasswordBytes(plainPassword, saltHex);
        byte[] expected = hexToBytes(storedHashHex);
        return MessageDigest.isEqual(computed, expected);
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private static byte[] hexToBytes(String hex) {
        int len = hex.length();
        byte[] result = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            result[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4)
                    + Character.digit(hex.charAt(i + 1), 16));
        }
        return result;
    }


    // Register a new user (Student or Mentor)

    public static boolean registerUser(User user) {
        String sql = "INSERT INTO users(name, email, password_hash, salt, role, " +
                "interest_area, preferred_mentor_skill, expertise, max_students) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        // Generate a fresh salt for this user and hash their password with
        // it BEFORE it ever gets near a SQL statement. The plain password
        // in `user.getPassword()` is used here and then discarded - it is
        // never sent to the database.
        String salt = generateSalt();
        String passwordHash = hashPassword(user.getPassword(), salt);

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getName());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, passwordHash);
            stmt.setString(4, salt);
            stmt.setString(5, user.getRole());

            // Handle Student or Mentor using Polymorphism
            if (user instanceof Student student) {
                stmt.setString(6, student.getInterestArea());
                stmt.setString(7, student.getPreferredMentorSkill());
                stmt.setNull(8, Types.VARCHAR);
                stmt.setNull(9, Types.INTEGER);
            } else if (user instanceof Mentor mentor) {
                stmt.setNull(6, Types.VARCHAR);
                stmt.setNull(7, Types.VARCHAR);
                stmt.setString(8, mentor.getExpertise());
                stmt.setInt(9, mentor.getMaxStudents());
            }

            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            // MySQL's error code for a duplicate unique-key value (like a
            // repeated email) is 1062, "Duplicate entry"
            if (e.getErrorCode() == 1062) {
                System.out.println("Registration Failed: Email already exists!");
            } else {
                e.printStackTrace();
            }
            return false;
        }
    }


    // Validate login

    public static boolean login(String email, String password) {

        String sql = "SELECT password_hash, salt FROM users WHERE email = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);

            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return false; // no account with that email
                }
                String storedHash = rs.getString("password_hash");
                String salt = rs.getString("salt");
                return verifyPassword(password, salt, storedHash);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
