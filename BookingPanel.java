// BookingPanel.java  (Tab 3 – My Bookings)
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class BookingPanel extends JPanel {

    private final EventManager manager;
    private final DashboardUI  dashboard;

    private JTable           table;
    private DefaultTableModel model;
    private JLabel           summaryLabel;

    public BookingPanel(EventManager manager, DashboardUI dashboard) {
        this.manager   = manager;
        this.dashboard = dashboard;
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(248, 248, 255));
        setBorder(new EmptyBorder(18, 20, 18, 20));

        add(buildHeader(),  BorderLayout.NORTH);
        add(buildTable(),   BorderLayout.CENTER);
        add(buildFooter(),  BorderLayout.SOUTH);

        refresh();
    }

    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(248, 248, 255));

        JLabel title = new JLabel("📋  All Bookings");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(60, 40, 140));

        summaryLabel = new JLabel("");
        summaryLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        summaryLabel.setForeground(Color.GRAY);

        p.add(title,        BorderLayout.WEST);
        p.add(summaryLabel, BorderLayout.EAST);
        p.setBorder(new EmptyBorder(0, 0, 8, 0));
        return p;
    }

    private JScrollPane buildTable() {
        String[] cols = {"Booking ID", "Customer", "Email", "Event", "Date", "Tickets", "Amount (₹)", "Booked At", "Status"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(28);
        table.setGridColor(new Color(220, 215, 245));
        table.setSelectionBackground(new Color(210, 200, 255));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(100, 80, 200));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setShowGrid(true);

        // Status column renderer
        table.getColumnModel().getColumn(8).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                l.setHorizontalAlignment(JLabel.CENTER);
                l.setFont(new Font("Segoe UI", Font.BOLD, 11));
                if ("CONFIRMED".equals(val)) {
                    l.setForeground(new Color(30, 140, 60));
                } else {
                    l.setForeground(new Color(180, 50, 50));
                }
                return l;
            }
        });

        // Column widths
        int[] widths = {80, 110, 140, 180, 90, 60, 90, 140, 90};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(new Color(180, 170, 230), 1, true));
        return scroll;
    }

    private JPanel buildFooter() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 5));
        p.setBackground(new Color(248, 248, 255));

        JButton cancelBtn  = styledButton("❌  Cancel Selected Booking", new Color(180, 50, 50));
        JButton refreshBtn = styledButton("🔄  Refresh", new Color(80, 80, 160));

        cancelBtn.addActionListener(e  -> doCancelSelected());
        refreshBtn.addActionListener(e -> { refresh(); dashboard.refreshAll(); });

        p.add(cancelBtn);
        p.add(refreshBtn);
        return p;
    }

    public void refresh() {
        model.setRowCount(0);
        List<Booking> all = manager.getAllBookings();
        for (Booking b : all) {
            model.addRow(new Object[]{
                b.getBookingId(),
                b.getCustomerName(),
                b.getCustomerEmail(),
                b.getEvent().getName(),
                b.getEvent().getDate(),
                b.getTickets(),
                String.format("%.0f", b.getTotalAmount()),
                b.getBookedAtStr(),
                b.isCancelled() ? "CANCELLED" : "CONFIRMED"
            });
        }
        long active    = all.stream().filter(b -> !b.isCancelled()).count();
        long cancelled = all.stream().filter(Booking::isCancelled).count();
        summaryLabel.setText("Total: " + all.size() + "  |  Active: " + active + "  |  Cancelled: " + cancelled);
    }

    private void doCancelSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Please select a booking to cancel.", "No Selection", JOptionPane.WARNING_MESSAGE); return; }
        String id     = (String) model.getValueAt(row, 0);
        String status = (String) model.getValueAt(row, 8);
        if ("CANCELLED".equals(status)) { JOptionPane.showMessageDialog(this, "This booking is already cancelled.", "Already Cancelled", JOptionPane.INFORMATION_MESSAGE); return; }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Cancel booking " + id + "?\nSeats will be released back to the event.",
            "Confirm Cancellation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean ok = manager.cancelBooking(id);
            if (ok) {
                JOptionPane.showMessageDialog(this, "✅ Booking " + id + " cancelled successfully.", "Cancelled", JOptionPane.INFORMATION_MESSAGE);
                refresh();
                dashboard.refreshAll();
            }
        }
    }

    private JButton styledButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(8, 18, 8, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
}
