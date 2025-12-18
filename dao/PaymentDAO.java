package dao;

import database.DatabaseConnection;
import models.Payment;

import java.sql.*;


public class PaymentDAO {


    public boolean processPayment(Long tripId, Long customerId, Double amount, String method) {
        String paymentQuery = "INSERT INTO payments (trip_id, amount, method) VALUES (?, ?, ?)";
        String updateWalletQuery = "UPDATE customers SET wallet = wallet - ? WHERE user_id = ?";
        String checkWalletQuery = "SELECT wallet FROM customers WHERE user_id = ?";

        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Start transaction

            // Check money
            PreparedStatement checkStmt = conn.prepareStatement(checkWalletQuery);
            checkStmt.setLong(1, customerId);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                double currentWallet = rs.getDouble("wallet");
                System.out.println("DEBUG: Current wallet: CFA" + currentWallet + ", Amount to pay: CFA" + amount);

                if (currentWallet < amount) {
                    System.err.println("✗ Insufficient funds!");
                    conn.rollback();
                    return false;
                }
            } else {
                System.err.println("✗ Customer not found!");
                conn.rollback();
                return false;
            }

            // from wallet
            PreparedStatement walletStmt = conn.prepareStatement(updateWalletQuery);
            walletStmt.setDouble(1, amount);
            walletStmt.setLong(2, customerId);
            int walletRows = walletStmt.executeUpdate();
            System.out.println("DEBUG: Wallet updated, rows affected: " + walletRows);

            // Record payment
            PreparedStatement paymentStmt = conn.prepareStatement(paymentQuery, Statement.RETURN_GENERATED_KEYS);
            paymentStmt.setLong(1, tripId);
            paymentStmt.setDouble(2, amount);
            paymentStmt.setString(3, method);
            int paymentRows = paymentStmt.executeUpdate();
            System.out.println("DEBUG: Payment recorded, rows affected: " + paymentRows);

            // Commit transaction
            conn.commit();
            conn.setAutoCommit(true);

            System.out.println("✓ Payment processed successfully! Amount: CFA" + amount);
            return true;

        } catch (SQLException e) {
            System.err.println("✗ Payment processing failed: " + e.getMessage());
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


    public boolean isPaymentDone(Long tripId) {
        String query = "SELECT id FROM payments WHERE trip_id = ?";

        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setLong(1, tripId);
            ResultSet rs = stmt.executeQuery();

            return rs.next();

        } catch (SQLException e) {
            System.err.println("✗ Error checking payment: " + e.getMessage());
            return false;
        }
    }
}