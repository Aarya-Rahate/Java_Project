# Gym Membership & Fitness Tracker

A beginner-friendly Java console application using JDBC and your existing MariaDB database (`gym_management`).

## Requirements
- JDK 8 or newer
- VS Code with **Extension Pack for Java**
- XAMPP MariaDB running on `localhost:3306`
- Database and tables created using the SQL schema below
- JDBC driver JAR added to `lib/` (not included in this ZIP)

## 1. Database
If you have already created the seven tables, skip this step. Otherwise open phpMyAdmin > SQL and run `database/gym_management.sql`.

## 2. Add the JDBC driver
Put your `mysql-connector-j-26.10.0.jar` inside the `lib` folder.

The project includes `.vscode/settings.json`, which tells the VS Code Java extension to load JAR files from `lib/`.

**MariaDB note:** You are using MariaDB 10.11.19. MySQL Connector/J may connect using the `jdbc:mysql:` URL, but if you get a driver/protocol compatibility error, use the MariaDB Connector/J driver instead and change the URL in `DBConnection.java` to `jdbc:mariadb://localhost:3306/gym_management`.

## 3. Open in VS Code
1. Extract this ZIP.
2. In VS Code choose File > Open Folder.
3. Select the `GymFitnessTracker` folder.
4. Wait for Java projects to load.
5. Start MySQL in XAMPP. Apache is only needed to use phpMyAdmin; Java JDBC does not need Apache.
6. Open `src/Main.java` and click Run.

## 4. First admin login
The SQL file inserts an admin account:
- Username: `admin`
- Password: `admin123`

The application hashes passwords with Java SHA-256 before saving/checking them. The SQL file stores the matching SHA-256 hash for this initial account.

Change this password after first login. SHA-256 is used to avoid adding another dependency for this beginner project; for a real production system, use BCrypt or Argon2 with a per-password salt.

## 5. Roles
### Admin
- View dashboard
- Add and view members
- View users
- Add and view membership plans
- Create memberships
- View payments and record payments
- View all workout and fitness records
- View simple gym reports

### Member
- View own profile
- Browse plans
- View own memberships and payment history
- Record workouts and view own workout history
- Add a new fitness measurement and view progress

## Notes
- Members cannot choose another member's ID when recording workouts or measurements. The app uses the member ID linked to their login.
- IDs use AUTO_INCREMENT. Deleting a record does not renumber other records.
- The app uses PreparedStatement for SQL input.
- This is a console college project, not a production payment/authentication system.
