package report;

import java.util.ArrayList;
import java.util.Locale;
import booking.Booking;
import statistics.Statistics;
import movie.Movie;

public class SalesReport {
    public double calculateTotalRevenue(ArrayList<Booking> bookings) {
        double total = 0;
        for (Booking booking : bookings) {
            if (booking.isActive()) total += booking.getPayment().getAmount();
        }
        return total;
    }

    public int countActiveBookings(ArrayList<Booking> bookings) {
        int count = 0;
        for (Booking booking : bookings) if (booking.isActive()) count++;
        return count;
    }

    public int countCancelledBookings(ArrayList<Booking> bookings) {
        int count = 0;
        for (Booking booking : bookings) if (!booking.isActive()) count++;
        return count;
    }

    public String generateReport(ArrayList<Booking> bookings) {
        Statistics statistics = new Statistics();
        Movie popular = statistics.findMostPopularMovie(bookings);
        String popularTitle = "N/A";
        if (popular != null) popularTitle = popular.getTitle();
        return String.format(Locale.US, 
                "============ SALES REPORT ============\n" +
                "Total bookings       : %d\n" +
                "Active bookings      : %d\n" +
                "Cancelled bookings   : %d\n" +
                "Regular tickets      : %d\n" +
                "Student tickets      : %d\n" +
                "VIP tickets          : %d\n" +
                "Total revenue        : %.2f TL\n" +
                "Average ticket price : %.2f TL\n" +
                "Most popular movie   : %s\n" +
                "======================================\n",
                bookings.size(), countActiveBookings(bookings), countCancelledBookings(bookings),
                statistics.countRegularTickets(bookings), statistics.countStudentTickets(bookings),
                statistics.countVIPTickets(bookings), calculateTotalRevenue(bookings),
                statistics.calculateAverageTicketPrice(bookings), popularTitle);
    }
}
