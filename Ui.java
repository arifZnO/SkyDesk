import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Ui extends JFrame {
    // Shared Theme Palette
    public static final Color BG_DARK = new Color(15, 23, 42);
    public static final Color BG_CANVAS = new Color(241, 245, 249);
    public static final Color CARD_BG = Color.WHITE;
    public static final Color BORDER_COLOR = new Color(226, 232, 240);
    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);

    public static final Color ACCENT_BLUE = new Color(2, 132, 199);
    public static final Color ACCENT_GREEN = new Color(22, 163, 74);
    public static final Color ACCENT_AMBER = new Color(217, 119, 6);
    public static final Color ACCENT_RED = new Color(220, 38, 38);
    public static final Color SEAT_TAKEN = new Color(203, 213, 225);
    private static final Color NAV_MUTED = new Color(148, 163, 184);

    private final AirlineSystem system;
    private final AdminPanel adminPanel;
    private final CustomerPanel customerPanel;
    private final CardLayout pageLayout = new CardLayout();
    private final JPanel pages = new JPanel(pageLayout);
    private final JLabel pageTitle = new JLabel();
    private final JLabel pageSubtitle = new JLabel();
    private final JLabel statsLabel = new JLabel();
    private JButton navCustomer, navAdmin;

    public Ui(AirlineSystem system) {
        this.system = system;
        setTitle("SkyLine | Airline Reservation & Flight Management");
        setSize(1160, 740);
        setMinimumSize(new Dimension(980, 640));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_CANVAS);
        setLayout(new BorderLayout());

        adminPanel = new AdminPanel(system, this::syncViews);
        customerPanel = new CustomerPanel(system, this::syncViews);
        styleInputs(adminPanel);
        styleInputs(customerPanel);

        pages.setOpaque(false);
        pages.setBorder(new EmptyBorder(0, 22, 18, 22));
        pages.add(customerPanel, "customer");
        pages.add(adminPanel, "admin");

        pageTitle.setFont(new Font("SansSerif", Font.BOLD, 22));
        pageTitle.setForeground(TEXT_PRIMARY);
        pageSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        pageSubtitle.setForeground(TEXT_MUTED);
        JPanel pageHeader = new JPanel(new GridLayout(2, 1, 0, 2));
        pageHeader.setOpaque(false);
        pageHeader.setBorder(new EmptyBorder(22, 28, 10, 28));
        pageHeader.add(pageTitle);
        pageHeader.add(pageSubtitle);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(BG_CANVAS);
        content.add(pageHeader, BorderLayout.NORTH);
        content.add(pages, BorderLayout.CENTER);

        add(buildSidebar(), BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
        showPage("customer");
        updateStats();
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(BG_DARK);
        side.setPreferredSize(new Dimension(230, 0));
        side.setBorder(new EmptyBorder(26, 16, 22, 16));

        JLabel brand = new JLabel("SkyLine");
        brand.setFont(new Font("SansSerif", Font.BOLD, 22));
        brand.setForeground(Color.WHITE);
        JLabel tag = new JLabel("Airways Console");
        tag.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tag.setForeground(NAV_MUTED);
        JPanel brandBox = new JPanel(new GridLayout(2, 1, 0, 2));
        brandBox.setOpaque(false);
        brandBox.setBorder(new EmptyBorder(0, 8, 28, 0));
        brandBox.add(brand);
        brandBox.add(tag);

        navCustomer = navItem("Customer Portal", () -> showPage("customer"));
        navAdmin = navItem("Admin Operations", () -> showPage("admin"));
        JPanel nav = new JPanel(new GridLayout(0, 1, 0, 6));
        nav.setOpaque(false);
        nav.add(navCustomer);
        nav.add(navAdmin);
        JPanel navWrap = new JPanel(new BorderLayout());
        navWrap.setOpaque(false);
        navWrap.add(nav, BorderLayout.NORTH);

        statsLabel.setBorder(new EmptyBorder(0, 8, 0, 0));

        side.add(brandBox, BorderLayout.NORTH);
        side.add(navWrap, BorderLayout.CENTER);
        side.add(statsLabel, BorderLayout.SOUTH);
        return side;
    }

    private JButton navItem(String text, Runnable action) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean active = Boolean.TRUE.equals(getClientProperty("active"));
                if (active || getModel().isRollover()) {
                    g2.setColor(active ? new Color(30, 41, 59) : new Color(22, 32, 54));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                }
                if (active) {
                    g2.setColor(ACCENT_BLUE);
                    g2.fillRoundRect(0, 9, 4, getHeight() - 18, 4, 4);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setBorder(new EmptyBorder(12, 18, 12, 12));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> action.run());
        return b;
    }

    private void showPage(String name) {
        boolean customer = name.equals("customer");
        pageLayout.show(pages, name);
        navCustomer.putClientProperty("active", customer);
        navAdmin.putClientProperty("active", !customer);
        navCustomer.setForeground(customer ? Color.WHITE : NAV_MUTED);
        navAdmin.setForeground(customer ? NAV_MUTED : Color.WHITE);
        navCustomer.repaint();
        navAdmin.repaint();
        pageTitle.setText(customer ? "Customer Portal" : "Admin Operations");
        pageSubtitle.setText(customer ? "Book flights, choose seats, check in and manage your tickets"
                                      : "Manage flights, fleet schedules and passenger alerts");
    }

    private void syncViews() {
        adminPanel.refresh();
        customerPanel.refreshAll();
        updateStats();
    }

    private void updateStats() {
        long active = system.getBookings().stream().filter(b -> b.getStatus() != BookingStatus.CANCELLED).count();
        statsLabel.setText("<html><div style='color:#64748B;font-size:9px'>OVERVIEW</div>"
                + "<div style='color:#CBD5E1;font-size:11px;margin-top:4px'>" + system.getFlights().size() + " flights<br>"
                + system.getPassengers().size() + " passengers<br>" + active + " active tickets</div></html>");
    }

    // Gives text fields and drop-downs one consistent look
    private static void styleInputs(Container root) {
        for (Component c : root.getComponents()) {
            if (c instanceof JTextField) {
                c.setFont(new Font("SansSerif", Font.PLAIN, 13));
                ((JTextField) c).setBorder(new CompoundBorder(
                        BorderFactory.createLineBorder(BORDER_COLOR, 1, true), new EmptyBorder(6, 10, 6, 10)));
            } else if (c instanceof JComboBox) {
                c.setFont(new Font("SansSerif", Font.PLAIN, 13));
                c.setPreferredSize(new Dimension(c.getPreferredSize().width, 34));
            }
            if (c instanceof Container) styleInputs((Container) c);
        }
    }

    // --- Reusable UI Styling Helpers (same names as before) ---

    public static JPanel createCard(String titleText) {
        JPanel card = new JPanel(new BorderLayout(10, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.setColor(BORDER_COLOR);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        if (titleText != null && !titleText.isEmpty()) {
            JLabel lbl = new JLabel(titleText);
            lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
            lbl.setForeground(TEXT_PRIMARY);
            lbl.setBorder(new EmptyBorder(0, 0, 4, 0));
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
                g2.setColor(isEnabled() ? getBackground() : SEAT_TAKEN);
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
        btn.setBorder(new EmptyBorder(10, 18, 10, 18));

        Color hoverColor = bg.darker();
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { if (btn.isEnabled()) btn.setBackground(hoverColor); }
            @Override public void mouseExited(MouseEvent e) { if (btn.isEnabled()) btn.setBackground(bg); }
        });
        return btn;
    }

    public static void styleTable(JTable table, int statusColumnIndex) {
        table.setRowHeight(38);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setForeground(TEXT_PRIMARY);
        table.setBackground(Color.WHITE);
        table.setFillsViewportHeight(true);
        table.setGridColor(new Color(241, 245, 249));
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setSelectionBackground(new Color(224, 242, 254));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getWidth(), 38));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSel,
                                                           boolean hasFocus, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tbl, val, false, false, row, col);
                l.setText(val == null ? "" : val.toString().toUpperCase());
                l.setOpaque(true);
                l.setBackground(Color.WHITE);
                l.setForeground(TEXT_MUTED);
                l.setFont(new Font("SansSerif", Font.BOLD, 11));
                l.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, BORDER_COLOR), new EmptyBorder(0, 10, 0, 10)));
                return l;
            }
        });

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSel,
                                                           boolean hasFocus, int row, int col) {
                JLabel cell = (JLabel) super.getTableCellRendererComponent(tbl, val, isSel, false, row, col);
                cell.setBorder(new EmptyBorder(0, 10, 0, 10));
                if (!isSel) cell.setBackground(Color.WHITE);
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
