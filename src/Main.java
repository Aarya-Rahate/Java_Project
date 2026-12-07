import java.sql.Connection;

public class Main {
    public static void main(String[] args) {
        System.out.println("====================================");
        System.out.println("  GYM MEMBERSHIP & FITNESS TRACKER  ");
        System.out.println("====================================");

        try (Connection connection = DBConnection.getConnection()) {
            System.out.println("Database connected successfully.");
        } catch (Exception e) {
            System.out.println("Could not connect to the database.");
            System.out.println("Check that XAMPP MySQL is running, the database exists,");
            System.out.println("the JDBC JAR is added, and DBConnection.java has correct credentials.");
            System.out.println("Error: " + e.getMessage());
            return;
        }

        while (true) {
            System.out.println("\n1. Login");
            System.out.println("2. Exit");
            int choice = Input.integer("Choose: ");

            if (choice == 1) {
                User user = AuthService.login();
                if (user != null) {
                    if ("Admin".equalsIgnoreCase(user.role)) {
                        AdminMenu.show();
                    } else if ("Member".equalsIgnoreCase(user.role)) {
                        MemberMenu.show(user);
                    } else {
                        System.out.println("Unknown user role.");
                    }
                }
            } else if (choice == 2) {
                System.out.println("Thank you for using Gym Fitness Tracker!");
                break;
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }
}
