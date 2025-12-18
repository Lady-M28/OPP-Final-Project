package ui;

import dao.TripDAO;
import dao.DriverDAO;
import models.Driver;
import models.Trip;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;


public class DriverDashboard extends JFrame {
    private Driver driver;
    private TripDAO tripDAO;
    private DriverDAO driverDAO;

    private JLabel statusLabel;
    private JLabel ratingLabel;
    private JLabel tripsCountLabel;
    private JTable pendingTripsTable;
    private JTable myTripsTable;
    private DefaultTableModel pendingTableModel;
    private DefaultTableModel myTripsTableModel;

    public DriverDashboard(Driver driver) {
        this.driver = driver;
        this.tripDAO = new TripDAO();
        this.driverDAO = new DriverDAO();

        // Check driver data on login
        System.out.println("DEBUG: Driver Dashboard opened:");
        System.out.println("  ID: " + driver.getId());
        System.out.println("  Name: " + driver.getName());
        System.out.println("  Vehicle: " + driver.getVehiclePlate());
        System.out.println("  Available: " + driver.getIsAvailable());
        System.out.println("  Rating: " + driver.getRating());
        System.out.println("  Total Trips: " + driver.getTotalTrips());

        initComponents();
        loadPendingTrips();
        loadMyTrips();
    }

    private void initComponents() {
        setTitle("Driver Dashboard - " + driver.getName());
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Top Panel - Driver Info
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel nameLabel = new JLabel("Driver: " + driver.getName());
        nameLabel.setFont(new Font("Arial", Font.BOLD, 16));
        topPanel.add(nameLabel);

        topPanel.add(Box.createHorizontalStrut(20));
        topPanel.add(new JLabel("Vehicle: " + driver.getVehiclePlate()));

        topPanel.add(Box.createHorizontalStrut(20));
        statusLabel = new JLabel("Status: " + (driver.getIsAvailable() ? "Available" : "Busy"));
        statusLabel.setForeground(driver.getIsAvailable() ? Color.GREEN : Color.RED);
        topPanel.add(statusLabel);

        topPanel.add(Box.createHorizontalStrut(20));
        ratingLabel = new JLabel("Rating: " + String.format("%.2f", driver.getRating()) + "★");
        topPanel.add(ratingLabel);

        topPanel.add(Box.createHorizontalStrut(20));
        tripsCountLabel = new JLabel("Total Trips: " + driver.getTotalTrips());
        topPanel.add(tripsCountLabel);

        JButton toggleAvailabilityButton = new JButton("Toggle Availability");
        toggleAvailabilityButton.addActionListener(e -> handleToggleAvailability());
        topPanel.add(toggleAvailabilityButton);

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> handleLogout());
        topPanel.add(logoutButton);

        add(topPanel, BorderLayout.NORTH);

        // Center Panel - Split into Pending and My Trips
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);

        // Pending Trips Panel
        JPanel pendingPanel = new JPanel(new BorderLayout());
        pendingPanel.setBorder(BorderFactory.createTitledBorder("Available Trips (Pending)"));

        String[] pendingColumns = {"Trip ID", "Type", "Pickup", "Destination", "Fare", "Actions"};
        pendingTableModel = new DefaultTableModel(pendingColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5; // Only Actions column is editable
            }
        };

        pendingTripsTable = new JTable(pendingTableModel);

        // Add Accept button in Actions column
        pendingTripsTable.getColumn("Actions").setCellRenderer((table, value, isSelected, hasFocus, row, column) -> {
            JButton button = new JButton("Accept");
            return button;
        });

        pendingTripsTable.getColumn("Actions").setCellEditor(new ButtonEditor(new JCheckBox(), this, true));

        JScrollPane pendingScrollPane = new JScrollPane(pendingTripsTable);

        JButton refreshPendingButton = new JButton("Refresh Pending Trips");
        refreshPendingButton.addActionListener(e -> loadPendingTrips());

        pendingPanel.add(refreshPendingButton, BorderLayout.NORTH);
        pendingPanel.add(pendingScrollPane, BorderLayout.CENTER);

        // My Trips Panel
        JPanel myTripsPanel = new JPanel(new BorderLayout());
        myTripsPanel.setBorder(BorderFactory.createTitledBorder("My Trips"));

        String[] myTripsColumns = {"Trip ID", "Type", "Pickup", "Destination", "Fare", "Status", "Actions"};
        myTripsTableModel = new DefaultTableModel(myTripsColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6; // Only Actions column is editable
            }
        };

        myTripsTable = new JTable(myTripsTableModel);

        myTripsTable.getColumn("Actions").setCellRenderer((table, value, isSelected, hasFocus, row, column) -> {
            String status = (String) table.getValueAt(row, 5);
            JButton button;
            if ("ACCEPTED".equals(status)) {
                button = new JButton("Start");
            } else if ("IN_PROGRESS".equals(status)) {
                button = new JButton("Complete");
            } else {
                button = new JButton("No Action");
                button.setEnabled(false);
            }
            return button;
        });

        myTripsTable.getColumn("Actions").setCellEditor(new ButtonEditor(new JCheckBox(), this, false));

        JScrollPane myTripsScrollPane = new JScrollPane(myTripsTable);

        JButton refreshMyTripsButton = new JButton("Refresh My Trips");
        refreshMyTripsButton.addActionListener(e -> loadMyTrips());

        myTripsPanel.add(refreshMyTripsButton, BorderLayout.NORTH);
        myTripsPanel.add(myTripsScrollPane, BorderLayout.CENTER);

        splitPane.setTopComponent(pendingPanel);
        splitPane.setBottomComponent(myTripsPanel);
        splitPane.setDividerLocation(250);

        add(splitPane, BorderLayout.CENTER);
    }

    private void loadPendingTrips() {
        pendingTableModel.setRowCount(0);

        System.out.println("DEBUG: Loading pending trips...");
        System.out.println("DEBUG: Driver available status: " + driver.getIsAvailable());

        if (driver.getIsAvailable()) {
            List<Trip> trips = tripDAO.getPendingTrips();
            System.out.println("DEBUG: Retrieved " + trips.size() + " pending trips");

            for (Trip trip : trips) {
                Object[] row = {
                        trip.getId(),
                        trip.getTripType(),
                        trip.getPickup(),
                        trip.getDestination(),
                        String.format("$%.2f", trip.getFare()),
                        "Accept"
                };
                pendingTableModel.addRow(row);
                System.out.println("DEBUG: Added trip #" + trip.getId() + " to table");
            }
        } else {
            System.out.println("DEBUG: Driver is not available, not showing pending trips");
        }
    }

    private void loadMyTrips() {
        myTripsTableModel.setRowCount(0);

        List<Trip> trips = tripDAO.getDriverTrips(driver.getId());

        for (Trip trip : trips) {
            Object[] row = {
                    trip.getId(),
                    trip.getTripType(),
                    trip.getPickup(),
                    trip.getDestination(),
                    String.format("$%.2f", trip.getFare()),
                    trip.getStatus(),
                    "Action"
            };
            myTripsTableModel.addRow(row);
        }
    }

    public void handleAcceptTrip(int row) {
        Long tripId = (Long) pendingTableModel.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Accept trip #" + tripId + "?",
                "Confirm",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (tripDAO.updateTripStatus(tripId, "ACCEPTED", driver.getId())) {
                driverDAO.updateAvailability(driver.getId(), false);
                driver.setIsAvailable(false);

                statusLabel.setText("Status: Busy");
                statusLabel.setForeground(Color.RED);

                JOptionPane.showMessageDialog(this,
                        "Trip accepted successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

                loadPendingTrips();
                loadMyTrips();
            }
        }
    }

    public void handleTripAction(int row) {
        Long tripId = (Long) myTripsTableModel.getValueAt(row, 0);
        String currentStatus = (String) myTripsTableModel.getValueAt(row, 5);

        if ("ACCEPTED".equals(currentStatus)) {
            if (tripDAO.updateTripStatus(tripId, "IN_PROGRESS", driver.getId())) {
                JOptionPane.showMessageDialog(this, "Trip started!");
                loadMyTrips();
            }
        } else if ("IN_PROGRESS".equals(currentStatus)) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Mark trip as completed?",
                    "Confirm",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                if (tripDAO.updateTripStatus(tripId, "COMPLETED", driver.getId())) {
                    driverDAO.incrementTripCount(driver.getId());
                    driverDAO.updateAvailability(driver.getId(), true);
                    driver.setIsAvailable(true);
                    driver.setTotalTrips(driver.getTotalTrips() + 1);

                    statusLabel.setText("Status: Available");
                    statusLabel.setForeground(Color.GREEN);
                    tripsCountLabel.setText("Total Trips: " + driver.getTotalTrips());

                    JOptionPane.showMessageDialog(this, "Trip completed!");
                    loadPendingTrips();
                    loadMyTrips();
                }
            }
        }
    }

    private void handleToggleAvailability() {
        boolean newStatus = !driver.getIsAvailable();

        System.out.println("DEBUG: Toggling availability from " + driver.getIsAvailable() + " to " + newStatus);

        if (driverDAO.updateAvailability(driver.getId(), newStatus)) {
            driver.setIsAvailable(newStatus);
            statusLabel.setText("Status: " + (newStatus ? "Available" : "Busy"));
            statusLabel.setForeground(newStatus ? Color.GREEN : Color.RED);

            System.out.println("✓ Availability toggled successfully");

            // Reload pending trips based on new status
            loadPendingTrips();
        } else {
            System.err.println("✗ Failed to toggle availability");
            JOptionPane.showMessageDialog(this,
                    "Failed to update availability status",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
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

// Helper class for button in table
class ButtonEditor extends DefaultCellEditor {
    private JButton button;
    private String label;
    private boolean clicked;
    private int row;
    private DriverDashboard dashboard;
    private boolean isPendingTable;

    public ButtonEditor(JCheckBox checkBox, DriverDashboard dashboard, boolean isPendingTable) {
        super(checkBox);
        this.dashboard = dashboard;
        this.isPendingTable = isPendingTable;
        button = new JButton();
        button.setOpaque(true);
        button.addActionListener(e -> fireEditingStopped());
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value,
                                                 boolean isSelected, int row, int column) {
        this.row = row;
        label = (value == null) ? "" : value.toString();
        button.setText(label);
        clicked = true;
        return button;
    }

    @Override
    public Object getCellEditorValue() {
        if (clicked) {
            if (isPendingTable) {
                dashboard.handleAcceptTrip(row);
            } else {
                dashboard.handleTripAction(row);
            }
        }
        clicked = false;
        return label;
    }

    @Override
    public boolean stopCellEditing() {
        clicked = false;
        return super.stopCellEditing();
    }
}