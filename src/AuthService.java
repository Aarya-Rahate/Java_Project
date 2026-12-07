import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AuthService {
    public static User login() {
        String username = Input.text("Username: ");
        String password = Input.text("Password: ");

        String sql = "SELECT user_id, username, role, member_id FROM users "
                   + "WHERE username = ? AND password = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, PasswordUtil.hash(password));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int memberIdValue = rs.getInt("member_id");
                    Integer memberId = rs.wasNull() ? null : memberIdValue;
                    System.out.println("\nWelcome, " + rs.getString("username") + "!");
                    return new User(rs.getInt("user_id"), rs.getString("username"),
                                    rs.getString("role"), memberId);
                }
            }
            System.out.println("Incorrect username or password.");
        } catch (Exception e) {
            System.out.println("Login error: " + e.getMessage());
        }
        return null;
    }
}
