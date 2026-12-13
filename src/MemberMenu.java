import java.sql.*;
import java.time.LocalDate;

public class MemberMenu {
    public static void show(User user) {
        boolean running = true;
        while (running) {
            System.out.println("\n========== MEMBER MENU ==========");
            System.out.println("1. View my profile");
            System.out.println("2. View available membership plans");
            System.out.println("3. View my memberships");
            System.out.println("4. Record a workout");
            System.out.println("5. View my workout history");
            System.out.println("6. Add fitness measurement");
            System.out.println("7. View my fitness progress");
            System.out.println("8. View my payment history");
            System.out.println("0. Logout");

            int choice = Input.integer("Choose: ");
            switch (choice) {
                case 1:
                    viewProfile(user.memberId);
                    break;
                case 2:
                    viewPlans();
                    break;
                case 3:
                    viewMemberships(user.memberId);
                    break;
                case 4:
                    addWorkout(user.memberId);
                    break;
                case 5:
                    viewWorkouts(user.memberId);
                    break;
                case 6:
                    addFitnessRecord(user.memberId);
                    break;
                case 7:
                    viewFitnessRecords(user.memberId);
                    break;
                case 8:
                    viewPayments(user.memberId);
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

    private static void viewProfile(int memberId) {
        String sql = "SELECT * FROM members WHERE member_id=?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.println("\nMember ID: " + rs.getInt("member_id"));
                    System.out.println("Name: " + rs.getString("name"));
                    System.out.println("Age: " + rs.getInt("age"));
                    System.out.println("Gender: " + rs.getString("gender"));
                    System.out.println("Phone: " + rs.getString("phone"));
                    System.out.println("Email: " + rs.getString("email"));
                    System.out.println("Join date: " + rs.getDate("join_date"));
                }
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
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

    private static void viewMemberships(int memberId) {
        String sql = "SELECT m.membership_id, p.plan_name, m.start_date, m.end_date, m.status "
                + "FROM memberships m JOIN membership_plans p ON m.plan_id=p.plan_id "
                + "WHERE m.member_id=? ORDER BY m.membership_id DESC";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("\nMembership | Plan | Start | End | Status");
                while (rs.next())
                    System.out.printf("%d | %s | %s | %s | %s%n",
                            rs.getInt("membership_id"), rs.getString("plan_name"),
                            rs.getDate("start_date"), rs.getDate("end_date"), rs.getString("status"));
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void addWorkout(int memberId) {
        String type = Input.text("Workout type (Cardio/Strength/Cycling etc.): ");
        int duration = Input.integer("Duration in minutes: ");
        double calories = Input.decimal("Calories burned: ");
        LocalDate date = Input.date("Workout date");
        String sql = "INSERT INTO workouts(member_id, workout_type, duration, calories_burned, workout_date) VALUES(?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            ps.setString(2, type);
            ps.setInt(3, duration);
            ps.setBigDecimal(4, new java.math.BigDecimal(String.valueOf(calories)));
            ps.setDate(5, Date.valueOf(date));
            ps.executeUpdate();
            System.out.println("Workout saved.");
        } catch (Exception e) {
            System.out.println("Could not save workout: " + e.getMessage());
        }
    }

    private static void viewWorkouts(int memberId) {
        String sql = "SELECT * FROM workouts WHERE member_id=? ORDER BY workout_date DESC";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("\nID | Type | Minutes | Calories | Date");
                while (rs.next())
                    System.out.printf("%d | %s | %d | %.2f | %s%n",
                            rs.getInt("workout_id"), rs.getString("workout_type"),
                            rs.getInt("duration"), rs.getDouble("calories_burned"), rs.getDate("workout_date"));
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void addFitnessRecord(int memberId) {
        double weight = Input.decimal("Weight in kg: ");
        double height = Input.decimal("Height in cm: ");
        LocalDate date = Input.date("Record date");
        String sql = "INSERT INTO fitness_records(member_id, weight, height, record_date) VALUES(?,?,?,?)";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            ps.setBigDecimal(2, new java.math.BigDecimal(String.valueOf(weight)));
            ps.setBigDecimal(3, new java.math.BigDecimal(String.valueOf(height)));
            ps.setDate(4, Date.valueOf(date));
            ps.executeUpdate();
            System.out.println("Fitness measurement saved as a new record.");
        } catch (Exception e) {
            System.out.println("Could not save measurement: " + e.getMessage());
        }
    }

    private static void viewFitnessRecords(int memberId) {
        String sql = "SELECT * FROM fitness_records WHERE member_id=? ORDER BY record_date DESC";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("\nID | Weight(kg) | Height(cm) | Date");
                while (rs.next())
                    System.out.printf("%d | %.2f | %.2f | %s%n",
                            rs.getInt("record_id"), rs.getDouble("weight"),
                            rs.getDouble("height"), rs.getDate("record_date"));
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void viewPayments(int memberId) {
        String sql = "SELECT p.payment_id, p.amount, p.payment_date, p.payment_method, p.payment_status, p.membership_id "
                + "FROM payments p JOIN memberships m ON p.membership_id=m.membership_id "
                + "WHERE m.member_id=? ORDER BY p.payment_date DESC";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("\nPayment | Membership | Amount | Date | Method | Status");
                while (rs.next())
                    System.out.printf("%d | %d | %.2f | %s | %s | %s%n",
                            rs.getInt("payment_id"), rs.getInt("membership_id"), rs.getDouble("amount"),
                            rs.getDate("payment_date"), rs.getString("payment_method"), rs.getString("payment_status"));
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
