
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DBConnection {

    private static final String URL = "jdbc:sqlite:gym.db";

    
    public static Connection getConnection() throws SQLException {
        Connection con = DriverManager.getConnection(URL);
        try (Statement st = con.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON"); 
        }
        return con;
    }

    public static void initializeDatabase() {
        String plans = "CREATE TABLE IF NOT EXISTS plans ("
                + "plan_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "plan_name TEXT NOT NULL UNIQUE,"
                + "duration_months INTEGER NOT NULL,"
                + "fee REAL NOT NULL)";

        String members = "CREATE TABLE IF NOT EXISTS members ("
                + "member_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "name TEXT NOT NULL,"
                + "phone TEXT NOT NULL UNIQUE,"
                + "email TEXT,"
                + "gender TEXT,"
                + "join_date TEXT NOT NULL,"
                + "expiry_date TEXT NOT NULL,"
                + "plan_id INTEGER NOT NULL,"
                + "FOREIGN KEY (plan_id) REFERENCES plans(plan_id))";

        String payments = "CREATE TABLE IF NOT EXISTS payments ("
                + "payment_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "member_id INTEGER NOT NULL,"
                + "amount REAL NOT NULL,"
                + "payment_date TEXT NOT NULL,"
                + "mode TEXT,"
                + "FOREIGN KEY (member_id) REFERENCES members(member_id))";

        String defaultPlans = "INSERT OR IGNORE INTO plans (plan_name, duration_months, fee) VALUES "
                + "('Monthly', 1, 1000), ('Quarterly', 3, 2700), ('Yearly', 12, 9000)";

        try (Connection con = getConnection(); Statement st = con.createStatement()) {
            st.execute(plans);
            st.execute(members);
            st.execute(payments);
            st.execute(defaultPlans);
            System.out.println("Database ready.");
        } catch (SQLException e) {
            System.out.println("Database setup failed: " + e.getMessage());
        }
    }
}