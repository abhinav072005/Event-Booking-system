// EventManager.java  (FULLY CORRECTED)
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Business logic layer.
 * All data now persisted to MySQL via DAOs.
 */
public class EventManager {

    private final EventDAO   eventDAO   = new EventDAO();
    private final BookingDAO bookingDAO = new BookingDAO();

    // ── Events ─────────────────────────────────────────

    public List<Event> getAllEvents() { 
        return eventDAO.getAllEvents(); 
    }

    public List<Event> getEventsByCategory(String category) {
        if ("All".equals(category)) return getAllEvents();
        return eventDAO.getEventsByCategory(category);
    }

    public Event findEventById(String id) { 
        return eventDAO.getEventById(id); 
    }

    // ── Booking ───────────────────────────────────────

    public synchronized Booking bookTickets(
        String name,
        String email,
        Event event,
        int qty
    ) {

        Event fresh = eventDAO.getEventById(event.getEventId());

        if (fresh == null || fresh.getAvailableSeats() < qty)
            return null;

        boolean seated =
            eventDAO.incrementBookedSeats(event.getEventId(), qty);

        if (!seated) return null;

        Booking b = new Booking(name, email, fresh, qty);

        boolean saved = bookingDAO.insertBooking(b);

        if (!saved) {

            eventDAO.decrementBookedSeats(
                event.getEventId(),
                qty
            );

            return null;
        }

        return b;
    }

    // ── Cancel Booking ───────────────────────────────

    public synchronized boolean cancelBooking(String bookingId) {

        Booking target =
            bookingDAO.getAllBookings().stream()
                .filter(b ->
                    b.getBookingId().equals(bookingId)
                    && !b.isCancelled()
                )
                .findFirst()
                .orElse(null);

        if (target == null) return false;

        boolean ok =
            bookingDAO.cancelBooking(bookingId);

        if (ok) {

            eventDAO.decrementBookedSeats(
                target.getEvent().getEventId(),
                target.getTickets()
            );
        }

        return ok;
    }

    // ── Booking Lists ───────────────────────────────

    public List<Booking> getAllBookings() {
        return bookingDAO.getAllBookings();
    }

    public List<Booking> getActiveBookings() {
        return bookingDAO.getActiveBookings();
    }

    // ── Stats (FIXED HERE) ───────────────────────────

    public double totalRevenue() {
        return bookingDAO.getTotalRevenue();
    }

    public int totalTicketsSold() {
        return bookingDAO.getTotalTicketsSold();
    }

    /* FIX: Convert List<Object[]> → Map<String, Double> */

    public Map<String, Double> revenueByCategory() {

        Map<String, Double> map = new HashMap<>();

        List<Object[]> list =
            bookingDAO.getRevenueByCategory();

        for (Object[] row : list) {

            String category =
                (String) row[0];

            Double revenue =
                ((Number) row[1]).doubleValue();

            map.put(category, revenue);
        }

        return map;
    }

    /* FIX: Convert List<Object[]> → Map<String, Integer> */

    public Map<String, Integer> ticketsByEvent() {

        Map<String, Integer> map = new HashMap<>();

        List<Object[]> list =
            bookingDAO.getTicketsByEvent();

        for (Object[] row : list) {

            String event =
                (String) row[0];

            Integer tickets =
                ((Number) row[1]).intValue();

            map.put(event, tickets);
        }

        return map;
    }
}