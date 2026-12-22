package booking;

import java.util.Locale;

import payment.Payment;
import ticket.Ticket;

public class Booking {
    private final int bookingId;
    private final Ticket ticket;
    private final Payment payment;
    private boolean active=true;
    public Booking(int bookingId, Ticket ticket, Payment payment) { this.bookingId=bookingId; this.ticket=ticket; this.payment=payment; }
    public int getBookingId() { return bookingId; }
    public Ticket getTicket() { return ticket; }
    public Payment getPayment() { return payment; }
    public boolean cancelBooking() { if (!active) return false; active=false; return true; }
    public boolean isActive() { return active; }
    public void displayBooking() { System.out.printf(Locale.US, "Booking #%d | %s | %s | seat %02d | %s | %.2f TL\n",bookingId,active?"ACTIVE":"CANCELLED",ticket.getCustomer().getName(),ticket.getSeat().getSeatNumber(),ticket.getTicketType(),payment.getAmount()); }
}
