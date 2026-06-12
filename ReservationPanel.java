// ReservationPanel.java  (Tab 1 – Book Tickets)

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

public class ReservationPanel extends JPanel {

    private final EventManager manager;
    private final DashboardUI dashboard;

    private JTextField nameField, emailField;
    private JComboBox<String> categoryCombo;
    private JComboBox<Event> eventCombo;
    private JSpinner qtySpinner;
    private JLabel priceLabel, availLabel, totalLabel;

    public ReservationPanel(EventManager manager, DashboardUI dashboard) {

        this.manager = manager;
        this.dashboard = dashboard;

        setLayout(new BorderLayout(12, 12));
        setBackground(new Color(248, 248, 255));
        setBorder(new EmptyBorder(20, 25, 20, 25));

        add(buildTitle(), BorderLayout.NORTH);
        add(buildForm(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
    }

    private JLabel buildTitle() {

        JLabel l = new JLabel("🎟  Book Event Tickets");

        l.setFont(new Font("Segoe UI", Font.BOLD, 20));
        l.setForeground(new Color(60, 40, 140));
        l.setBorder(new EmptyBorder(0, 0, 8, 0));

        return l;
    }

    private JPanel buildForm() {

        JPanel p = new JPanel(new GridBagLayout());

        p.setBackground(Color.WHITE);

        p.setBorder(new CompoundBorder(
                new LineBorder(new Color(200, 190, 240), 1, true),
                new EmptyBorder(20, 25, 20, 25)));

        GridBagConstraints g = new GridBagConstraints();

        g.insets = new Insets(8, 8, 8, 8);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;

        int row = 0;

        // Customer Name

        addLabel(p, g, row, "Customer Name *");

        nameField = styledField();

        addField(p, g, row++, nameField);

        // Email

        addLabel(p, g, row, "Email Address *");

        emailField = styledField();

        addField(p, g, row++, emailField);

        // Category

        addLabel(p, g, row, "Category");

        String[] cats = {
                "All",
                "Music",
                "Conference",
                "Sports",
                "Theatre",
                "Comedy",
                "Movie"
        };

        categoryCombo = new JComboBox<>(cats);

        styleCombo(categoryCombo);

        categoryCombo.addActionListener(e -> refreshEventList());

        addField(p, g, row++, categoryCombo);

        // Event selector

        addLabel(p, g, row, "Select Event *");

        eventCombo = new JComboBox<>();

        styleCombo(eventCombo);

        eventCombo.addActionListener(e -> updateEventInfo());

        addField(p, g, row++, eventCombo);

        // Event Info

        g.gridx = 0;
        g.gridy = row;
        g.gridwidth = 2;
        g.weightx = 1;

        JPanel info = buildInfoPanel();

        p.add(info, g);

        g.gridwidth = 1;
        g.weightx = 0;

        row++;

        // Quantity Spinner (FIXED)

        addLabel(p, g, row, "Number of Tickets");

        qtySpinner = new JSpinner(
                new SpinnerNumberModel(1, 1, 500, 1)
        );

        qtySpinner.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        qtySpinner.addChangeListener(e -> updateTotal());

        addField(p, g, row++, qtySpinner);

        // Total

        addLabel(p, g, row, "Total Amount");

        totalLabel = new JLabel("₹0.00");

        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));

        totalLabel.setForeground(new Color(40, 140, 60));

        addField(p, g, row++, totalLabel);

        refreshEventList();

        return p;
    }

    private JPanel buildInfoPanel() {

        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 4));

        p.setBackground(new Color(240, 238, 255));

        p.setBorder(new RoundedBorder(8));

        priceLabel = infoChip("💰 Price: —");

        availLabel = infoChip("💺 Available: —");

        p.add(priceLabel);
        p.add(availLabel);

        return p;
    }

    private JLabel infoChip(String text) {

        JLabel l = new JLabel(text);

        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        l.setForeground(new Color(80, 60, 160));

        return l;
    }

    private JPanel buildFooter() {

        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));

        p.setBackground(new Color(248, 248, 255));

        JButton bookBtn =
                styledButton("✅  Confirm Booking",
                        new Color(60, 140, 80));

        JButton clearBtn =
                styledButton("🔄  Clear Form",
                        new Color(120, 120, 140));

        bookBtn.addActionListener(e -> doBooking());

        clearBtn.addActionListener(e -> clearForm());

        p.add(bookBtn);
        p.add(clearBtn);

        return p;
    }

    // ================= LOGIC FIXED =================

    private void refreshEventList() {

        String cat =
                (String) categoryCombo.getSelectedItem();

        eventCombo.removeAllItems();

        List<Event> list =
                "All".equals(cat)
                        ? manager.getAllEvents()
                        : manager.getEventsByCategory(cat);

        for (Event e : list)
            eventCombo.addItem(e);

        updateEventInfo();
    }

    private void updateEventInfo() {

        Event e =
                (Event) eventCombo.getSelectedItem();

        if (e == null) {

            priceLabel.setText("💰 Price: —");

            availLabel.setText("💺 Available: —");

            totalLabel.setText("₹0.00");

            return;
        }

        priceLabel.setText(
                "💰 Price: ₹" +
                        (int) e.getTicketPrice() +
                        " / ticket"
        );

        availLabel.setText(
                "💺 Available: " +
                        e.getAvailableSeats() +
                        " / " +
                        e.getTotalSeats()
        );

        // ⭐ Dynamic seat limit

        SpinnerNumberModel model =
                (SpinnerNumberModel) qtySpinner.getModel();

        model.setMaximum(
                Math.max(1,
                        e.getAvailableSeats())
        );

        updateTotal();
    }

    private void updateTotal() {

        Event e =
                (Event) eventCombo.getSelectedItem();

        if (e == null) {

            totalLabel.setText("₹0.00");

            return;
        }

        int qty =
                ((Integer) qtySpinner.getValue());

        double total =
                qty * e.getTicketPrice();

        totalLabel.setText(
                String.format("₹%.2f", total)
        );
    }

    private void doBooking() {

        String name =
                nameField.getText().trim();

        String email =
                emailField.getText().trim();

        Event event =
                (Event) eventCombo.getSelectedItem();

        int qty =
                ((Integer) qtySpinner.getValue());

        if (name.isEmpty()) {

            warn("Please enter customer name.");

            return;
        }

        if (email.isEmpty()) {

            warn("Please enter email address.");

            return;
        }

        if (event == null) {

            warn("Please select an event.");

            return;
        }

        if (event.getAvailableSeats() < qty) {

            warn("Not enough seats available!");

            return;
        }

        Booking b =
                manager.bookTickets(
                        name,
                        email,
                        event,
                        qty
                );

        if (b != null) {

            JOptionPane.showMessageDialog(this,

                    "✅ Booking Confirmed!\n\n" +
                            "Booking ID : " + b.getBookingId() + "\n" +
                            "Name       : " + b.getCustomerName() + "\n" +
                            "Event      : " + event.getName() + "\n" +
                            "Date/Time  : " + event.getDate() + " @ " + event.getTime() + "\n" +
                            "Venue      : " + event.getVenue() + "\n" +
                            "Tickets    : " + qty + "\n" +
                            "Total Paid : ₹" +
                            (int) b.getTotalAmount(),

                    "Booking Successful",

                    JOptionPane.INFORMATION_MESSAGE
            );

            clearForm();

            dashboard.refreshAll();
        }
    }

    private void clearForm() {

        nameField.setText("");

        emailField.setText("");

        categoryCombo.setSelectedIndex(0);

        qtySpinner.setValue(1);
    }

    private void warn(String msg) {

        JOptionPane.showMessageDialog(
                this,
                msg,
                "Input Error",
                JOptionPane.WARNING_MESSAGE
        );
    }

    // ================= UI HELPERS =================

    private void addLabel(
            JPanel p,
            GridBagConstraints g,
            int row,
            String text) {

        g.gridx = 0;
        g.gridy = row;
        g.weightx = 0;

        JLabel l = new JLabel(text);

        l.setFont(new Font("Segoe UI", Font.BOLD, 13));

        l.setForeground(new Color(70, 60, 110));

        p.add(l, g);
    }

    private void addField(
            JPanel p,
            GridBagConstraints g,
            int row,
            JComponent c) {

        g.gridx = 1;
        g.gridy = row;
        g.weightx = 1;

        p.add(c, g);
    }

    private JTextField styledField() {

        JTextField f = new JTextField(22);

        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        f.setBorder(new CompoundBorder(
                new LineBorder(new Color(180, 170, 220), 1, true),
                new EmptyBorder(5, 8, 5, 8)));

        return f;
    }

    private <T> void styleCombo(JComboBox<T> c) {

        c.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        c.setBackground(Color.WHITE);
    }

    private JButton styledButton(
            String text,
            Color bg) {

        JButton b = new JButton(text);

        b.setFont(new Font("Segoe UI", Font.BOLD, 13));

        b.setBackground(bg);

        b.setForeground(Color.WHITE);

        b.setFocusPainted(false);

        b.setBorder(new EmptyBorder(9, 22, 9, 22));

        b.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR));

        return b;
    }

    static class RoundedBorder extends AbstractBorder {

        private final int r;

        RoundedBorder(int r) {
            this.r = r;
        }

        public void paintBorder(
                Component c,
                Graphics g,
                int x,
                int y,
                int w,
                int h) {

            g.setColor(new Color(200, 190, 240));

            g.drawRoundRect(
                    x,
                    y,
                    w - 1,
                    h - 1,
                    r,
                    r);
        }

        public Insets getBorderInsets(Component c) {

            return new Insets(6, 10, 6, 10);
        }
    }
}