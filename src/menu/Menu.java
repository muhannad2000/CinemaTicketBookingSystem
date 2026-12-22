package menu;

import java.util.ArrayList;
import java.util.Locale;
import java.util.Scanner;
import booking.Booking;
import customer.Customer;
import discount.Discount;
import input.InputHandler;
import manager.BookingManager;
import movie.Movie;
import receipt.Receipt;
import report.SalesReport;
import showtime.Showtime;
import statistics.Statistics;
import validation.Validator;
import seat.Seat;
import ticket.Ticket;
import regular.RegularTicket;
import student.StudentTicket;
import vip.VIPTicket;

public class Menu {
    private final ArrayList<Movie> movies;
    private final ArrayList<Customer> customers = new ArrayList<Customer>();
    private final ArrayList<Showtime> showtimes;
    private final BookingManager manager;
    private final InputHandler input;
    private final Receipt receipt = new Receipt();
    private int nextCustomerId = 1;

    public Menu(ArrayList<Movie> movies, ArrayList<Showtime> showtimes,
                BookingManager manager, Scanner scanner) {
        this.movies = movies;
        this.showtimes = showtimes;
        this.manager = manager;
        this.input = new InputHandler(scanner);
    }

    public void start() {
        boolean running = true;
        while (running) {
            showMenu();
            int choice = input.readInt("Enter your choice: ");
            if (choice < 0 || choice > 9) {
                System.out.println("Invalid menu selection.");
            } else {
                switch (choice) {
                    case 1: listMovies(); break;
                    case 2: registerCustomer(); break;
                    case 3: listShowtimes(); break;
                    case 4: viewAvailableSeats(); break;
                    case 5: bookTicket(); break;
                    case 6: cancelBooking(); break;
                    case 7: manager.listBookings(); break;
                    case 8: System.out.print(new SalesReport().generateReport(manager.getBookings())); break;
                    case 9: showPopularMovie(); break;
                    case 0: running = false; break;
                    default: System.out.println("Invalid menu selection.");
                }
            }
        }
        System.out.println("Thank you. Goodbye!");
    }

    private void showMenu() {
        System.out.println("\n========================================");
        System.out.println("      CINEMA TICKET BOOKING SYSTEM");
        System.out.println("========================================");
        System.out.println("1. List Movies");
        System.out.println("2. Register Customer");
        System.out.println("3. List Showtimes");
        System.out.println("4. View Available Seats");
        System.out.println("5. Book a Ticket");
        System.out.println("6. Cancel Booking");
        System.out.println("7. View All Bookings");
        System.out.println("8. Sales Report");
        System.out.println("9. Movie Statistics");
        System.out.println("0. Exit");
        System.out.println("========================================");
    }

    private void listMovies() {
        for (Movie movie : movies) movie.displayInfo();
    }

    private void registerCustomer() {
        String name = input.readText("Name: ");
        String email = input.readLine("Email: ").trim();
        if (!Validator.isValidName(name) || !Validator.isValidEmail(email)) {
            System.out.println("Invalid name or email.");
            return;
        }
        Customer customer = new Customer(nextCustomerId, name, email);
        nextCustomerId++;
        customers.add(customer);
        System.out.println("Registered customer #" + customer.getCustomerId());
    }

    private void listShowtimes() {
        for (Showtime showtime : showtimes) showtime.displayShowtime();
    }

    private Showtime chooseShowtime(Movie movie) {
        for (Showtime showtime : showtimes) {
            if (showtime.getMovie().getMovieId() == movie.getMovieId()) showtime.displayShowtime();
        }
        int id = input.readInt("Showtime ID: ");
        for (Showtime showtime : showtimes) {
            if (showtime.getShowtimeId() == id && showtime.getMovie().getMovieId() == movie.getMovieId()) return showtime;
        }
        System.out.println("Showtime not found.");
        return null;
    }

    private Movie chooseMovie() {
        listMovies();
        int id = input.readInt("Movie ID: ");
        for (Movie movie : movies) if (movie.getMovieId() == id) return movie;
        System.out.println("Movie not found.");
        return null;
    }

    private Showtime chooseAnyShowtime() {
        listShowtimes();
        int id = input.readInt("Showtime ID: ");
        for (Showtime showtime : showtimes) if (showtime.getShowtimeId() == id) return showtime;
        System.out.println("Showtime not found.");
        return null;
    }

    private void viewAvailableSeats() {
        Showtime showtime = chooseAnyShowtime();
        if (showtime != null) displaySeatLayout(showtime);
    }

    private void displaySeatLayout(Showtime showtime) {
        System.out.println("             SCREEN");
        for (int number = 1; number <= showtime.getCinemaHall().getCapacity(); number++) {
            Seat seat = showtime.findSeat(number);
            if (seat.isReserved()) System.out.print("[XX] ");
            else System.out.printf(Locale.US, "[%02d] ", number);
            if (number % 5 == 0) System.out.println();
        }
    }

    private void bookTicket() {
        if (customers.isEmpty()) {
            System.out.println("Register a customer first.");
            return;
        }
        System.out.println("Customers:");
        for (Customer customer : customers) customer.displayInfo();
        int customerId = input.readInt("Customer ID: ");
        Customer customer = findCustomer(customerId);
        if (customer == null) {
            System.out.println("Customer not found.");
            return;
        }
        Movie movie = chooseMovie();
        if (movie == null) return;
        Showtime showtime = chooseShowtime(movie);
        if (showtime == null) return;
        displaySeatLayout(showtime);
        int seatNumber = input.readInt("Seat number: ");
        if (!Validator.isValidSeatNumber(seatNumber, showtime.getCinemaHall().getCapacity())
                || showtime.findSeat(seatNumber).isReserved()) {
            System.out.println("Seat is invalid or already reserved.");
            return;
        }
        String type = input.readText("Ticket type (regular/student/vip): ").toLowerCase();
        if (!type.equals("regular") && !type.equals("student") && !type.equals("vip")) {
            System.out.println("Unknown ticket type.");
            return;
        }
        String code = input.readLine("Discount code (enter NONE to skip): ").trim();
        Seat selectedSeat = showtime.findSeat(seatNumber);
        Ticket previewTicket;
        if (type.equals("student")) previewTicket = new StudentTicket(0, customer, showtime, selectedSeat);
        else if (type.equals("vip")) previewTicket = new VIPTicket(0, customer, showtime, selectedSeat);
        else previewTicket = new RegularTicket(0, customer, showtime, selectedSeat);
        double finalPrice = new Discount().applyDiscount(previewTicket.calculatePrice(), code);
        System.out.printf(Locale.US, "Final price: %.2f TL\n", finalPrice);
        String method = input.readLine("Payment method (cash/card): ").trim().toLowerCase();
        if (!method.equals("cash") && !method.equals("card")) {
            System.out.println("Choose cash or card.");
            return;
        }
        String answer = input.readLine("Confirm booking? (y/n): ").trim().toLowerCase();
        if (!answer.equals("y")) {
            System.out.println("Booking cancelled before payment.");
            return;
        }
        Booking booking = manager.createBooking(customer, showtime, seatNumber, type, code, method);
        if (booking == null) {
            System.out.println("Booking could not be completed; the seat may have been taken.");
        } else {
            receipt.displayReceipt(booking);
        }
    }

    private Customer findCustomer(int customerId) {
        for (Customer customer : customers) {
            if (customer.getCustomerId() == customerId) return customer;
        }
        return null;
    }

    private void cancelBooking() {
        int id = input.readInt("Booking ID to cancel: ");
        if (manager.cancelBooking(id)) System.out.println("Booking cancelled and payment refunded.");
        else System.out.println("Booking not found or already cancelled.");
    }

    private void showPopularMovie() {
        Movie movie = new Statistics().findMostPopularMovie(manager.getBookings());
        if (movie == null) System.out.println("Most popular movie: No active bookings");
        else System.out.println("Most popular movie: " + movie.getTitle());
    }
}
