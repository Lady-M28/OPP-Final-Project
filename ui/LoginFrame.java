package ui;

import dao.UserDAO;
import models.User;
import models.Customer;
import models.Driver;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;


public class LoginFrame extends JFrame {
    private JTextField phoneField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private JComboBox<String> userTypeCombo;

    private UserDAO userDAO;

    public LoginFrame() {
        userDAO = new UserDAO();
        initComponents();
    }

    private void initComponents() {
        setTitle("Ride & Delivery System - Login");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center on screen
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title Label
        JLabel titleLabel = new JLabel("Welcome to Ride & Delivery System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(titleLabel, gbc);

        // Phone Label and Field
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        add(new JLabel("Phone Number:"), gbc);

        phoneField = new JTextField(15);
        gbc.gridx = 1;
        add(phoneField, gbc);

        // Password Label and Field
        gbc.gridx = 0;
        gbc.gridy = 2;
        add(new JLabel("Password:"), gbc);

        passwordField = new JPasswordField(15);
        gbc.gridx = 1;
        add(passwordField, gbc);

        // User Type Label and ComboBox
        gbc.gridx = 0;
        gbc.gridy = 3;
        add(new JLabel("Login As:"), gbc);

        userTypeCombo = new JComboBox<>(new String[]{"Customer", "Driver"});
        gbc.gridx = 1;
        add(userTypeCombo, gbc);

        // Login Button
        loginButton = new JButton("Login");
        loginButton.addActionListener(e -> handleLogin());
        gbc.gridx = 0;
        gbc.gridy = 4;
        add(loginButton, gbc);

        // Register Button
        registerButton = new JButton("Register");
        registerButton.addActionListener(e -> handleRegister());
        gbc.gridx = 1;
        add(registerButton, gbc);

        // Allow Enter key to login
        passwordField.addActionListener(e -> handleLogin());
    }


    private void handleLogin() {
        String phone = phoneField.getText().trim();
        String password = new String(passwordField.getPassword());

        // Validation
        if (phone.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter phone number and password",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Attempt login
        User user = userDAO.login(phone, password);

        if (user != null) {
            // Check user type matches selection
            String selectedType = (String) userTypeCombo.getSelectedItem();

            if ((selectedType.equals("Customer") && user instanceof Customer) ||
                    (selectedType.equals("Driver") && user instanceof Driver)) {

                JOptionPane.showMessageDialog(this,
                        "Login successful! Welcome " + user.getName(),
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

                // Open appropriate dashboard
                if (user instanceof Customer) {
                    new CustomerDashboard((Customer) user).setVisible(true);
                } else if (user instanceof Driver) {
                    new DriverDashboard((Driver) user).setVisible(true);
                }

                // Close login window
                dispose();

            } else {
                JOptionPane.showMessageDialog(this,
                        "User type mismatch. Please select correct user type.",
                        "Login Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "Invalid phone number or password",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE);
        }

        // Clear password field
        passwordField.setText("");
    }


    private void handleRegister() {
        String selectedType = (String) userTypeCombo.getSelectedItem();

        if (selectedType.equals("Customer")) {
            showCustomerRegistration();
        } else {
            showDriverRegistration();
        }
    }

    private void showCustomerRegistration() {
        JTextField nameField = new JTextField(15);
        JTextField phoneField = new JTextField(15);
        JPasswordField passField = new JPasswordField(15);
        JTextField walletField = new JTextField("1000.0", 15);

        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Phone:"));
        panel.add(phoneField);
        panel.add(new JLabel("Password:"));
        panel.add(passField);
        panel.add(new JLabel("Initial Wallet:"));
        panel.add(walletField);

        int result = JOptionPane.showConfirmDialog(this, panel,
                "Register Customer", JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String phone = phoneField.getText().trim();
            String password = new String(passField.getPassword());
            double wallet = Double.parseDouble(walletField.getText());

            if (userDAO.registerCustomer(name, phone, password, wallet)) {
                JOptionPane.showMessageDialog(this,
                        "Customer registered successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Registration failed. Phone number may already exist.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showDriverRegistration() {
        JTextField nameField = new JTextField(15);
        JTextField phoneField = new JTextField(15);
        JPasswordField passField = new JPasswordField(15);
        JTextField vehicleField = new JTextField(15);

        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Phone:"));
        panel.add(phoneField);
        panel.add(new JLabel("Password:"));
        panel.add(passField);
        panel.add(new JLabel("Vehicle Plate:"));
        panel.add(vehicleField);

        int result = JOptionPane.showConfirmDialog(this, panel,
                "Register Driver", JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String phone = phoneField.getText().trim();
            String password = new String(passField.getPassword());
            String vehicle = vehicleField.getText().trim();

            if (userDAO.registerDriver(name, phone, password, vehicle)) {
                JOptionPane.showMessageDialog(this,
                        "Driver registered successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Registration failed. Phone or vehicle plate may already exist.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}