package utilities;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/finance_automation_db";
    private static final String USER = "root"; // change if needed
    private static final String PASSWORD = ""; // your MySQL password

    public static Connection getConnection() {
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("");
        } catch (SQLException e) {
            System.out.println(" " + e.getMessage());
        }
        return conn;
    }
}
