import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class PasswordUtil {
    // Simple built-in hashing so this project does not need another JAR.
    // For a real application, use BCrypt or Argon2 with a unique salt.
    public static String hash(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder();
            for (byte b : bytes) {
                result.append(String.format("%02x", b));
            }
            return result.toString();
        } catch (Exception e) {
            throw new RuntimeException("Could not hash password.", e);
        }
    }
}
