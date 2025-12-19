package testall;

import utilities.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class TestInsertData {
    public static void main(String[] args) {
        String sql = "INSERT INTO AccountHolder (Username, PasswordHash, Email, FullName, Role) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "admin");
            stmt.setString(2, "admin123");
            stmt.setString(3, "admin@finance.com");
            stmt.setString(4, "System Admin");
            stmt.setString(5, "Admin");

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                System.out.println("Data inserted successfully!");
            }
        
        } catch (SQLException e) {
            System.out.println("Error inserting data: " + e.getMessage());
        }
    }
}

