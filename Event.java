// Event.java
public class Event {
    private String eventId;
    private final String name;
    private final String category;   // Music, Conference, Sports, Theatre, Comedy
    private final String venue;
    private final String date;
    private final String time;
    private final int    totalSeats;
    private int          bookedSeats;
    private final double ticketPrice;

    private static int idCounter = 100;

    public Event(String name, String category, String venue, String date, String time, int totalSeats, double ticketPrice) {
        this.eventId     = "EVT" + (++idCounter);
        this.name        = name;
        this.category    = category;
        this.venue       = venue;
        this.date        = date;
        this.time        = time;
        this.totalSeats  = totalSeats;
        this.bookedSeats = 0;
        this.ticketPrice = ticketPrice;
    }

    // Called by DAO after loading from DB
    public void setEventId(String id)   { this.eventId     = id; }
    public void setBookedSeats(int n)   { this.bookedSeats = n;  }

    public boolean bookSeat()   { if (bookedSeats < totalSeats) { bookedSeats++; return true; } return false; }
    public boolean cancelSeat() { if (bookedSeats > 0) { bookedSeats--; return true; } return false; }

    public int     getAvailableSeats() { return totalSeats - bookedSeats; }
    public boolean isSoldOut()         { return bookedSeats >= totalSeats; }
    public double  getOccupancyPct()   { return totalSeats == 0 ? 0 : (bookedSeats * 100.0 / totalSeats); }

    // Getters
    public String getEventId()     { return eventId; }
    public String getName()        { return name; }
    public String getCategory()    { return category; }
    public String getVenue()       { return venue; }
    public String getDate()        { return date; }
    public String getTime()        { return time; }
    public int    getTotalSeats()  { return totalSeats; }
    public int    getBookedSeats() { return bookedSeats; }
    public double getTicketPrice() { return ticketPrice; }

    @Override
    public String toString() { return name + " (" + category + ") @ " + venue + " | " + date + " " + time; }
}
