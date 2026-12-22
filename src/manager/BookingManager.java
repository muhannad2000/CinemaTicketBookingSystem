package manager;

import java.util.ArrayList;
import booking.Booking;
import customer.Customer;
import discount.Discount;
import payment.Payment;
import seat.Seat;
import showtime.Showtime;
import ticket.Ticket;

public class BookingManager {
    private final ArrayList<Booking> bookings=new ArrayList<>();
    private int nextBookingId=1;
    private int nextTicketId=1;
    private final Discount discount=new Discount();
    public Booking createBooking(Customer customer, Showtime showtime, int seatNumber, String type, String code, String method) {
        Seat seat=showtime.findSeat(seatNumber);
        if (seat==null || seat.isReserved() || customer==null) return null;
        Ticket ticket;
        switch (type.toLowerCase()) {
            case "regular": ticket=new regular.RegularTicket(nextTicketId++,customer,showtime,seat); break;
            case "student": ticket=new student.StudentTicket(nextTicketId++,customer,showtime,seat); break;
            case "vip": ticket=new vip.VIPTicket(nextTicketId++,customer,showtime,seat); break;
            default: return null;
        }
        double amount=discount.applyDiscount(ticket.calculatePrice(),code);
        Payment payment=new Payment(amount,method);
        if (!payment.processPayment() || !seat.reserve()) return null;
        Booking booking=new Booking(nextBookingId++,ticket,payment); bookings.add(booking); return booking;
    }
    public boolean cancelBooking(int id) {
        Booking booking=findBooking(id);
        if (booking==null || !booking.isActive()) return false;
        if (!booking.getPayment().refundPayment()) return false;
        booking.getTicket().getSeat().release(); booking.cancelBooking(); return true;
    }
    public Booking findBooking(int id) { for (Booking booking:bookings) if (booking.getBookingId()==id) return booking; return null; }
    public void listBookings() { if (bookings.isEmpty()) System.out.println("No bookings yet."); for (Booking booking:bookings) booking.displayBooking(); }
    public ArrayList<Booking> getBookings() { return new ArrayList<>(bookings); }
}
