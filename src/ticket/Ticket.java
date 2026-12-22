package ticket;

import java.util.Locale;

import customer.Customer;
import showtime.Showtime;
import seat.Seat;

// Course reference: Week 9 - Abstract classes and methods.
public abstract class Ticket {
    private final int ticketId;
    private final Customer customer;
    private final Showtime showtime;
    private final Seat seat;
    protected Ticket(int ticketId, Customer customer, Showtime showtime, Seat seat) { this.ticketId=ticketId; this.customer=customer; this.showtime=showtime; this.seat=seat; }
    public int getTicketId() { return ticketId; }
    public Customer getCustomer() { return customer; }
    public Showtime getShowtime() { return showtime; }
    public Seat getSeat() { return seat; }
    public abstract double calculatePrice();
    public abstract String getTicketType();
    public void displayTicket() { System.out.printf(Locale.US, "%s ticket for %s, seat %02d: %.2f TL\n",getTicketType(),customer.getName(),seat.getSeatNumber(),calculatePrice()); }
}
