import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Input {
    public static final Scanner sc = new Scanner(System.in);

    public static String text(String message) {
        System.out.print(message);
        return sc.nextLine().trim();
    }

    public static int integer(String message) {
        while (true) {
            try {
                System.out.print(message);
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    public static double decimal(String message) {
        while (true) {
            try {
                System.out.print(message);
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    public static LocalDate date(String message) {
        while (true) {
            try {
                System.out.print(message + " (YYYY-MM-DD): ");
                return LocalDate.parse(sc.nextLine().trim());
            } catch (DateTimeParseException e) {
                System.out.println("Use the format YYYY-MM-DD, for example 2026-12-07.");
            }
        }
    }

    public static void pause() {
        System.out.println();
        System.out.print("Press Enter to continue...");
        sc.nextLine();
    }
}
