package receipt;

import java.util.Locale;

import booking.Booking;
import ticket.Ticket;
import showtime.Showtime;

public class Receipt {
    public String generateReceipt(Booking booking) {
        if (booking == null) return "Booking was not found.";
        Ticket ticket = booking.getTicket();
        Showtime showtime = ticket.getShowtime();
        double original = ticket.calculatePrice();
        double paid = booking.getPayment().getAmount();
        return String.format(Locale.US, 
                "===== CINEMA RECEIPT =====\n" +
                "Booking ID : %d\n" +
                "Customer   : %s\n" +
                "Movie      : %s\n" +
                "Showtime   : %s\n" +
                "Hall       : %s\n" +
                "Seat       : %02d\n" +
                "Ticket     : %s\n" +
                "Original   : %.2f TL\n" +
                "Discount   : %.2f TL\n" +
                "Final price: %.2f TL\n" +
                "Payment    : %s\n" +
                "Payment Status: %s\n" +
                "Booking Status: %s\n" +
                "==========================\n",
                booking.getBookingId(), ticket.getCustomer().getName(),
                showtime.getMovie().getTitle(), showtime.getTime(),
                showtime.getCinemaHall().getHallName(), ticket.getSeat().getSeatNumber(),
                ticket.getTicketType(), original, original - paid, paid,
                booking.getPayment().getPaymentMethod(), booking.getPayment().getPaymentStatus(),
                booking.isActive() ? "ACTIVE" : "CANCELLED");
    }

    public void displayReceipt(Booking booking) {
        System.out.print(generateReceipt(booking));
    }
}
