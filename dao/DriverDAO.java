package dao;

import database.DatabaseConnection;
import models.Driver;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class DriverDAO {


    public List<Driver> getAvailableDrivers() {
        List<Driver> drivers = new ArrayList<>();
        String query = "SELECT u.*, d.vehicle_plate, d.is_available, d.rating, d.total_trips " +
                "FROM users u " +
                "JOIN drivers d ON u.id = d.user_id " +
                "WHERE d.is_available = TRUE";

        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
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
                drivers.add(driver);
            }

            System.out.println("✓ Found " + drivers.size() + " available drivers");

        } catch (SQLException e) {
            System.err.println("✗ Error fetching available drivers: " + e.getMessage());
        }

        return drivers;
    }


    public boolean updateAvailability(Long driverId, boolean isAvailable) {
        String query = "UPDATE drivers SET is_available = ? WHERE user_id = ?";

        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setBoolean(1, isAvailable);
            stmt.setLong(2, driverId);

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected >= 0) {  // MySQL retourne 0 si pas de changement, mais c'est OK
                System.out.println("✓ Driver " + driverId + " availability set to: " + (isAvailable ? "Available" : "Busy"));
                return true;
            } else {
                System.err.println("✗ No rows updated for driver ID: " + driverId);
                return false;
            }

        } catch (SQLException e) {
            System.err.println("✗ Error updating driver availability: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }


    public boolean updateRating(Long driverId, int newRating) {
        // First, get current rating and total trips
        String getQuery = "SELECT rating, total_trips FROM drivers WHERE user_id = ?";
        String updateQuery = "UPDATE drivers SET rating = ? WHERE user_id = ?";

        try {
            Connection conn = DatabaseConnection.getConnection();

            PreparedStatement getStmt = conn.prepareStatement(getQuery);
            getStmt.setLong(1, driverId);
            ResultSet rs = getStmt.executeQuery();

            if (rs.next()) {
                double currentRating = rs.getDouble("rating");
                int totalTrips = rs.getInt("total_trips");

                // Calculate new average rating
                double newAvgRating = ((currentRating * totalTrips) + newRating) / (totalTrips + 1);

                PreparedStatement updateStmt = conn.prepareStatement(updateQuery);
                updateStmt.setDouble(1, newAvgRating);
                updateStmt.setLong(2, driverId);

                int rowsAffected = updateStmt.executeUpdate();

                if (rowsAffected > 0) {
                    System.out.println("✓ Driver rating updated: " + String.format("%.2f", newAvgRating));
                    return true;
                }
            }

            return false;

        } catch (SQLException e) {
            System.err.println("✗ Error updating driver rating: " + e.getMessage());
            return false;
        }
    }

    public boolean incrementTripCount(Long driverId) {
        String query = "UPDATE drivers SET total_trips = total_trips + 1 WHERE user_id = ?";

        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setLong(1, driverId);

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("✗ Error incrementing trip count: " + e.getMessage());
            return false;
        }
    }


    public Driver getDriverById(Long driverId) {
        String query = "SELECT u.*, d.vehicle_plate, d.is_available, d.rating, d.total_trips " +
                "FROM users u " +
                "JOIN drivers d ON u.id = d.user_id " +
                "WHERE u.id = ?";

        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setLong(1, driverId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Driver(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("password"),
                        rs.getString("vehicle_plate"),
                        rs.getBoolean("is_available"),
                        rs.getDouble("rating"),
                        rs.getInt("total_trips")
                );
            }

        } catch (SQLException e) {
            System.err.println("✗ Error fetching driver: " + e.getMessage());
        }

        return null;
    }
}