package ui;

import dao.TripDAO;
import dao.UserDAO;
import dao.PaymentDAO;
import dao.RatingDAO;
import models.Customer;
import models.Trip;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;


public class CustomerDashboard extends JFrame {
    private Customer customer;
    private TripDAO tripDAO;
    private UserDAO userDAO;
    private PaymentDAO paymentDAO;
    private RatingDAO ratingDAO;

    private JLabel walletLabel;
    private JTable tripsTable;
    private DefaultTableModel tableModel;

    public CustomerDashboard(Customer customer) {
        this.customer = customer;
        this.tripDAO = new TripDAO();
        this.userDAO = new UserDAO();
        this.paymentDAO = new PaymentDAO();
        this.ratingDAO = new RatingDAO();

        // Check customer data
        System.out.println("DEBUG: Customer logged in:");
        System.out.println("  ID: " + customer.getId());
        System.out.println("  Name: " + customer.getName());
        System.out.println("  Wallet: " + customer.getWallet());

        initComponents();
        loadTrips();
    }

    private void initComponents() {
        setTitle("Customer Dashboard - " + customer.getName());
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Top Panel - User Info
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel nameLabel = new JLabel("Welcome, " + customer.getName());
        nameLabel.setFont(new Font("Arial", Font.BOLD, 16));
        topPanel.add(nameLabel);

        topPanel.add(Box.createHorizontalStrut(30));

        walletLabel = new JLabel("Wallet: $" + String.format("%.2f", customer.getWallet()));
        walletLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        walletLabel.setForeground(new Color(0, 150, 0));
        topPanel.add(walletLabel);

        JButton addMoneyButton = new JButton("Add Money");
        addMoneyButton.addActionListener(e -> handleAddMoney());
        topPanel.add(addMoneyButton);

        add(topPanel, BorderLayout.NORTH);

        // Center Panel - Actions
        JPanel centerPanel = new JPanel(new BorderLayout());

        JPanel actionPanel = new JPanel(new FlowLayout());
        actionPanel.setBorder(BorderFactory.createTitledBorder("Actions"));

        JButton bookRideButton = new JButton("Book Ride");
        bookRideButton.setBackground(new Color(52, 152, 219));
        bookRideButton.setForeground(Color.WHITE);
        bookRideButton.setFocusPainted(false);
        bookRideButton.addActionListener(e -> handleBookRide());
        actionPanel.add(bookRideButton);

        JButton orderDeliveryButton = new JButton("Order Delivery");
        orderDeliveryButton.setBackground(new Color(46, 204, 113));
        orderDeliveryButton.setForeground(Color.WHITE);
        orderDeliveryButton.setFocusPainted(false);
        orderDeliveryButton.addActionListener(e -> handleOrderDelivery());
        actionPanel.add(orderDeliveryButton);

        JButton refreshButton = new JButton("Refresh Trips");
        refreshButton.addActionListener(e -> loadTrips());
        actionPanel.add(refreshButton);

        JButton logoutButton = new JButton("Logout");
        logoutButton.setBackground(new Color(231, 76, 60));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFocusPainted(false);
        logoutButton.addActionListener(e -> handleLogout());
        actionPanel.add(logoutButton);

        centerPanel.add(actionPanel, BorderLayout.NORTH);

        // Trips Table
        String[] columnNames = {"ID", "Type", "Pickup", "Destination", "Fare", "Status", "Driver ID", "Action"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };

        tripsTable = new JTable(tableModel);
        tripsTable.setRowHeight(25);
        tripsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));


        tripsTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = tripsTable.rowAtPoint(evt.getPoint());
                int col = tripsTable.columnAtPoint(evt.getPoint());

                if (col == 7 && row >= 0) { // Action column
                    String action = (String) tripsTable.getValueAt(row, 7);
                    Long tripId = (Long) tripsTable.getValueAt(row, 0);
                    String fareStr = (String) tripsTable.getValueAt(row, 4);

                    // FIX: Handle both comma and period decimal separators
                    Double fare = Double.parseDouble(fareStr.replace("$", "").replace(",", ".").trim());

                    if ("Pay".equals(action)) {
                        handlePayment(tripId, fare);
                    } else if ("Rate".equals(action)) {
                        handleRating(tripId);
                    } else if ("Done".equals(action)) {
                        JOptionPane.showMessageDialog(CustomerDashboard.this,
                                "This trip is complete.\nYou have already paid and rated.",
                                "Trip Complete",
                                JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tripsTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("My Trips (Click 'Action' to Pay/Rate)"));

        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
    }


    private void loadTrips() {
        tableModel.setRowCount(0); // Clear existing rows

        List<Trip> trips = tripDAO.getCustomerTrips(customer.getId());

        for (Trip trip : trips) {
            // Check payment and rating status
            boolean isPaid = paymentDAO.isPaymentDone(trip.getId());
            boolean isRated = ratingDAO.isRatingDone(trip.getId());

            String actionText = "";
            if (trip.getStatus().equals("COMPLETED") && !isPaid) {
                actionText = "Pay";
            } else if (trip.getStatus().equals("COMPLETED") && isPaid && !isRated) {
                actionText = "Rate";
            } else if (trip.getStatus().equals("COMPLETED") && isPaid && isRated) {
                actionText = "Done";
            } else {
                actionText = trip.getStatus();
            }

            Object[] row = {
                    trip.getId(),
                    trip.getTripType(),
                    trip.getPickup(),
                    trip.getDestination(),
                    String.format("$%.2f", trip.getFare()),
                    trip.getStatus(),
                    trip.getDriverId() != null ? trip.getDriverId() : "Not assigned",
                    actionText
            };
            tableModel.addRow(row);
        }
    }


    private void handleBookRide() {
        JTextField pickupField = new JTextField(20);
        JTextField destinationField = new JTextField(20);
        JSpinner passengerSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 6, 1));

        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        panel.add(new JLabel("Pickup Location:"));
        panel.add(pickupField);
        panel.add(new JLabel("Destination:"));
        panel.add(destinationField);
        panel.add(new JLabel("Passengers:"));
        panel.add(passengerSpinner);

        int result = JOptionPane.showConfirmDialog(this, panel,
                "Book a Ride", JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            String pickup = pickupField.getText().trim();
            String destination = destinationField.getText().trim();
            int passengers = (Integer) passengerSpinner.getValue();

            if (pickup.isEmpty() || destination.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please fill all fields",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            long tripId = tripDAO.createRide(customer.getId(), pickup, destination, passengers);

            if (tripId > 0) {
                JOptionPane.showMessageDialog(this,
                        "Ride booked successfully! Trip ID: " + tripId +
                                "\n\nWaiting for driver to accept..." +
                                "\nRefresh the table to see updates.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                loadTrips();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to book ride. Please try again.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleOrderDelivery() {
        JTextField pickupField = new JTextField(20);
        JTextField destinationField = new JTextField(20);
        JTextField itemField = new JTextField(20);
        JTextField recipientPhoneField = new JTextField(20);

        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.add(new JLabel("Pickup Location:"));
        panel.add(pickupField);
        panel.add(new JLabel("Destination:"));
        panel.add(destinationField);
        panel.add(new JLabel("Item Description:"));
        panel.add(itemField);
        panel.add(new JLabel("Recipient Phone:"));
        panel.add(recipientPhoneField);

        int result = JOptionPane.showConfirmDialog(this, panel,
                "Order Delivery", JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            String pickup = pickupField.getText().trim();
            String destination = destinationField.getText().trim();
            String item = itemField.getText().trim();
            String recipientPhone = recipientPhoneField.getText().trim();

            if (pickup.isEmpty() || destination.isEmpty() || item.isEmpty() || recipientPhone.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please fill all fields",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            long tripId = tripDAO.createDelivery(customer.getId(), pickup, destination, item, recipientPhone);

            if (tripId > 0) {
                JOptionPane.showMessageDialog(this,
                        "Delivery ordered successfully! Trip ID: " + tripId +
                                "\n\nWaiting for driver to accept..." +
                                "\nRefresh the table to see updates.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                loadTrips();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to order delivery. Please try again.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }


    private void handlePayment(Long tripId, Double fare) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Payment Details:\n\n" +
                        "Trip ID: #" + tripId + "\n" +
                        "Amount: $" + String.format("%.2f", fare) + "\n\n" +
                        "Current Wallet Balance: $" + String.format("%.2f", customer.getWallet()) + "\n" +
                        "Balance After Payment: $" + String.format("%.2f", customer.getWallet() - fare) + "\n\n" +
                        "Proceed with payment?",
                "Confirm Payment",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            if (customer.getWallet() < fare) {
                JOptionPane.showMessageDialog(this,
                        "Insufficient Funds!\n\n" +
                                "Your Wallet: $" + String.format("%.2f", customer.getWallet()) + "\n" +
                                "Required: $" + String.format("%.2f", fare) + "\n" +
                                "Shortage: $" + String.format("%.2f", fare - customer.getWallet()) + "\n\n" +
                                "Please add money to your wallet first.",
                        "Payment Failed",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (paymentDAO.processPayment(tripId, customer.getId(), fare, "WALLET")) {
                // Update local customer wallet
                customer.setWallet(customer.getWallet() - fare);
                walletLabel.setText("Wallet: $" + String.format("%.2f", customer.getWallet()));

                JOptionPane.showMessageDialog(this,
                        "Payment Successful!\n\n" +
                                "Paid: $" + String.format("%.2f", fare) + "\n" +
                                "Remaining Balance: $" + String.format("%.2f", customer.getWallet()) + "\n\n" +
                                "You can now rate your driver!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

                loadTrips(); // Refresh table to show "Rate" button
            } else {
                JOptionPane.showMessageDialog(this,
                        "Payment processing failed.\nPlease try again.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleRating(Long tripId) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Title
        JLabel titleLabel = new JLabel("How was your trip?");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(titleLabel, BorderLayout.NORTH);

        // Center panel with stars and comment
        JPanel centerPanel = new JPanel(new GridLayout(3, 1, 5, 5));

        // Stars selector
        JPanel starsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        starsPanel.add(new JLabel("Rating:"));
        JSpinner starsSpinner = new JSpinner(new SpinnerNumberModel(5, 1, 5, 1));
        ((JSpinner.DefaultEditor) starsSpinner.getEditor()).getTextField().setColumns(3);
        starsPanel.add(starsSpinner);
        starsPanel.add(new JLabel("⭐ stars (1-5)"));

        // Comment label
        JLabel commentLabel = new JLabel("Comment (optional):");

        // Comment area
        JTextArea commentArea = new JTextArea(4, 25);
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);
        commentArea.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        JScrollPane scrollPane = new JScrollPane(commentArea);

        centerPanel.add(starsPanel);
        centerPanel.add(commentLabel);
        centerPanel.add(scrollPane);

        panel.add(centerPanel, BorderLayout.CENTER);

        int result = JOptionPane.showConfirmDialog(this, panel,
                "Rate Your Trip #" + tripId,
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            int stars = (Integer) starsSpinner.getValue();
            String comment = commentArea.getText().trim();

            if (comment.isEmpty()) {
                comment = "No comment provided";
            }

            if (ratingDAO.submitRating(tripId, stars, comment)) {
                String starDisplay = "⭐".repeat(stars);

                JOptionPane.showMessageDialog(this,
                        "Thank you for your feedback!\n\n" +
                                "Rating: " + starDisplay + " (" + stars + "/5)\n" +
                                "Comment: " + (comment.equals("No comment provided") ? "None" : comment.substring(0, Math.min(comment.length(), 50)) + "..."),
                        "Rating Submitted",
                        JOptionPane.INFORMATION_MESSAGE);

                loadTrips(); // Refresh table to show "Done"
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to submit rating.\nPlease try again.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }


    private void handleAddMoney() {
        String input = JOptionPane.showInputDialog(this,
                "Enter amount to add to wallet:",
                "Add Money",
                JOptionPane.QUESTION_MESSAGE);

        if (input != null && !input.trim().isEmpty()) {
            try {
                double amount = Double.parseDouble(input);

                if (amount <= 0) {
                    JOptionPane.showMessageDialog(this,
                            "Amount must be greater than zero",
                            "Invalid Amount",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (amount > 10000) {
                    JOptionPane.showMessageDialog(this,
                            "Maximum amount per transaction is $10,000",
                            "Amount Too Large",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                customer.addToWallet(amount);
                userDAO.updateWallet(customer.getId(), customer.getWallet());

                walletLabel.setText("Wallet: $" + String.format("%.2f", customer.getWallet()));

                JOptionPane.showMessageDialog(this,
                        "Successfully added $" + String.format("%.2f", amount) + " to wallet!\n\n" +
                                "New balance: $" + String.format("%.2f", customer.getWallet()),
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                        "Invalid amount. Please enter a valid number.",
                        "Invalid Input",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }


    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}