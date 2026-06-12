// TablePanel.java  (Tab 2 – Events Overview)
// Replaces the restaurant table grid with event status cards.
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

public class TablePanel extends JPanel {

    private final EventManager manager;
    private JPanel             cardsPanel;

    public TablePanel(EventManager manager) {
        this.manager = manager;
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(248, 248, 255));
        setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel title = new JLabel("📅  All Events – Availability Overview");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(60, 40, 140));
        title.setBorder(new EmptyBorder(0, 0, 10, 0));
        add(title, BorderLayout.NORTH);

        cardsPanel = new JPanel(new GridLayout(0, 2, 14, 14));
        cardsPanel.setBackground(new Color(248, 248, 255));

        JScrollPane scroll = new JScrollPane(cardsPanel);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        // Legend
        add(buildLegend(), BorderLayout.SOUTH);

        refresh();
    }

    public void refresh() {
        cardsPanel.removeAll();
        List<Event> events = manager.getAllEvents();
        for (Event e : events) cardsPanel.add(buildCard(e));
        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    private JPanel buildCard(Event e) {
        // Color by occupancy
        double pct = e.getOccupancyPct();
        Color  borderColor, badgeBg;
        String statusText;
        if (e.isSoldOut()) {
            borderColor = new Color(200, 50, 50);
            badgeBg     = new Color(200, 50, 50);
            statusText  = "SOLD OUT";
        } else if (pct >= 75) {
            borderColor = new Color(220, 140, 20);
            badgeBg     = new Color(220, 140, 20);
            statusText  = "FILLING FAST";
        } else {
            borderColor = new Color(50, 160, 80);
            badgeBg     = new Color(50, 160, 80);
            statusText  = "AVAILABLE";
        }

        JPanel card = new JPanel(new BorderLayout(6, 6));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
            new LineBorder(borderColor, 2, true),
            new EmptyBorder(12, 14, 12, 14)));

        // Header row
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);

        JLabel nameLabel = new JLabel(categoryIcon(e.getCategory()) + " " + e.getName());
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        nameLabel.setForeground(new Color(40, 30, 80));
        header.add(nameLabel, BorderLayout.CENTER);

        JLabel badge = new JLabel("  " + statusText + "  ", JLabel.CENTER);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 10));
        badge.setForeground(Color.WHITE);
        badge.setBackground(badgeBg);
        badge.setOpaque(true);
        badge.setBorder(new EmptyBorder(3, 6, 3, 6));
        header.add(badge, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        // Details
        JPanel details = new JPanel(new GridLayout(4, 1, 2, 2));
        details.setBackground(Color.WHITE);
        details.add(detailRow("📍", e.getVenue()));
        details.add(detailRow("📅", e.getDate() + "  ⏰  " + e.getTime()));
        details.add(detailRow("💰", "₹" + (int) e.getTicketPrice() + " per ticket"));

        // Progress bar row
        JPanel progRow = new JPanel(new BorderLayout(6, 0));
        progRow.setBackground(Color.WHITE);
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue((int) pct);
        bar.setStringPainted(false);
        bar.setBackground(new Color(230, 230, 240));
        bar.setForeground(badgeBg);
        bar.setBorder(new EmptyBorder(0, 0, 0, 0));
        bar.setPreferredSize(new Dimension(0, 8));
        JLabel pctLbl = new JLabel(e.getBookedSeats() + "/" + e.getTotalSeats());
        pctLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        pctLbl.setForeground(Color.GRAY);
        progRow.add(bar,    BorderLayout.CENTER);
        progRow.add(pctLbl, BorderLayout.EAST);
        details.add(progRow);

        card.add(details, BorderLayout.CENTER);
        return card;
    }

    private JLabel detailRow(String icon, String text) {
        JLabel l = new JLabel(icon + "  " + text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setForeground(new Color(80, 75, 100));
        return l;
    }

    private JPanel buildLegend() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 4));
        p.setBackground(new Color(248, 248, 255));
        p.add(legendChip("●", new Color(50, 160, 80),  "Available"));
        p.add(legendChip("●", new Color(220, 140, 20), "Filling Fast (>75%)"));
        p.add(legendChip("●", new Color(200, 50, 50),  "Sold Out"));
        return p;
    }

    private JLabel legendChip(String dot, Color c, String label) {
        JLabel l = new JLabel(dot + "  " + label);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setForeground(c);
        return l;
    }

    private String categoryIcon(String cat) {
        return switch (cat) {
            case "Music"      -> "🎵";
            case "Conference" -> "🎤";
            case "Sports"     -> "🏆";
            case "Theatre"    -> "🎭";
            case "Comedy"     -> "😂";
            default           -> "📌";
        };
    }
}
