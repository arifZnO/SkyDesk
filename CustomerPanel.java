import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class CustomerPanel extends JPanel {
    private AirlineSystem system;
    private Runnable onDataChanged;

    private JComboBox<Passenger> passengerCombo;
    private JLabel paxDetailsLabel;
    private JComboBox<Flight> flightCombo;
    private JComboBox<SeatClass> classCombo;
    private JLabel dynamicPriceLabel;
    private DefaultTableModel bookingTableModel;
    private JTable bookingTable;
    private JTextArea notificationArea;

    public CustomerPanel(AirlineSystem system, Runnable onDataChanged) {
        this.system = system;
        this.onDataChanged = onDataChanged;
        setBackground(Ui.BG_CANVAS);
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(10, 6, 6, 6));

        // Top Section: Profile Card + Flight Booking Card
        JPanel topGrid = new JPanel(new GridLayout(1, 2, 12, 0));
        topGrid.setOpaque(false);

        // Card 1: Passenger Profile
        JPanel profileCard = Ui.createCard("1. Passenger Profile");
        JPanel profileBody = new JPanel(new GridBagLayout());
        profileBody.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        passengerCombo = new JComboBox<>();
        passengerCombo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        passengerCombo.addActionListener(e -> refreshPassengerData());

        JButton newPaxBtn = Ui.createButton("+ New Passenger", Ui.BG_DARK);
        newPaxBtn.addActionListener(e -> registerPassengerDialog());

        paxDetailsLabel = new JLabel("Passport: -   |   Email: -");
        paxDetailsLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        paxDetailsLabel.setForeground(Ui.TEXT_MUTED);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 1.0;
        profileBody.add(passengerCombo, gbc);
        gbc.gridx = 1; gbc.weightx = 0.0;
        profileBody.add(newPaxBtn, gbc);
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        profileBody.add(paxDetailsLabel, gbc);

        profileCard.add(profileBody, BorderLayout.CENTER);

        // Card 2: Flight Search & Booking
        JPanel bookCard = Ui.createCard("2. Reserve & Allocate Seat");
        JPanel bookBody = new JPanel(new GridBagLayout());
        bookBody.setOpaque(false);
        GridBagConstraints bg = new GridBagConstraints();
        bg.insets = new Insets(4, 4, 4, 4);
        bg.fill = GridBagConstraints.HORIZONTAL;

        flightCombo = new JComboBox<>();
        flightCombo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        classCombo = new JComboBox<>(SeatClass.values());
        classCombo.setFont(new Font("SansSerif", Font.PLAIN, 12));

        dynamicPriceLabel = new JLabel("$0.00");
        dynamicPriceLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        dynamicPriceLabel.setForeground(Ui.ACCENT_BLUE);

        flightCombo.addActionListener(e -> updateDynamicPriceLabel());
        classCombo.addActionListener(e -> updateDynamicPriceLabel());

        JButton visualMapBtn = Ui.createButton("Open Visual Seat Map", Ui.ACCENT_BLUE);
        visualMapBtn.addActionListener(e -> openVisualSeatMapAndBook());

        JButton autoAllocBtn = Ui.createButton("Auto-Assign Seat", Ui.ACCENT_GREEN);
        autoAllocBtn.addActionListener(e -> autoAllocateSeat());

        bg.gridx = 0; bg.gridy = 0; bg.gridwidth = 2; bg.weightx = 1.0;
        bookBody.add(flightCombo, bg);

        bg.gridx = 2; bg.gridwidth = 1; bg.weightx = 0.0;
        bookBody.add(classCombo, bg);

        bg.gridx = 0; bg.gridy = 1; bg.gridwidth = 1;
        bookBody.add(dynamicPriceLabel, bg);

        bg.gridx = 1;
        bookBody.add(visualMapBtn, bg);

        bg.gridx = 2;
        bookBody.add(autoAllocBtn, bg);

        bookCard.add(bookBody, BorderLayout.CENTER);

        topGrid.add(profileCard);
        topGrid.add(bookCard);
        add(topGrid, BorderLayout.NORTH);

        // Center Section: Bookings Table Card + Live Alerts Card
        JPanel bookingsCard = Ui.createCard("My Bookings & Boarding Passes");
        String[] cols = {"Booking ID", "Flight", "Route", "Departure", "Seat", "Cabin Class", "Fare Paid", "Status"};
        bookingTableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        bookingTable = new JTable(bookingTableModel);
        Ui.styleTable(bookingTable, 7);

        JScrollPane tableScroll = new JScrollPane(bookingTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(Ui.BORDER_COLOR));
        bookingsCard.add(tableScroll, BorderLayout.CENTER);

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        actionBar.setOpaque(false);
        JButton checkInBtn = Ui.createButton("Online Check-In", Ui.ACCENT_GREEN);
        JButton rescheduleBtn = Ui.createButton("Reschedule Flight / Seat", Ui.ACCENT_AMBER);
        JButton cancelBtn = Ui.createButton("Cancel Ticket", Ui.ACCENT_RED);

        checkInBtn.addActionListener(e -> handleCheckIn());
        rescheduleBtn.addActionListener(e -> handleReschedule());
        cancelBtn.addActionListener(e -> handleCancel());

        actionBar.add(checkInBtn);
        actionBar.add(rescheduleBtn);
        actionBar.add(cancelBtn);
        bookingsCard.add(actionBar, BorderLayout.SOUTH);

        JPanel notifCard = Ui.createCard("Live Flight & Booking Notifications");
        notificationArea = new JTextArea(5, 40);
        notificationArea.setEditable(false);
        notificationArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        notificationArea.setBackground(new Color(248, 250, 252));
        notificationArea.setForeground(Ui.TEXT_PRIMARY);
        notificationArea.setBorder(new EmptyBorder(8, 10, 8, 10));

        JScrollPane notifScroll = new JScrollPane(notificationArea);
        notifScroll.setBorder(BorderFactory.createLineBorder(Ui.BORDER_COLOR));
        notifCard.add(notifScroll, BorderLayout.CENTER);

        JSplitPane centerSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, bookingsCard, notifCard);
        centerSplit.setResizeWeight(0.66);
        centerSplit.setDividerSize(8);
        centerSplit.setBorder(null);
        centerSplit.setOpaque(false);
        add(centerSplit, BorderLayout.CENTER);

        refreshAll();
    }

    private void registerPassengerDialog() {
        JTextField nameF = new JTextField();
        JTextField emailF = new JTextField();
        JTextField phoneF = new JTextField();
        JTextField passF = new JTextField();
        Object[] fields = {
            "Full Name:", nameF,
            "Email Address:", emailF,
            "Phone Number:", phoneF,
            "Passport Number:", passF
        };
        int res = JOptionPane.showConfirmDialog(this, fields, "Register New Passenger", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION && !nameF.getText().trim().isEmpty()) {
            String id = "PAX-" + (system.getPassengers().size() + 1);
            Passenger p = new Passenger(id, nameF.getText().trim(), emailF.getText().trim(),
                    phoneF.getText().trim(), passF.getText().trim());
            system.addPassenger(p);
            refreshAll();
            passengerCombo.setSelectedItem(p);
        }
    }

    private void openVisualSeatMapAndBook() {
        Passenger p = (Passenger) passengerCombo.getSelectedItem();
        Flight f = (Flight) flightCombo.getSelectedItem();
        if (p == null || f == null) return;

        Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(this);
        SeatMapDialog dialog = new SeatMapDialog(parentFrame, f);
        dialog.setVisible(true);

        String chosenSeat = dialog.getSelectedSeatNumber();
        if (chosenSeat != null) {
            try {
                Booking b = system.bookSeat(p, f, chosenSeat);
                onDataChanged.run();
                JOptionPane.showMessageDialog(this, "Ticket Confirmed!\nBooking ID: " + b.getBookingId() +
                        "\nSeat: " + chosenSeat + " | Paid: $" + b.getPricePaid());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Booking Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void autoAllocateSeat() {
        Passenger p = (Passenger) passengerCombo.getSelectedItem();
        Flight f = (Flight) flightCombo.getSelectedItem();
        SeatClass sc = (SeatClass) classCombo.getSelectedItem();
        if (p == null || f == null || sc == null) return;

        try {
            Booking b = system.autoBookClass(p, f, sc);
            onDataChanged.run();
            JOptionPane.showMessageDialog(this, "Auto-Assigned Seat " + b.getSeat().getSeatNumber() +
                    " (" + sc + ")\nBooking ID: " + b.getBookingId());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Allocation Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Booking getSelectedBooking() {
        int row = bookingTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a booking row from the table first.");
            return null;
        }
        String bookingId = (String) bookingTableModel.getValueAt(row, 0);
        for (Booking b : system.getBookings()) {
            if (b.getBookingId().equals(bookingId)) return b;
        }
        return null;
    }

    private void handleCheckIn() {
        Booking b = getSelectedBooking();
        if (b == null) return;
        try {
            system.checkInPassenger(b);
            onDataChanged.run();
            JOptionPane.showMessageDialog(this, "Checked In! Boarding pass ready for Seat " + b.getSeat().getSeatNumber());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Check-In Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleCancel() {
        Booking b = getSelectedBooking();
        if (b == null) return;
        system.cancelBooking(b);
        onDataChanged.run();
        JOptionPane.showMessageDialog(this, "Booking " + b.getBookingId() + " cancelled and seat released.");
    }

    private void handleReschedule() {
        Booking b = getSelectedBooking();
        if (b == null) return;

        JComboBox<Flight> targetFlightBox = new JComboBox<>(system.getFlights().toArray(new Flight[0]));
        int res = JOptionPane.showConfirmDialog(this, targetFlightBox, "Select Target Flight", JOptionPane.OK_CANCEL_OPTION);
        if (res != JOptionPane.OK_OPTION) return;

        Flight targetFlight = (Flight) targetFlightBox.getSelectedItem();
        if (targetFlight == null) return;

        Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(this);
        SeatMapDialog dialog = new SeatMapDialog(parentFrame, targetFlight);
        dialog.setVisible(true);

        String newSeat = dialog.getSelectedSeatNumber();
        if (newSeat != null) {
            try {
                system.rescheduleBooking(b, targetFlight, newSeat);
                onDataChanged.run();
                JOptionPane.showMessageDialog(this, "Rescheduled onto " + targetFlight.getFlightNumber() + ", Seat " + newSeat);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Reschedule Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void updateDynamicPriceLabel() {
        Flight f = (Flight) flightCombo.getSelectedItem();
        SeatClass sc = (SeatClass) classCombo.getSelectedItem();
        if (f != null && sc != null) {
            dynamicPriceLabel.setText("Fare: $" + String.format("%.2f", f.calculateDynamicPrice(sc)));
        }
    }

    public void refreshAll() {
        Passenger currentPax = (Passenger) passengerCombo.getSelectedItem();
        passengerCombo.removeAllItems();
        for (Passenger p : system.getPassengers()) passengerCombo.addItem(p);
        if (currentPax != null) passengerCombo.setSelectedItem(currentPax);

        Flight currentFlight = (Flight) flightCombo.getSelectedItem();
        flightCombo.removeAllItems();
        for (Flight f : system.getFlights()) flightCombo.addItem(f);
        if (currentFlight != null) flightCombo.setSelectedItem(currentFlight);

        updateDynamicPriceLabel();
        refreshPassengerData();
    }

    private void refreshPassengerData() {
        Passenger p = (Passenger) passengerCombo.getSelectedItem();
        bookingTableModel.setRowCount(0);
        notificationArea.setText("");
        if (p == null) return;

        paxDetailsLabel.setText("Passport: " + p.getPassportNumber() + "   |   Email: " + p.getEmail());

        for (Booking b : system.getBookings()) {
            if (b.getPassenger().equals(p)) {
                bookingTableModel.addRow(new Object[]{
                    b.getBookingId(),
                    b.getFlight().getFlightNumber() + " (" + b.getFlight().getAirlineName() + ")",
                    b.getFlight().getOrigin() + " -> " + b.getFlight().getDestination(),
                    b.getFlight().getDepartureTime(),
                    b.getSeat().getSeatNumber(),
                    b.getSeat().getSeatClass(),
                    "$" + String.format("%.2f", b.getPricePaid()),
                    b.getStatus()
                });
            }
        }

        for (String note : p.getNotifications()) {
            notificationArea.append("- " + note + "\n");
        }
    }
}