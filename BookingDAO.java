// BookingDAO.java
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the bookings table.
 * Handles insert, cancel, and all read queries.
 */
public class BookingDAO {

    private final EventDAO eventDAO = new EventDAO();

    // ── Insert new booking ────────────────────────────────────────────────────
    public boolean insertBooking(Booking b) {
        String sql = "INSERT INTO bookings " +
                     "(booking_id, customer_name, customer_email, event_id, tickets, total_amount, booked_at, cancelled) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, 0)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, b.getBookingId());
            ps.setString(2, b.getCustomerName());
            ps.setString(3, b.getCustomerEmail());
            ps.setString(4, b.getEvent().getEventId());
            ps.setInt   (5, b.getTickets());
            ps.setDouble(6, b.getTotalAmount());
            ps.setString(7, LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ── Mark booking as cancelled ─────────────────────────────────────────────
    public boolean cancelBooking(String bookingId) {
        String sql = "UPDATE bookings SET cancelled = 1 WHERE booking_id = ? AND cancelled = 0";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, bookingId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ── Fetch all bookings ────────────────────────────────────────────────────
    public List<Booking> getAllBookings() {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.*, e.name as event_name FROM bookings b " +
                     "JOIN events e ON b.event_id = e.event_id " +
                     "ORDER BY b.booked_at DESC";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // ── Fetch active (non-cancelled) bookings ─────────────────────────────────
    public List<Booking> getActiveBookings() {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.*, e.name as event_name FROM bookings b " +
                     "JOIN events e ON b.event_id = e.event_id " +
                     "WHERE b.cancelled = 0 ORDER BY b.booked_at DESC";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // ── Total revenue ─────────────────────────────────────────────────────────
    public double getTotalRevenue() {
        String sql = "SELECT COALESCE(SUM(total_amount), 0) FROM bookings WHERE cancelled = 0";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // ── Total tickets sold ────────────────────────────────────────────────────
    public int getTotalTicketsSold() {
        String sql = "SELECT COALESCE(SUM(tickets), 0) FROM bookings WHERE cancelled = 0";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // ── Revenue grouped by category ───────────────────────────────────────────
    public List<Object[]> getRevenueByCategory() {
        List<Object[]> result = new ArrayList<>();
        String sql = "SELECT e.category, SUM(b.total_amount) as rev " +
                     "FROM bookings b JOIN events e ON b.event_id = e.event_id " +
                     "WHERE b.cancelled = 0 GROUP BY e.category ORDER BY rev DESC";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) result.add(new Object[]{rs.getString(1), rs.getDouble(2)});
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    // ── Tickets grouped by event ──────────────────────────────────────────────
    public List<Object[]> getTicketsByEvent() {
        List<Object[]> result = new ArrayList<>();
        String sql = "SELECT e.name, SUM(b.tickets) as total " +
                     "FROM bookings b JOIN events e ON b.event_id = e.event_id " +
                     "WHERE b.cancelled = 0 GROUP BY e.event_id ORDER BY total DESC";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) result.add(new Object[]{rs.getString(1), rs.getInt(2)});
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    // ── Map ResultSet row → Booking object ───────────────────────────────────
    private Booking mapRow(ResultSet rs) throws SQLException {
        Event event = eventDAO.getEventById(rs.getString("event_id"));
        Booking b = new Booking(
            rs.getString("customer_name"),
            rs.getString("customer_email"),
            event,
            rs.getInt("tickets")
        );
        b.setBookingId(rs.getString("booking_id"));
        b.setBookedAtStr(rs.getString("booked_at"));
        if (rs.getInt("cancelled") == 1) b.cancel();
        return b;
    }
}
