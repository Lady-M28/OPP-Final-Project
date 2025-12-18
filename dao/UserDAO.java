package dao;

import database.DatabaseConnection;
import models.User;
import models.Customer;
import models.Driver;

import java.sql.*;


public class UserDAO {


    public boolean registerCustomer(String name, String phone, String password, double initialWallet) {
        String userQuery = "INSERT INTO users (name, phone, password, user_type) VALUES (?, ?, ?, 'CUSTOMER')";
        String customerQuery = "INSERT INTO customers (user_id, wallet) VALUES (?, ?)";

        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Start transaction


            PreparedStatement userStmt = conn.prepareStatement(userQuery, Statement.RETURN_GENERATED_KEYS);
            userStmt.setString(1, name);
            userStmt.setString(2, phone);
            userStmt.setString(3, password);
            int userRows = userStmt.executeUpdate();

            System.out.println("DEBUG: Inserted " + userRows + " row(s) into users table");

            // auto-generated user ID
            ResultSet rs = userStmt.getGeneratedKeys();
            long userId = 0;
            if (rs.next()) {
                userId = rs.getLong(1);
                System.out.println("DEBUG: Generated user ID: " + userId);
            } else {
                System.err.println("ERROR: Failed to get user ID");
                conn.rollback();
                return false;
            }

            // Insert into customers table
            PreparedStatement customerStmt = conn.prepareStatement(customerQuery);
            customerStmt.setLong(1, userId);
            customerStmt.setDouble(2, initialWallet);
            int customerRows = customerStmt.executeUpdate();

            System.out.println("DEBUG: Inserted " + customerRows + " row(s) into customers table");

            // Commit transaction
            conn.commit();
            conn.setAutoCommit(true);

            System.out.println("✓ Customer registered successfully with ID: " + userId);
            return true;

        } catch (SQLException e) {
            System.err.println("✗ Registration failed: " + e.getMessage());
            e.printStackTrace();

            // Rollback on error
            if (conn != null) {
                try {
                    conn.rollback();
                    conn.setAutoCommit(true);
                } catch (SQLException rollbackEx) {
                    System.err.println("Rollback failed: " + rollbackEx.getMessage());
                }
            }
            return false;
        }
    }


    public boolean registerDriver(String name, String phone, String password, String vehiclePlate) {
        String userQuery = "INSERT INTO users (name, phone, password, user_type) VALUES (?, ?, ?, 'DRIVER')";
        String driverQuery = "INSERT INTO drivers (user_id, vehicle_plate, is_available, rating) VALUES (?, ?, TRUE, 0.0)";

        try {
            Connection conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            PreparedStatement userStmt = conn.prepareStatement(userQuery, Statement.RETURN_GENERATED_KEYS);
            userStmt.setString(1, name);
            userStmt.setString(2, phone);
            userStmt.setString(3, password);
            userStmt.executeUpdate();

            ResultSet rs = userStmt.getGeneratedKeys();
            long userId = 0;
            if (rs.next()) {
                userId = rs.getLong(1);
            }

            PreparedStatement driverStmt = conn.prepareStatement(driverQuery);
            driverStmt.setLong(1, userId);
            driverStmt.setString(2, vehiclePlate);
            driverStmt.executeUpdate();

            conn.commit();
            conn.setAutoCommit(true);

            System.out.println("✓ Driver registered successfully with ID: " + userId);
            return true;

        } catch (SQLException e) {
            System.err.println("✗ Registration failed: " + e.getMessage());
            return false;
        }
    }


    public User login(String phone, String password) {
        String query = "SELECT u.*, c.wallet, d.vehicle_plate, d.is_available, d.rating, d.total_trips " +
                "FROM users u " +
                "LEFT JOIN customers c ON u.id = c.user_id " +
                "LEFT JOIN drivers d ON u.id = d.user_id " +
                "WHERE u.phone = ? AND u.password = ?";

        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, phone);
            stmt.setString(2, password);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String userType = rs.getString("user_type");

                if ("CUSTOMER".equals(userType)) {
                    Customer customer = new Customer(
                            rs.getLong("id"),
                            rs.getString("name"),
                            rs.getString("phone"),
                            rs.getString("password"),
                            rs.getDouble("wallet")
                    );
                    System.out.println("✓ Customer logged in: " + customer.getName());
                    return customer;

                } else if ("DRIVER".equals(userType)) {
                    Driver driver = new Driver(
                            rs.getLong("id"),
                            rs.getString("name"),
                            rs.getString("phone"),
                            rs.getString("password"),
                            rs.getString("vehicle_plate"),
                            rs.getBoolean("is_available"),
                            rs.getDouble("rating"),
                            rs.getInt("total_trips")
                    );
                    System.out.println("✓ Driver logged in: " + driver.getName());
                    return driver;
                }
            }

            System.out.println("✗ Login failed: Invalid credentials");
            return null;

        } catch (SQLException e) {
            System.err.println("✗ Login error: " + e.getMessage());
            return null;
        }
    }


    public boolean updateWallet(Long customerId, double newBalance) {
        String query = "UPDATE customers SET wallet = ? WHERE user_id = ?";

        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setDouble(1, newBalance);
            stmt.setLong(2, customerId);

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("✗ Wallet update failed: " + e.getMessage());
            return false;
        }
    }
}