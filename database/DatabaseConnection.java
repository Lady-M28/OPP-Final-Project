package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/ride_delivery_system";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "Lasomone2022";


    private static Connection connection = null;


    private DatabaseConnection() {}


    public static Connection getConnection() throws SQLException {
        try {

            Class.forName("com.mysql.cj.jdbc.Driver");


            if (connection == null || connection.isClosed()) {

                connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                System.out.println("✓ Database connected successfully!");
            }

            return connection;

        } catch (ClassNotFoundException e) {

            System.err.println("✗ MySQL JDBC Driver not found!");
            System.err.println("Download from: https://dev.mysql.com/downloads/connector/j/");
            throw new SQLException("MySQL JDBC Driver not found", e);

        } catch (SQLException e) {
            System.err.println("✗ Database connection failed!");
            System.err.println("Check: 1) MySQL is running, 2) Database exists, 3) Credentials are correct");
            throw e;
        }
    }


    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("✓ Database connection closed");
            }
        } catch (SQLException e) {
            System.err.println("✗ Error closing connection: " + e.getMessage());
        }
    }


    public static boolean testConnection() {
        try {
            Connection conn = getConnection();
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Connection test failed: " + e.getMessage());
            return false;
        }
    }
}