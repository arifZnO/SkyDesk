import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class SeatMapDialog extends JDialog {
    private String selectedSeatNumber = null;
    private Seat pendingSeat = null;
    private SeatButton selectedBtn = null;

    public SeatMapDialog(Frame parent, Flight flight) {
        super(parent, "Cabin Seat Map - " + flight.getFlightNumber(), true);
        setSize(560, 680);
        setLocationRelativeTo(parent);
        getContentPane().setBackground(Ui.BG_CANVAS);
        setLayout(new BorderLayout());

        // Top: flight title + legend
        JPanel topBar = new JPanel(new BorderLayout(0, 10));
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Ui.BORDER_COLOR), new EmptyBorder(16, 18, 14, 18)));

        JLabel title = new JLabel(flight.getAirlineName() + " " + flight.getFlightNumber() +
                "  (" + flight.getOrigin() + " -> " + flight.getDestination() + ")", SwingConstants.CENTER);
        title.setForeground(Ui.TEXT_PRIMARY);
        title.setFont(new Font("SansSerif", Font.BOLD, 14));

        JPanel legendPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        legendPanel.setOpaque(false);
        legendPanel.add(createLegendBadge("First $" + flight.calculateDynamicPrice(SeatClass.FIRST_CLASS), Ui.ACCENT_AMBER, Color.WHITE));
        legendPanel.add(createLegendBadge("Business $" + flight.calculateDynamicPrice(SeatClass.BUSINESS), Ui.ACCENT_BLUE, Color.WHITE));
        legendPanel.add(createLegendBadge("Economy $" + flight.calculateDynamicPrice(SeatClass.ECONOMY), Ui.ACCENT_GREEN, Color.WHITE));
        legendPanel.add(createLegendBadge("Occupied", Ui.SEAT_TAKEN, Ui.TEXT_MUTED));

        topBar.add(title, BorderLayout.NORTH);
        topBar.add(legendPanel, BorderLayout.SOUTH);
        add(topBar, BorderLayout.NORTH);

        // Cabin grid
        Aircraft ac = flight.getAircraft();
        int rows = ac.getTotalRows();
        int cols = ac.getSeatsPerRow();

        JPanel cabinWrapper = new JPanel(new BorderLayout(0, 4));
        cabinWrapper.setBackground(Ui.BG_CANVAS);
        cabinWrapper.setBorder(new EmptyBorder(14, 24, 14, 24));

        JLabel noseLabel = new JLabel("FRONT OF AIRCRAFT", SwingConstants.CENTER);
        noseLabel.setFont(new Font("SansSerif", Font.BOLD, 10));
        noseLabel.setForeground(Ui.TEXT_MUTED);
        noseLabel.setBorder(new EmptyBorder(0, 0, 8, 0));
        cabinWrapper.add(noseLabel, BorderLayout.NORTH);

        JPanel gridPanel = new JPanel(new GridLayout(rows, cols + 1, 6, 6));
        gridPanel.setBackground(Color.WHITE);
        gridPanel.setBorder(new EmptyBorder(14, 18, 14, 18));

        // Bottom: selection + confirm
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
                SeatButton btn = new SeatButton(seat.getSeatNumber());

                if (seat.isBooked()) {
                    btn.setBackground(Ui.SEAT_TAKEN);
                    btn.setEnabled(false);
                    btn.setToolTipText("Occupied by " + seat.getBookedBy().getName());
                } else {
                    Color baseColor = (seat.getSeatClass() == SeatClass.FIRST_CLASS) ? Ui.ACCENT_AMBER :
                                      (seat.getSeatClass() == SeatClass.BUSINESS) ? Ui.ACCENT_BLUE : Ui.ACCENT_GREEN;
                    btn.setBackground(baseColor);
                    double price = flight.calculateDynamicPrice(seat.getSeatClass());
                    btn.setToolTipText(seat.getSeatClass() + " - $" + price);

                    btn.addActionListener(e -> {
                        if (selectedBtn != null) selectedBtn.setPicked(false);
                        selectedBtn = btn;
                        btn.setPicked(true);
                        pendingSeat = seat;
                        selectionInfo.setText("Selected: Seat " + seat.getSeatNumber() +
                                " (" + seat.getSeatClass() + ")  -  $" + String.format("%.2f", price));
                        confirmBtn.setEnabled(true);
                    });
                }
                gridPanel.add(btn);
            }
        }

        JScrollPane scroll = new JScrollPane(gridPanel);
        scroll.setBorder(BorderFactory.createLineBorder(Ui.BORDER_COLOR));
        cabinWrapper.add(scroll, BorderLayout.CENTER);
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

    private JLabel createLegendBadge(String text, Color color, Color fg) {
        JLabel badge = new JLabel(text);
        badge.setOpaque(true);
        badge.setBackground(color);
        badge.setForeground(fg);
        badge.setFont(new Font("SansSerif", Font.BOLD, 11));
        badge.setBorder(new EmptyBorder(4, 10, 4, 10));
        return badge;
    }

    public String getSelectedSeatNumber() {
        return selectedSeatNumber;
    }

    /** Rounded seat that paints its own colour (Nimbus ignores setBackground on normal buttons). */
    private static class SeatButton extends JButton {
        private boolean picked;

        SeatButton(String text) {
            super(text);
            setForeground(Color.WHITE);
            setFont(new Font("SansSerif", Font.BOLD, 12));
            setFocusPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setBorder(new EmptyBorder(8, 0, 8, 0));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        void setPicked(boolean picked) { this.picked = picked; repaint(); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            if (picked) {
                g2.setColor(Ui.BG_DARK);
                g2.setStroke(new BasicStroke(3f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 10, 10);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
