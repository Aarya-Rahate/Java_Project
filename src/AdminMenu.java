import java.sql.*;
import java.time.LocalDate;
import java.util.Scanner;

public class AdminMenu {
    public static void show() {
        boolean running = true;
        while (running) {
            System.out.println("\n========== ADMIN MENU ==========");
            System.out.println("1. Add member and login account");
            System.out.println("2. View all members");
            System.out.println("3. View all users");
            System.out.println("4. Add membership plan");
            System.out.println("5. View membership plans");
            System.out.println("6. Create membership for a member");
            System.out.println("7. View all memberships");
            System.out.println("8. Record payment");
            System.out.println("9. View all payments");
            System.out.println("10. View all workouts");
            System.out.println("11. View all fitness records");
            System.out.println("12. Gym reports");
            System.out.println("0. Logout");

            int choice = Input.integer("Choose: ");
            switch (choice) {
                case 1:
                    addMember();
                    break;
                case 2:
                    viewMembers();
                    break;
                case 3:
                    viewUsers();
                    break;
                case 4:
                    addPlan();
                    break;
                case 5:
                    viewPlans();
                    break;
                case 6:
                    createMembership();
                    break;
                case 7:
                    viewMemberships();
                    break;
                case 8:
                    recordPayment();
                    break;
                case 9:
                    viewPayments();
                    break;
                case 10:
                    viewWorkouts();
                    break;
                case 11:
                    viewFitnessRecords();
                    break;
                case 12:
                    reports();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
            if (running)
                Input.pause();
        }
    }

    private static void addMember() {
        String name = Input.text("Full name: ");
        int age = Input.integer("Age: ");
        String gender = Input.text("Gender: ");
        String phone = Input.text("Phone: ");
        String email = Input.text("Email (leave blank if none): ");
        LocalDate joinDate = Input.date("Join date");
        String username = Input.text("Login username: ");
        String password = Input.text("Login password: ");

        String memberSql = "INSERT INTO members(name, age, gender, phone, email, join_date) VALUES(?,?,?,?,?,?)";
        String userSql = "INSERT INTO users(username, password, role, member_id) VALUES(?,?, 'Member', ?)";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int memberId;
                try (PreparedStatement ps = con.prepareStatement(memberSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, name);
                    ps.setInt(2, age);
                    ps.setString(3, gender);
                    ps.setString(4, phone);
                    if (email.isEmpty())
                        ps.setNull(5, Types.VARCHAR);
                    else
                        ps.setString(5, email);
                    ps.setDate(6, Date.valueOf(joinDate));
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        memberId = keys.getInt(1);
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(userSql)) {
                    ps.setString(1, username);
                    ps.setString(2, PasswordUtil.hash(password));
                    ps.setInt(3, memberId);
                    ps.executeUpdate();
                }
                con.commit();
                System.out.println("Member and login account created. Member ID: " + memberId);
            } catch (Exception e) {
                con.rollback();
                System.out.println("Could not add member: " + e.getMessage());
            } finally {
                con.setAutoCommit(true);
            }
        } catch (Exception e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private static void viewMembers() {
        String sql = "SELECT member_id, name, age, gender, phone, email, join_date FROM members ORDER BY member_id";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            System.out.println("\nID | Name | Age | Gender | Phone | Email | Joined");
            while (rs.next()) {
                System.out.printf("%d | %s | %d | %s | %s | %s | %s%n",
                        rs.getInt("member_id"), rs.getString("name"), rs.getInt("age"),
                        rs.getString("gender"), rs.getString("phone"),
                        rs.getString("email"), rs.getDate("join_date"));
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void viewUsers() {
        String sql = "SELECT user_id, username, role, member_id, created_at FROM users ORDER BY user_id";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            System.out.println("\nUser ID | Username | Role | Member ID | Created");
            while (rs.next()) {
                System.out.printf("%d | %s | %s | %s | %s%n",
                        rs.getInt("user_id"), rs.getString("username"), rs.getString("role"),
                        rs.getObject("member_id"), rs.getTimestamp("created_at"));
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void addPlan() {
        String name = Input.text("Plan name: ");
        int months = Input.integer("Duration in months: ");
        double price = Input.decimal("Price: ");
        String sql = "INSERT INTO membership_plans(plan_name, duration_months, price) VALUES(?,?,?)";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setInt(2, months);
            ps.setBigDecimal(3, new java.math.BigDecimal(String.valueOf(price)));
            ps.executeUpdate();
            System.out.println("Membership plan added.");
        } catch (Exception e) {
            System.out.println("Could not add plan: " + e.getMessage());
        }
    }

    private static void viewPlans() {
        String sql = "SELECT * FROM membership_plans ORDER BY plan_id";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            System.out.println("\nPlan ID | Name | Months | Price");
            while (rs.next())
                System.out.printf("%d | %s | %d | %.2f%n",
                        rs.getInt("plan_id"), rs.getString("plan_name"),
                        rs.getInt("duration_months"), rs.getDouble("price"));
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void createMembership() {
        viewMembers();
        int memberId = Input.integer("Member ID: ");
        viewPlans();
        int planId = Input.integer("Plan ID: ");
        LocalDate start = Input.date("Start date");
        String sql = "SELECT duration_months FROM membership_plans WHERE plan_id = ?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, planId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("Plan not found.");
                    return;
                }
                int months = rs.getInt("duration_months");
                LocalDate end = start.plusMonths(months);
                String insert = "INSERT INTO memberships(member_id, plan_id, start_date, end_date, status) VALUES(?,?,?,?, 'Active')";
                try (PreparedStatement add = con.prepareStatement(insert)) {
                    add.setInt(1, memberId);
                    add.setInt(2, planId);
                    add.setDate(3, Date.valueOf(start));
                    add.setDate(4, Date.valueOf(end));
                    add.executeUpdate();
                    System.out.println("Membership created. End date: " + end);
                }
            }
        } catch (Exception e) {
            System.out.println("Could not create membership: " + e.getMessage());
        }
    }

    private static void viewMemberships() {
        String sql = "SELECT m.membership_id, m.member_id, p.plan_name, m.start_date, m.end_date, m.status "
                + "FROM memberships m JOIN membership_plans p ON m.plan_id=p.plan_id ORDER BY m.membership_id";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            System.out.println("\nMembership | Member | Plan | Start | End | Status");
            while (rs.next())
                System.out.printf("%d | %d | %s | %s | %s | %s%n",
                        rs.getInt("membership_id"), rs.getInt("member_id"), rs.getString("plan_name"),
                        rs.getDate("start_date"), rs.getDate("end_date"), rs.getString("status"));
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void recordPayment() {
        viewMemberships();
        int membershipId = Input.integer("Membership ID: ");
        double amount = Input.decimal("Amount: ");
        LocalDate date = Input.date("Payment date");
        String method = Input.text("Method (Cash/UPI/Card/Bank Transfer): ");
        String status = Input.text("Status (Paid/Pending/Failed): ");
        String sql = "INSERT INTO payments(membership_id, amount, payment_date, payment_method, payment_status) VALUES(?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, membershipId);
            ps.setBigDecimal(2, new java.math.BigDecimal(String.valueOf(amount)));
            ps.setDate(3, Date.valueOf(date));
            ps.setString(4, method);
            ps.setString(5, status);
            ps.executeUpdate();
            System.out.println("Payment recorded.");
        } catch (Exception e) {
            System.out.println("Could not record payment: " + e.getMessage());
        }
    }

    private static void viewPayments() {
        String sql = "SELECT p.payment_id, p.membership_id, m.member_id, p.amount, p.payment_date, p.payment_method, p.payment_status "
                + "FROM payments p JOIN memberships m ON p.membership_id=m.membership_id ORDER BY p.payment_id";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            System.out.println("\nPayment | Membership | Member | Amount | Date | Method | Status");
            while (rs.next())
                System.out.printf("%d | %d | %d | %.2f | %s | %s | %s%n",
                        rs.getInt("payment_id"), rs.getInt("membership_id"), rs.getInt("member_id"),
                        rs.getDouble("amount"), rs.getDate("payment_date"),
                        rs.getString("payment_method"), rs.getString("payment_status"));
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void viewWorkouts() {
        String sql = "SELECT w.workout_id, m.name, w.workout_type, w.duration, w.calories_burned, w.workout_date "
                + "FROM workouts w JOIN members m ON w.member_id=m.member_id ORDER BY w.workout_date DESC";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            System.out.println("\nWorkout | Member | Type | Minutes | Calories | Date");
            while (rs.next())
                System.out.printf("%d | %s | %s | %d | %.2f | %s%n",
                        rs.getInt("workout_id"), rs.getString("name"), rs.getString("workout_type"),
                        rs.getInt("duration"), rs.getDouble("calories_burned"), rs.getDate("workout_date"));
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void viewFitnessRecords() {
        String sql = "SELECT f.record_id, m.name, f.weight, f.height, f.record_date "
                + "FROM fitness_records f JOIN members m ON f.member_id=m.member_id ORDER BY f.record_date DESC";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            System.out.println("\nRecord | Member | Weight(kg) | Height(cm) | Date");
            while (rs.next())
                System.out.printf("%d | %s | %.2f | %.2f | %s%n",
                        rs.getInt("record_id"), rs.getString("name"), rs.getDouble("weight"),
                        rs.getDouble("height"), rs.getDate("record_date"));
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void reports() {
        String[] queries = {
                "SELECT COUNT(*) AS total FROM members",
                "SELECT COUNT(*) AS total FROM memberships WHERE status='Active'",
                "SELECT COALESCE(SUM(amount),0) AS total FROM payments WHERE payment_status='Paid'",
                "SELECT COUNT(*) AS total FROM workouts"
        };
        String[] labels = { "Total members: ", "Memberships marked Active: ",
                "Total payments received: ", "Total workout sessions: " };
        try (Connection con = DBConnection.getConnection()) {
            for (int i = 0; i < queries.length; i++) {
                try (PreparedStatement ps = con.prepareStatement(queries[i]); ResultSet rs = ps.executeQuery()) {
                    if (rs.next())
                        System.out.println(labels[i] + rs.getString("total"));
                }
            }
        } catch (Exception e) {
            System.out.println("Report error: " + e.getMessage());
        }
    }
}
