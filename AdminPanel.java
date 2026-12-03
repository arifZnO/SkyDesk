import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class AdminPanel extends JPanel {
    private AirlineSystem system;
    private DefaultTableModel flightTableModel;
    private JTable flightTable;

    public AdminPanel(AirlineSystem system, Runnable onDataChanged) {
        this.system = system;
        setBackground(Ui.BG_CANVAS);
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(10, 6, 6, 6));

        // Top Card: Schedule New Flight
        JPanel addCard = Ui.createCard("Schedule New Airline Flight");
        JPanel formGrid = new JPanel(new GridLayout(2, 7, 10, 6));
        formGrid.setOpaque(false);

        JTextField flightNoField = new JTextField();
        JTextField airlineField = new JTextField();
        JTextField originField = new JTextField();
        JTextField destField = new JTextField();
        JTextField timeField = new JTextField("2026-12-10 10:00");
        JTextField priceField = new JTextField("350");
        JComboBox<Aircraft> aircraftBox = new JComboBox<>(system.getAircraftFleet().toArray(new Aircraft[0]));

        String[] labels = {"Flight #", "Airline", "Origin", "Destination", "Departure Time", "Base Fare ($)", "Aircraft"};
        for (String text : labels) {
            JLabel lbl = new JLabel(text);
            lbl.setFont(new Font("SansSerif", Font.BOLD, 11));
            lbl.setForeground(Ui.TEXT_MUTED);
            formGrid.add(lbl);
        }

        formGrid.add(flightNoField);
        formGrid.add(airlineField);
        formGrid.add(originField);
        formGrid.add(destField);
        formGrid.add(timeField);
        formGrid.add(priceField);
        formGrid.add(aircraftBox);

        JButton addBtn = Ui.createButton("+ Add Flight", Ui.ACCENT_BLUE);
        addBtn.addActionListener(e -> {
            try {
                String fNo = flightNoField.getText().trim();
                String air = airlineField.getText().trim();
                String org = originField.getText().trim();
                String dst = destField.getText().trim();
                String tm = timeField.getText().trim();
                double pr = Double.parseDouble(priceField.getText().trim());
                Aircraft ac = (Aircraft) aircraftBox.getSelectedItem();

                if (fNo.isEmpty() || air.isEmpty() || org.isEmpty() || dst.isEmpty()) {
                    throw new IllegalArgumentException("All flight fields are required.");
                }
                system.addFlight(new Flight(fNo, air, org, dst, tm, pr, ac));
                flightNoField.setText("");
                airlineField.setText("");
                originField.setText("");
                destField.setText("");
                onDataChanged.run();
                JOptionPane.showMessageDialog(this, "Flight " + fNo + " added to schedule.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel formRow = new JPanel(new BorderLayout(12, 0));
        formRow.setOpaque(false);
        formRow.add(formGrid, BorderLayout.CENTER);
        formRow.add(addBtn, BorderLayout.EAST);
        addCard.add(formRow, BorderLayout.CENTER);
        add(addCard, BorderLayout.NORTH);

        // Center Card: Active Flights Table
        JPanel tableCard = Ui.createCard("Active Flight Schedules & Live Dynamic Pricing");
        String[] cols = {"Flight #", "Airline", "Route", "Departure", "Aircraft", "Seats Free", "Econ Fare", "Status", "Dispatch Note"};
        flightTableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        flightTable = new JTable(flightTableModel);
        Ui.styleTable(flightTable, 7);

        JScrollPane scrollPane = new JScrollPane(flightTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(Ui.BORDER_COLOR));
        tableCard.add(scrollPane, BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);

        // Bottom Card: Delay & Cancellation Broadcast
        JPanel alertCard = Ui.createCard("Flight Status & Passenger Notification Broadcast");
        JPanel alertRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        alertRow.setOpaque(false);

        JComboBox<FlightStatus> statusCombo = new JComboBox<>(FlightStatus.values());
        JTextField newTimeField = new JTextField(14);
        JTextField noteField = new JTextField("Air traffic delay - 45 mins", 20);
        JButton updateStatusBtn = Ui.createButton("Update Status & Alert Passengers", Ui.ACCENT_AMBER);

        updateStatusBtn.addActionListener(e -> {
            int row = flightTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a flight row in the table above first.");
                return;
            }
            Flight selectedFlight = system.getFlights().get(row);
            FlightStatus st = (FlightStatus) statusCombo.getSelectedItem();
            system.updateFlightStatusAndNotify(selectedFlight, st, newTimeField.getText(), noteField.getText());
            onDataChanged.run();
            JOptionPane.showMessageDialog(this, "Status updated and notifications sent to booked passengers.");
        });

        alertRow.add(new JLabel("Status:"));
        alertRow.add(statusCombo);
        alertRow.add(new JLabel("New Time (optional):"));
        alertRow.add(newTimeField);
        alertRow.add(new JLabel("Broadcast Note:"));
        alertRow.add(noteField);
        alertRow.add(updateStatusBtn);

        alertCard.add(alertRow, BorderLayout.CENTER);
        add(alertCard, BorderLayout.SOUTH);

        refresh();
    }

    public void refresh() {
        flightTableModel.setRowCount(0);
        for (Flight f : system.getFlights()) {
            flightTableModel.addRow(new Object[]{
                f.getFlightNumber(),
                f.getAirlineName(),
                f.getOrigin() + " -> " + f.getDestination(),
                f.getDepartureTime(),
                f.getAircraft().getModel(),
                f.getAvailableSeatsCount() + " / " + f.getSeats().size(),
                "$" + String.format("%.2f", f.calculateDynamicPrice(SeatClass.ECONOMY)),
                f.getStatus(),
                f.getStatusNote()
            });
        }
    }
}