import database.DatabaseConnection;
import ui.LoginFrame;

import javax.swing.*;
import java.sql.SQLException;


public class Main {

    public static void main(String[] args) {
        System.out.println("==============================================");
        System.out.println("  Ride & Delivery Management System");
        System.out.println("==============================================");

        // Test database connection on startup
        System.out.println("\n[INFO] Testing database connection...");

        if (DatabaseConnection.testConnection()) {
            System.out.println("[SUCCESS] Database connection successful!");
            System.out.println("[INFO] Application ready to use.\n");

            // Set look and feel to system default for better appearance
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                System.err.println("[WARNING] Could not set system look and feel");
            }

            // way to start Swing applications
            SwingUtilities.invokeLater(() -> {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            });

        } else {
            System.err.println("[ERROR] Database connection failed!");
            System.err.println("\nPlease check:");
            System.err.println("1. MySQL server is running");
            System.err.println("2. Database 'ride_delivery_system' exists");
            System.err.println("3. Database credentials in DatabaseConnection.java are correct");
            System.err.println("4. MySQL JDBC driver JAR is in classpath");

            // Show error
            JOptionPane.showMessageDialog(null,
                    "Database connection failed!\n\n" +
                            "Please check:\n" +
                            "1. MySQL server is running\n" +
                            "2. Database 'ride_delivery_system' exists\n" +
                            "3. Credentials in DatabaseConnection.java are correct\n" +
                            "4. MySQL JDBC driver is in classpath",
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);

            System.exit(1);
        }

    }
}