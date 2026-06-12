// EventDAO.java
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the events table.
 * Replaces the in-memory events list in EventManager.
 */
public class EventDAO {

    // ── Fetch all events ──────────────────────────────────────────────────────
    public List<Event> getAllEvents() {
        List<Event> list = new ArrayList<>();
        String sql = "SELECT * FROM events ORDER BY date, time";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // ── Fetch by category ─────────────────────────────────────────────────────
    public List<Event> getEventsByCategory(String category) {
        List<Event> list = new ArrayList<>();
        String sql = "SELECT * FROM events WHERE category = ? ORDER BY date";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, category);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // ── Fetch single event by ID ──────────────────────────────────────────────
    public Event getEventById(String eventId) {
        String sql = "SELECT * FROM events WHERE event_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, eventId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // ── Increment booked_seats (called when booking) ──────────────────────────
    public boolean incrementBookedSeats(String eventId, int qty) {
        String sql = "UPDATE events SET booked_seats = booked_seats + ? " +
                     "WHERE event_id = ? AND (total_seats - booked_seats) >= ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, qty);
            ps.setString(2, eventId);
            ps.setInt(3, qty);
            return ps.executeUpdate() > 0;  // 0 rows = not enough seats
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ── Decrement booked_seats (called on cancel) ─────────────────────────────
    public boolean decrementBookedSeats(String eventId, int qty) {
        String sql = "UPDATE events SET booked_seats = booked_seats - ? " +
                     "WHERE event_id = ? AND booked_seats >= ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, qty);
            ps.setString(2, eventId);
            ps.setInt(3, qty);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ── Map ResultSet row → Event object ─────────────────────────────────────
    private Event mapRow(ResultSet rs) throws SQLException {
        Event e = new Event(
            rs.getString("name"),
            rs.getString("category"),
            rs.getString("venue"),
            rs.getString("date"),
            rs.getString("time"),
            rs.getInt("total_seats"),
            rs.getDouble("ticket_price")
        );
        e.setEventId(rs.getString("event_id"));
        e.setBookedSeats(rs.getInt("booked_seats"));
        return e;
    }
}
