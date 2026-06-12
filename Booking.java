// Booking.java  (updated – added setBookingId, setBookedAtStr for DAO mapping)
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Booking {
    private static int counter = 5000;

    private       String  bookingId;
    private final String  customerName;
    private final String  customerEmail;
    private final Event   event;
    private final int     tickets;
    private final double  totalAmount;
    private       String  bookedAtStr;
    private       boolean cancelled;

    public Booking(String customerName, String customerEmail, Event event, int tickets) {
        this.bookingId     = "BK" + (++counter);
        this.customerName  = customerName;
        this.customerEmail = customerEmail;
        this.event         = event;
        this.tickets       = tickets;
        this.totalAmount   = tickets * (event != null ? event.getTicketPrice() : 0);
        this.bookedAtStr   = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));
        this.cancelled     = false;
    }

    // Called by DAO after loading from DB
    public void setBookingId(String id)    { this.bookingId   = id;  }
    public void setBookedAtStr(String str) { this.bookedAtStr = str; }

    public void cancel() { this.cancelled = true; }

    public String  getBookingId()     { return bookingId; }
    public String  getCustomerName()  { return customerName; }
    public String  getCustomerEmail() { return customerEmail; }
    public Event   getEvent()         { return event; }
    public int     getTickets()       { return tickets; }
    public double  getTotalAmount()   { return totalAmount; }
    public boolean isCancelled()      { return cancelled; }
    public String  getBookedAtStr()   { return bookedAtStr; }

    @Override
    public String toString() {
        return String.format("[%s] %s | %s | %d ticket(s) | ₹%.0f | %s",
            bookingId, customerName,
            event != null ? event.getName() : "N/A",
            tickets, totalAmount,
            cancelled ? "CANCELLED" : "CONFIRMED");
    }
}
