package dao;

import database.DatabaseConnection;

import java.sql.*;


public class RatingDAO {


    public boolean submitRating(Long tripId, int stars, String comment) {
        String ratingQuery = "INSERT INTO ratings (trip_id, stars, comment) VALUES (?, ?, ?)";
        String getDriverQuery = "SELECT driver_id FROM trips WHERE id = ?";

        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // Validate stars (1-5)
            if (stars < 1 || stars > 5) {
                System.err.println("✗ Invalid rating: " + stars + " (must be 1-5)");
                return false;
            }

            // Get driver ID from trip
            PreparedStatement getDriverStmt = conn.prepareStatement(getDriverQuery);
            getDriverStmt.setLong(1, tripId);
            ResultSet rs = getDriverStmt.executeQuery();

            Long driverId = null;
            if (rs.next()) {
                driverId = rs.getLong("driver_id");
            }

            if (driverId == null) {
                System.err.println("✗ No driver assigned to this trip");
                conn.rollback();
                return false;
            }

            // Insert rating
            PreparedStatement ratingStmt = conn.prepareStatement(ratingQuery);
            ratingStmt.setLong(1, tripId);
            ratingStmt.setInt(2, stars);
            ratingStmt.setString(3, comment);
            int rows = ratingStmt.executeUpdate();

            System.out.println("DEBUG: Rating inserted, rows: " + rows);

            // Update driver average rating
            updateDriverRating(conn, driverId);

            conn.commit();
            conn.setAutoCommit(true);

            System.out.println("✓ Rating submitted: " + stars + " stars");
            return true;

        } catch (SQLException e) {
            System.err.println("✗ Rating submission failed: " + e.getMessage());
            e.printStackTrace();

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


    private void updateDriverRating(Connection conn, Long driverId) throws SQLException {
        String query = "SELECT AVG(r.stars) as avg_rating " +
                "FROM ratings r " +
                "JOIN trips t ON r.trip_id = t.id " +
                "WHERE t.driver_id = ?";

        PreparedStatement stmt = conn.prepareStatement(query);
        stmt.setLong(1, driverId);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            double avgRating = rs.getDouble("avg_rating");

            String updateQuery = "UPDATE drivers SET rating = ? WHERE user_id = ?";
            PreparedStatement updateStmt = conn.prepareStatement(updateQuery);
            updateStmt.setDouble(1, avgRating);
            updateStmt.setLong(2, driverId);
            updateStmt.executeUpdate();

            System.out.println("DEBUG: Driver " + driverId + " rating updated to: " + avgRating);
        }
    }


    public boolean isRatingDone(Long tripId) {
        String query = "SELECT id FROM ratings WHERE trip_id = ?";

        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setLong(1, tripId);
            ResultSet rs = stmt.executeQuery();

            return rs.next();

        } catch (SQLException e) {
            System.err.println("✗ Error checking rating: " + e.getMessage());
            return false;
        }
    }
}