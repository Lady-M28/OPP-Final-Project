package ui;

import dao.TripDAO;
import dao.DriverDAO;
import models.Trip;
import models.Driver;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;


public class AdminDashboard extends JFrame {
    private TripDAO tripDAO;
    private DriverDAO driverDAO;

    private JLabel totalTripsLabel;
    private JLabel pendingTripsLabel;
    private JLabel completedTripsLabel;
    private JLabel activeDriversLabel;
    private JTable allTripsTable;
    private JTable driversTable;
    private DefaultTableModel tripsTableModel;
    private DefaultTableModel driversTableModel;

    public AdminDashboard() {
        this.tripDAO = new TripDAO();
        this.driverDAO = new DriverDAO();

        initComponents();
        loadStatistics();
        loadAllTrips();
        loadAllDrivers();
    }

    private void initComponents() {
        setTitle("Admin Dashboard - System Overview");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Top Panel - Statistics
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 10, 10));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        totalTripsLabel = createStatLabel("Total Trips", "0", Color.BLUE);
        pendingTripsLabel = createStatLabel("Pending", "0", Color.ORANGE);
        completedTripsLabel = createStatLabel("Completed", "0", Color.GREEN);
        activeDriversLabel = createStatLabel("Active Drivers", "0", Color.CYAN);

        statsPanel.add(totalTripsLabel);
        statsPanel.add(pendingTripsLabel);
        statsPanel.add(completedTripsLabel);
        statsPanel.add(activeDriversLabel);

        add(statsPanel, BorderLayout.NORTH);

        // Center Panel - Split between Trips and Drivers
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);

        // All Trips Panel
        JPanel tripsPanel = new JPanel(new BorderLayout());
        tripsPanel.setBorder(BorderFactory.createTitledBorder("All Trips"));

        String[] tripsColumns = {"Trip ID", "Type", "Customer ID", "Driver ID", "Pickup",
                "Destination", "Fare", "Status"};
        tripsTableModel = new DefaultTableModel(tripsColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        allTripsTable = new JTable(tripsTableModel);
        JScrollPane tripsScrollPane = new JScrollPane(allTripsTable);

        JButton refreshTripsButton = new JButton("Refresh Trips");
        refreshTripsButton.addActionListener(e -> {
            loadAllTrips();
            loadStatistics();
        });

        tripsPanel.add(refreshTripsButton, BorderLayout.NORTH);
        tripsPanel.add(tripsScrollPane, BorderLayout.CENTER);

        // All Drivers Panel
        JPanel driversPanel = new JPanel(new BorderLayout());
        driversPanel.setBorder(BorderFactory.createTitledBorder("All Drivers"));

        String[] driversColumns = {"Driver ID", "Name", "Phone", "Vehicle Plate",
                "Available", "Rating", "Total Trips"};
        driversTableModel = new DefaultTableModel(driversColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        driversTable = new JTable(driversTableModel);
        JScrollPane driversScrollPane = new JScrollPane(driversTable);

        JButton refreshDriversButton = new JButton("Refresh Drivers");
        refreshDriversButton.addActionListener(e -> {
            loadAllDrivers();
            loadStatistics();
        });

        driversPanel.add(refreshDriversButton, BorderLayout.NORTH);
        driversPanel.add(driversScrollPane, BorderLayout.CENTER);

        splitPane.setTopComponent(tripsPanel);
        splitPane.setBottomComponent(driversPanel);
        splitPane.setDividerLocation(400);

        add(splitPane, BorderLayout.CENTER);

        // Bottom Panel - Actions
        JPanel bottomPanel = new JPanel(new FlowLayout());

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        bottomPanel.add(logoutButton);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JLabel createStatLabel(String title, String value, Color color) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createLineBorder(color, 2));
        panel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));

        JLabel valueLabel = new JLabel(value, SwingConstants.CENTER);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 24));
        valueLabel.setForeground(color);
        valueLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(valueLabel, BorderLayout.CENTER);

        return valueLabel;
    }

    private void loadStatistics() {

        int totalTrips = tripsTableModel.getRowCount();

        int pendingCount = 0;
        int completedCount = 0;
        for (int i = 0; i < tripsTableModel.getRowCount(); i++) {
            String status = (String) tripsTableModel.getValueAt(i, 7);
            if ("PENDING".equals(status)) pendingCount++;
            if ("COMPLETED".equals(status)) completedCount++;
        }

        int activeDrivers = 0;
        for (int i = 0; i < driversTableModel.getRowCount(); i++) {
            String available = (String) driversTableModel.getValueAt(i, 4);
            if ("Yes".equals(available)) activeDrivers++;
        }

        totalTripsLabel.setText(String.valueOf(totalTrips));
        pendingTripsLabel.setText(String.valueOf(pendingCount));
        completedTripsLabel.setText(String.valueOf(completedCount));
        activeDriversLabel.setText(String.valueOf(activeDrivers));
    }

    private void loadAllTrips() {
        tripsTableModel.setRowCount(0);

        // Load pending trips
        List<Trip> pendingTrips = tripDAO.getPendingTrips();
        for (Trip trip : pendingTrips) {
            addTripToTable(trip);
        }

    }

    private void loadAllDrivers() {
        driversTableModel.setRowCount(0);

        List<Driver> drivers = driverDAO.getAvailableDrivers();
        for (Driver driver : drivers) {
            Object[] row = {
                    driver.getId(),
                    driver.getName(),
                    driver.getPhone(),
                    driver.getVehiclePlate(),
                    driver.getIsAvailable() ? "Yes" : "No",
                    String.format("%.2f", driver.getRating()) + "★",
                    driver.getTotalTrips()
            };
            driversTableModel.addRow(row);
        }
    }

    private void addTripToTable(Trip trip) {
        Object[] row = {
                trip.getId(),
                trip.getTripType(),
                trip.getCustomerId(),
                trip.getDriverId() != null ? trip.getDriverId() : "Not assigned",
                trip.getPickup(),
                trip.getDestination(),
                String.format("$%.2f", trip.getFare()),
                trip.getStatus()
        };
        tripsTableModel.addRow(row);
    }
}