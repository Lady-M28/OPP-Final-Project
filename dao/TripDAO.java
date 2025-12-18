package dao;

import database.DatabaseConnection;
import models.Trip;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class TripDAO {


    public long createRide(Long customerId, String pickup, String destination, int passengerCount) {
        String tripQuery = "INSERT INTO trips (customer_id, pickup_location, destination, fare, status, trip_type) " +
                "VALUES (?, ?, ?, ?, 'PENDING', 'RIDE')";
        String rideQuery = "INSERT INTO rides (trip_id, passenger_count) VALUES (?, ?)";

        try {
            Connection conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // Calculate fare
            double fare = 50.0 + (Math.random() * 200);

            // Insert trip
            PreparedStatement tripStmt = conn.prepareStatement(tripQuery, Statement.RETURN_GENERATED_KEYS);
            tripStmt.setLong(1, customerId);
            tripStmt.setString(2, pickup);
            tripStmt.setString(3, destination);
            tripStmt.setDouble(4, fare);

            int rowsAffected = tripStmt.executeUpdate();
            System.out.println("DEBUG: Rows inserted in trips table: " + rowsAffected);

            ResultSet rs = tripStmt.getGeneratedKeys();
            long tripId = 0;
            if (rs.next()) {
                tripId = rs.getLong(1);
                System.out.println("DEBUG: Generated trip ID: " + tripId);
            } else {
                System.err.println("ERROR: No trip ID generated!");
                conn.rollback();
                return -1;
            }

            // Insert ride details
            PreparedStatement rideStmt = conn.prepareStatement(rideQuery);
            rideStmt.setLong(1, tripId);
            rideStmt.setInt(2, passengerCount);
            int rideRows = rideStmt.executeUpdate();
            System.out.println("DEBUG: Rows inserted in rides table: " + rideRows);

            conn.commit();
            conn.setAutoCommit(true);

            System.out.println("✓ Ride created with ID: " + tripId + ", Fare: $" + String.format("%.2f", fare));
            return tripId;

        } catch (SQLException e) {
            System.err.println("✗ Failed to create ride!");
            System.err.println("SQL Error Code: " + e.getErrorCode());
            System.err.println("SQL State: " + e.getSQLState());
            System.err.println("Error Message: " + e.getMessage());
            e.printStackTrace(); // This will show the full error

            try {
                Connection conn = DatabaseConnection.getConnection();
                conn.rollback();
            } catch (SQLException rollbackEx) {
                System.err.println("Rollback failed: " + rollbackEx.getMessage());
            }

            return -1;
        }
    }

    public long createDelivery(Long customerId, String pickup, String destination,
                               String itemDescription, String recipientPhone) {
        String tripQuery = "INSERT INTO trips (customer_id, pickup_location, destination, fare, status, trip_type) " +
                "VALUES (?, ?, ?, ?, 'PENDING', 'DELIVERY')";
        String deliveryQuery = "INSERT INTO deliveries (trip_id, item_description, recipient_phone) VALUES (?, ?, ?)";

        try {
            Connection conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            double fare = 30.0 + (Math.random() * 150);

            PreparedStatement tripStmt = conn.prepareStatement(tripQuery, Statement.RETURN_GENERATED_KEYS);
            tripStmt.setLong(1, customerId);
            tripStmt.setString(2, pickup);
            tripStmt.setString(3, destination);
            tripStmt.setDouble(4, fare);

            int rowsAffected = tripStmt.executeUpdate();
            System.out.println("DEBUG: Rows inserted in trips table: " + rowsAffected);

            ResultSet rs = tripStmt.getGeneratedKeys();
            long tripId = 0;
            if (rs.next()) {
                tripId = rs.getLong(1);
                System.out.println("DEBUG: Generated trip ID: " + tripId);
            } else {
                System.err.println("ERROR: No trip ID generated!");
                conn.rollback();
                return -1;
            }

            PreparedStatement deliveryStmt = conn.prepareStatement(deliveryQuery);
            deliveryStmt.setLong(1, tripId);
            deliveryStmt.setString(2, itemDescription);
            deliveryStmt.setString(3, recipientPhone);
            int deliveryRows = deliveryStmt.executeUpdate();
            System.out.println("DEBUG: Rows inserted in deliveries table: " + deliveryRows);

            conn.commit();
            conn.setAutoCommit(true);

            System.out.println("✓ Delivery created with ID: " + tripId + ", Fare: $" + String.format("%.2f", fare));
            return tripId;

        } catch (SQLException e) {
            System.err.println("✗ Failed to create delivery!");
            System.err.println("SQL Error Code: " + e.getErrorCode());
            System.err.println("SQL State: " + e.getSQLState());
            System.err.println("Error Message: " + e.getMessage());
            e.printStackTrace();

            try {
                Connection conn = DatabaseConnection.getConnection();
                conn.rollback();
            } catch (SQLException rollbackEx) {
                System.err.println("Rollback failed: " + rollbackEx.getMessage());
            }

            return -1;
        }
    }

    public List<Trip> getPendingTrips() {
        List<Trip> trips = new ArrayList<>();
        String query = "SELECT * FROM trips WHERE status = 'PENDING' ORDER BY created_at DESC";

        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            int count = 0;
            while (rs.next()) {
                Trip trip = new Trip(
                        rs.getLong("id"),
                        rs.getLong("customer_id"),
                        null, // No driver assigned yet
                        rs.getString("pickup_location"),
                        rs.getString("destination"),
                        rs.getDouble("fare"),
                        rs.getString("status"),
                        rs.getString("trip_type")
                );
                trips.add(trip);
                count++;
            }

            System.out.println("DEBUG: Found " + count + " pending trips");

        } catch (SQLException e) {
            System.err.println("✗ Error fetching pending trips: " + e.getMessage());
            e.printStackTrace();
        }

        return trips;
    }


    public List<Trip> getCustomerTrips(Long customerId) {
        List<Trip> trips = new ArrayList<>();
        String query = "SELECT * FROM trips WHERE customer_id = ? ORDER BY created_at DESC";

        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setLong(1, customerId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Trip trip = new Trip(
                        rs.getLong("id"),
                        rs.getLong("customer_id"),
                        rs.getObject("driver_id") != null ? rs.getLong("driver_id") : null,
                        rs.getString("pickup_location"),
                        rs.getString("destination"),
                        rs.getDouble("fare"),
                        rs.getString("status"),
                        rs.getString("trip_type")
                );
                trips.add(trip);
            }

        } catch (SQLException e) {
            System.err.println("✗ Error fetching customer trips: " + e.getMessage());
        }

        return trips;
    }


    public List<Trip> getDriverTrips(Long driverId) {
        List<Trip> trips = new ArrayList<>();
        String query = "SELECT * FROM trips WHERE driver_id = ? ORDER BY created_at DESC";

        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setLong(1, driverId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Trip trip = new Trip(
                        rs.getLong("id"),
                        rs.getLong("customer_id"),
                        rs.getLong("driver_id"),
                        rs.getString("pickup_location"),
                        rs.getString("destination"),
                        rs.getDouble("fare"),
                        rs.getString("status"),
                        rs.getString("trip_type")
                );
                trips.add(trip);
            }

        } catch (SQLException e) {
            System.err.println("✗ Error fetching driver trips: " + e.getMessage());
        }

        return trips;
    }


    public boolean updateTripStatus(Long tripId, String newStatus, Long driverId) {
        String query = "UPDATE trips SET status = ?, driver_id = ? WHERE id = ?";

        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, newStatus);
            stmt.setLong(2, driverId);
            stmt.setLong(3, tripId);

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("✓ Trip #" + tripId + " status updated to: " + newStatus);
                return true;
            }
            return false;

        } catch (SQLException e) {
            System.err.println("✗ Error updating trip status: " + e.getMessage());
            return false;
        }
    }

     boolean cancelTrip(Long tripId) {
        String query = "UPDATE trips SET status = 'CANCELLED' WHERE id = ?";

        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setLong(1, tripId);

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("✗ Error cancelling trip: " + e.getMessage());
            return false;
        }
    }
}