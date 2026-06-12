// StatsPanel.java  (Tab 4 – Statistics)
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.Map;

public class StatsPanel extends JPanel {

    private final EventManager manager;
    private JPanel             contentPanel;

    public StatsPanel(EventManager manager) {
        this.manager = manager;
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(248, 248, 255));
        setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(248, 248, 255));
        JLabel title = new JLabel("📊  Booking Statistics");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(60, 40, 140));
        title.setBorder(new EmptyBorder(0, 0, 8, 0));
        JButton refreshBtn = new JButton("🔄 Refresh");
        refreshBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        refreshBtn.setBackground(new Color(80, 80, 160));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setFocusPainted(false);
        refreshBtn.setBorder(new EmptyBorder(6, 14, 6, 14));
        refreshBtn.addActionListener(e -> refresh());
        header.add(title,      BorderLayout.WEST);
        header.add(refreshBtn, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(new Color(248, 248, 255));

        JScrollPane scroll = new JScrollPane(contentPanel);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        contentPanel.removeAll();

        // ── KPI Cards ─────────────────────────────────────────────────────────
        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiRow.setBackground(new Color(248, 248, 255));
        kpiRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
int totalBookings = manager.getAllBookings().size();

int active = (int) manager.getAllBookings()
        .stream()
        .filter(b -> !b.isCancelled())
        .count();

int cancelled = totalBookings - active;

int tickets = manager.totalTicketsSold();

double revenue = manager.totalRevenue();

kpiRow.add(kpiCard("🎟 Total Bookings",
        String.valueOf(totalBookings),
        new Color(100, 80, 200)));

kpiRow.add(kpiCard("✅ Active",
        String.valueOf(active),
        new Color(50, 160, 80)));

kpiRow.add(kpiCard("❌ Cancelled",
        String.valueOf(cancelled),
        new Color(200, 80, 60)));

kpiRow.add(kpiCard("🎟 Tickets Sold",
        String.valueOf(tickets),
        new Color(120, 90, 210)));

kpiRow.add(kpiCard("💰 Revenue",
        "₹" + String.format("%.0f", revenue),
        new Color(40, 120, 200)));
        contentPanel.add(kpiRow);
        contentPanel.add(Box.createVerticalStrut(18));

        // ── Revenue by Category ───────────────────────────────────────────────
        contentPanel.add(sectionTitle("Revenue by Category"));
        contentPanel.add(Box.createVerticalStrut(8));
        Map<String, Double> revByCat = manager.revenueByCategory();
        double              maxRev   = revByCat.values().stream().mapToDouble(Double::doubleValue).max().orElse(1);
        JPanel catPanel = new JPanel(new GridLayout(0, 1, 0, 8));
        catPanel.setBackground(new Color(248, 248, 255));
        catPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        String[] cats = {"Music", "Conference", "Sports", "Theatre", "Comedy"};
        Color[]  clrs = {new Color(80,120,220), new Color(60,160,120), new Color(220,120,40), new Color(160,80,200), new Color(220,160,40)};
        for (int i = 0; i < cats.length; i++) {
            double val = revByCat.getOrDefault(cats[i], 0.0);
            catPanel.add(barRow(cats[i], "₹" + String.format("%.0f", val), (int)(val * 100 / (maxRev == 0 ? 1 : maxRev)), clrs[i]));
        }
        contentPanel.add(catPanel);
        contentPanel.add(Box.createVerticalStrut(18));

        // ── Tickets by Event ──────────────────────────────────────────────────
        contentPanel.add(sectionTitle("Tickets Sold per Event"));
        contentPanel.add(Box.createVerticalStrut(8));
        Map<String, Integer> ticketsByEvent = manager.ticketsByEvent();
        int maxTickets = ticketsByEvent.values().stream().mapToInt(Integer::intValue).max().orElse(1);
        JPanel evtPanel = new JPanel(new GridLayout(0, 1, 0, 8));
        evtPanel.setBackground(new Color(248, 248, 255));
        evtPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        for (Event e : manager.getAllEvents()) {
            int sold = ticketsByEvent.getOrDefault(e.getName(), 0);
            evtPanel.add(barRow(e.getName(), sold + " tickets", (int)(sold * 100.0 / (maxTickets == 0 ? 1 : maxTickets)), new Color(100, 80, 200)));
        }
        contentPanel.add(evtPanel);
        contentPanel.add(Box.createVerticalStrut(18));

        // ── Event Occupancy ───────────────────────────────────────────────────
        contentPanel.add(sectionTitle("Seat Occupancy per Event"));
        contentPanel.add(Box.createVerticalStrut(8));
        JPanel occPanel = new JPanel(new GridLayout(0, 1, 0, 8));
        occPanel.setBackground(new Color(248, 248, 255));
        occPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        for (Event e : manager.getAllEvents()) {
            int pct = (int) e.getOccupancyPct();
            Color c = pct >= 90 ? new Color(200,60,60) : pct >= 60 ? new Color(220,140,20) : new Color(50,170,80);
            occPanel.add(barRow(e.getName(), pct + "%  (" + e.getBookedSeats() + "/" + e.getTotalSeats() + ")", pct, c));
        }
        contentPanel.add(occPanel);
        contentPanel.add(Box.createVerticalStrut(20));

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // ── UI builders ───────────────────────────────────────────────────────────

    private JPanel kpiCard(String label, String value, Color accent) {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 4));
        p.setBackground(Color.WHITE);
        p.setBorder(new CompoundBorder(
            new LineBorder(accent, 2, true),
            new EmptyBorder(14, 16, 14, 16)));
        JLabel val = new JLabel(value, JLabel.CENTER);
        val.setFont(new Font("Segoe UI", Font.BOLD, 26));
        val.setForeground(accent);
        JLabel lbl = new JLabel(label, JLabel.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(Color.GRAY);
        p.add(val);
        p.add(lbl);
        return p;
    }

    private JLabel sectionTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 15));
        l.setForeground(new Color(60, 40, 140));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JPanel barRow(String label, String valStr, int pct, Color color) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setBackground(new Color(248, 248, 255));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setPreferredSize(new Dimension(220, 20));
        lbl.setForeground(new Color(60, 50, 90));

        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(Math.max(0, Math.min(100, pct)));
        bar.setStringPainted(false);
        bar.setForeground(color);
        bar.setBackground(new Color(220, 215, 240));
        bar.setBorder(null);

        JLabel valLabel = new JLabel(valStr);
        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        valLabel.setForeground(color);
        valLabel.setPreferredSize(new Dimension(120, 20));
        valLabel.setHorizontalAlignment(JLabel.RIGHT);

        row.add(lbl,      BorderLayout.WEST);
        row.add(bar,      BorderLayout.CENTER);
        row.add(valLabel, BorderLayout.EAST);
        return row;
    }
}
