// DashboardUI.java  –  Main Application Frame
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/**
 * Online Event Booking System
 * Converted from Restaurant Table Booking System.
 *
 * Panel mapping:
 *   ReservationPanel → Book Tickets (Tab 1)
 *   TablePanel       → Events Overview / Availability (Tab 2)
 *   BookingPanel     → All Bookings + Cancel (Tab 3)
 *   StatsPanel       → Statistics Dashboard (Tab 4)
 */
public class DashboardUI extends JFrame {

    private final EventManager    manager;
    private final ReservationPanel reservationPanel;
    private final TablePanel       tablePanel;
    private final BookingPanel     bookingPanel;
    private final StatsPanel       statsPanel;

    public DashboardUI() {
        manager          = new EventManager();
        reservationPanel = new ReservationPanel(manager, this);
        tablePanel       = new TablePanel(manager);
        bookingPanel     = new BookingPanel(manager, this);
        statsPanel       = new StatsPanel(manager);

        setTitle("EventBook Pro – Online Event Ticket Booking System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1150, 740);
        setLocationRelativeTo(null);
        setResizable(true);
        setMinimumSize(new Dimension(900, 600));

        setLayout(new BorderLayout());
        add(buildHeader(), BorderLayout.NORTH);
        add(buildTabs(),   BorderLayout.CENTER);

        setVisible(true);
    }

    // ── Header ────────────────────────────────────────────────────────────────

    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(30, 20, 80));
        p.setPreferredSize(new Dimension(0, 64));
        p.setBorder(new EmptyBorder(0, 20, 0, 20));

        JLabel logo = new JLabel("🎪  EventBook Pro");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        logo.setForeground(Color.WHITE);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        right.setOpaque(false);

        String[] chips = {"🎵 Music", "🎤 Conference", "🏆 Sports", "🎭 Theatre", "😂 Comedy"};
        for (String c : chips) {
            JLabel chip = new JLabel(c);
            chip.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            chip.setForeground(new Color(200, 190, 255));
            right.add(chip);
        }

        p.add(logo,  BorderLayout.WEST);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    // ── Tabs ──────────────────────────────────────────────────────────────────

    private JTabbedPane buildTabs() {
        JTabbedPane tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));

        tabs.addTab("🎟  Book Tickets",      reservationPanel);
        tabs.addTab("📅  Events Overview",   tablePanel);
        tabs.addTab("📋  Booking List",      bookingPanel);
        tabs.addTab("📊  Statistics",        statsPanel);

        return tabs;
    }

    // ── Refresh hook (called by child panels after changes) ───────────────────

    public void refreshAll() {
        tablePanel.refresh();
        bookingPanel.refresh();
        statsPanel.refresh();
    }

    // ── Entry point ───────────────────────────────────────────────────────────

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new DashboardUI();
        });
    }
}
