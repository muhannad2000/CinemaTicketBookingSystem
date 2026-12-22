package student;

import customer.Customer;
import showtime.Showtime;
import seat.Seat;
import ticket.Ticket;

// Course reference: Week 6 - Inheritance and overriding.
public class StudentTicket extends Ticket {
    public static final double PRICE=100.0;
    public StudentTicket(int id, Customer customer, Showtime showtime, Seat seat) { super(id,customer,showtime,seat); }
    @Override public double calculatePrice() { return PRICE; }
    @Override public String getTicketType() { return "Student"; }
}
