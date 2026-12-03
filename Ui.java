import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Ui extends JFrame {
    // Shared Theme Palette
    public static final Color BG_DARK = new Color(15, 23, 42);       // #0F172A Navy
    public static final Color BG_CANVAS = new Color(241, 245, 249);  // #F1F5F9 Slate 100
    public static final Color CARD_BG = Color.WHITE;
    public static final Color BORDER_COLOR = new Color(226, 232, 240);
    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);

    public static final Color ACCENT_BLUE = new Color(2, 132, 199);   // #0284C7
    public static final Color ACCENT_GREEN = new Color(22, 163, 74);  // #16A34A
    public static final Color ACCENT_AMBER = new Color(217, 119, 6);  // #D97706
    public static final Color ACCENT_RED = new Color(220, 38, 38);    // #DC2626

    private AdminPanel adminPanel;
    private CustomerPanel customerPanel;
    private JLabel headerStatsLabel;
    private AirlineSystem system;

    public Ui(AirlineSystem system) {
        this.system = system;
        setTitle("SkyLine Ops | Airline Reservation & Flight Management");
        setSize(1160, 740);
        setMinimumSize(new Dimension(980, 640));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_CANVAS);
        setLayout(new BorderLayout());

        // Top Navigation & Brand Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_DARK);
        header.setBorder(new EmptyBorder(16, 24, 16, 24));

        JPanel titleGroup = new JPanel(new GridLayout(2, 1, 0, 2));
        titleGroup.setOpaque(false);

        JLabel title = new JLabel("SKYLINE AIRWAYS");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Multi-Airline Reservation, Dynamic Pricing & Fleet Dispatch Console");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(new Color(148, 163, 184));

        titleGroup.add(title);
        titleGroup.add(subtitle);

        headerStatsLabel = new JLabel();
        headerStatsLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        headerStatsLabel.setForeground(new Color(56, 189, 248));
        headerStatsLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        header.add(titleGroup, BorderLayout.WEST);
        header.add(headerStatsLabel, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Main Tabbed Workspace
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabs.setBackground(BG_CANVAS);
        tabs.setBorder(new EmptyBorder(10, 14, 14, 14));

        adminPanel = new AdminPanel(system, this::syncViews);
        customerPanel = new CustomerPanel(system, this::syncViews);

        tabs.addTab("  Customer Portal (Book, Seat Map & Check-In)  ", customerPanel);
        tabs.addTab("  Admin Operations (Flights, Fleet & Alerts)  ", adminPanel);

        add(tabs, BorderLayout.CENTER);
        updateHeaderStats();
    }

    private void syncViews() {
        adminPanel.refresh();
        customerPanel.refreshAll();
        updateHeaderStats();
    }

    private void updateHeaderStats() {
        long activeBookings = system.getBookings().stream()
                .filter(b -> b.getStatus() != BookingStatus.CANCELLED)
                .count();
        headerStatsLabel.setText(
            "Active Flights: " + system.getFlights().size() +
            "   |   Passengers: " + system.getPassengers().size() +
            "   |   Confirmed Tickets: " + activeBookings
        );
    }

    // --- Reusable UI Styling Helpers ---

    public static JPanel createCard(String titleText) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
            new EmptyBorder(14, 16, 14, 16)
        ));
        if (titleText != null && !titleText.isEmpty()) {
            JLabel lbl = new JLabel(titleText);
            lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
            lbl.setForeground(TEXT_PRIMARY);
            lbl.setBorder(new EmptyBorder(0, 0, 6, 0));
            card.add(lbl, BorderLayout.NORTH);
        }
        return card;
    }

    public static JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(9, 16, 9, 16));

        Color hoverColor = bg.darker();
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { if (btn.isEnabled()) btn.setBackground(hoverColor); }
            @Override public void mouseExited(MouseEvent e) { if (btn.isEnabled()) btn.setBackground(bg); }
        });
        return btn;
    }

    public static void styleTable(JTable table, int statusColumnIndex) {
        table.setRowHeight(32);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(new Color(241, 245, 249));
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(224, 242, 254));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(TEXT_MUTED);
        header.setPreferredSize(new Dimension(header.getWidth(), 34));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSel,
                                                           boolean hasFocus, int row, int col) {
                JLabel cell = (JLabel) super.getTableCellRendererComponent(tbl, val, isSel, hasFocus, row, col);
                cell.setBorder(new EmptyBorder(0, 10, 0, 10));

                if (!isSel) {
                    cell.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                }
                cell.setForeground(TEXT_PRIMARY);
                cell.setFont(new Font("SansSerif", Font.PLAIN, 12));

                if (col == statusColumnIndex && val != null) {
                    String status = val.toString();
                    cell.setFont(new Font("SansSerif", Font.BOLD, 11));
                    if (status.contains("CONFIRMED") || status.contains("SCHEDULED") || status.contains("CHECKED_IN")) {
                        cell.setForeground(ACCENT_GREEN);
                    } else if (status.contains("DELAYED") || status.contains("RESCHEDULED")) {
                        cell.setForeground(ACCENT_AMBER);
                    } else if (status.contains("CANCELLED")) {
                        cell.setForeground(ACCENT_RED);
                    }
                }
                return cell;
            }
        });
    }
}