import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class SeatMapDialog extends JDialog {
    private String selectedSeatNumber = null;
    private Seat pendingSeat = null;

    public SeatMapDialog(Frame parent, Flight flight) {
        super(parent, "Cabin Seat Map - " + flight.getFlightNumber(), true);
        setSize(560, 680);
        setLocationRelativeTo(parent);
        getContentPane().setBackground(Ui.BG_CANVAS);
        setLayout(new BorderLayout(10, 10));

        // Top Header + Color Legend
        JPanel topBar = new JPanel(new BorderLayout(0, 8));
        topBar.setBackground(Ui.BG_DARK);
        topBar.setBorder(new EmptyBorder(14, 18, 14, 18));

        JLabel title = new JLabel(flight.getAirlineName() + " " + flight.getFlightNumber() +
                "  (" + flight.getOrigin() + " -> " + flight.getDestination() + ")", SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 14));

        JPanel legendPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        legendPanel.setOpaque(false);
        legendPanel.add(createLegendBadge("First ($" + flight.calculateDynamicPrice(SeatClass.FIRST_CLASS) + ")", Ui.ACCENT_AMBER));
        legendPanel.add(createLegendBadge("Business ($" + flight.calculateDynamicPrice(SeatClass.BUSINESS) + ")", Ui.ACCENT_BLUE));
        legendPanel.add(createLegendBadge("Economy ($" + flight.calculateDynamicPrice(SeatClass.ECONOMY) + ")", Ui.ACCENT_GREEN));
        legendPanel.add(createLegendBadge("Occupied", Ui.ACCENT_RED));

        topBar.add(title, BorderLayout.NORTH);
        topBar.add(legendPanel, BorderLayout.SOUTH);
        add(topBar, BorderLayout.NORTH);

        // Cabin Fuselage Grid
        Aircraft ac = flight.getAircraft();
        int rows = ac.getTotalRows();
        int cols = ac.getSeatsPerRow();

        JPanel cabinWrapper = new JPanel(new BorderLayout(0, 8));
        cabinWrapper.setBackground(Color.WHITE);
        cabinWrapper.setBorder(BorderFactory.createCompoundBorder(
            new EmptyBorder(8, 24, 8, 24),
            BorderFactory.createLineBorder(Ui.BORDER_COLOR, 1, true)
        ));

        JLabel noseLabel = new JLabel("[  FRONT OF AIRCRAFT / COCKPIT  ]", SwingConstants.CENTER);
        noseLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        noseLabel.setForeground(Ui.TEXT_MUTED);
        noseLabel.setBorder(new EmptyBorder(10, 0, 6, 0));
        cabinWrapper.add(noseLabel, BorderLayout.NORTH);

        JPanel gridPanel = new JPanel(new GridLayout(rows, cols + 1, 8, 8));
        gridPanel.setBackground(Color.WHITE);
        gridPanel.setBorder(new EmptyBorder(8, 18, 16, 18));

        // Bottom Selection Confirmation Bar
        JLabel selectionInfo = new JLabel("Click any available seat to preview fare...");
        selectionInfo.setFont(new Font("SansSerif", Font.BOLD, 13));
        selectionInfo.setForeground(Ui.TEXT_PRIMARY);

        JButton confirmBtn = Ui.createButton("Confirm Seat Selection", Ui.ACCENT_BLUE);
        confirmBtn.setEnabled(false);
        confirmBtn.addActionListener(e -> {
            if (pendingSeat != null) {
                selectedSeatNumber = pendingSeat.getSeatNumber();
                dispose();
            }
        });

        List<Seat> seats = flight.getSeats();
        int idx = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (c == cols / 2) {
                    JLabel aisle = new JLabel(String.valueOf(r + 1), SwingConstants.CENTER);
                    aisle.setFont(new Font("SansSerif", Font.BOLD, 11));
                    aisle.setForeground(Ui.TEXT_MUTED);
                    gridPanel.add(aisle);
                }
                Seat seat = seats.get(idx++);
                JButton btn = new JButton(seat.getSeatNumber());
                btn.setFocusPainted(false);
                btn.setForeground(Color.WHITE);
                btn.setFont(new Font("SansSerif", Font.BOLD, 12));
                btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

                if (seat.isBooked()) {
                    btn.setBackground(Ui.ACCENT_RED);
                    btn.setEnabled(false);
                    btn.setToolTipText("Occupied by " + seat.getBookedBy().getName());
                } else {
                    Color baseColor = (seat.getSeatClass() == SeatClass.FIRST_CLASS) ? Ui.ACCENT_AMBER :
                                      (seat.getSeatClass() == SeatClass.BUSINESS) ? Ui.ACCENT_BLUE : Ui.ACCENT_GREEN;
                    btn.setBackground(baseColor);
                    double price = flight.calculateDynamicPrice(seat.getSeatClass());
                    btn.setToolTipText(seat.getSeatClass() + " - $" + price);

                    btn.addActionListener(e -> {
                        pendingSeat = seat;
                        selectionInfo.setText("Selected: Seat " + seat.getSeatNumber() +
                                " (" + seat.getSeatClass() + ")  -  $" + String.format("%.2f", price));
                        confirmBtn.setEnabled(true);
                    });
                }
                gridPanel.add(btn);
            }
        }

        cabinWrapper.add(new JScrollPane(gridPanel), BorderLayout.CENTER);
        add(cabinWrapper, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(10, 0));
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, Ui.BORDER_COLOR),
            new EmptyBorder(12, 20, 12, 20)
        ));
        footer.add(selectionInfo, BorderLayout.WEST);
        footer.add(confirmBtn, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);
    }

    private JLabel createLegendBadge(String text, Color color) {
        JLabel badge = new JLabel(" " + text + " ");
        badge.setOpaque(true);
        badge.setBackground(color);
        badge.setForeground(Color.WHITE);
        badge.setFont(new Font("SansSerif", Font.BOLD, 11));
        badge.setBorder(new EmptyBorder(3, 6, 3, 6));
        return badge;
    }

    public String getSelectedSeatNumber() {
        return selectedSeatNumber;
    }
}