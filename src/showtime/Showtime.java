package showtime;

import java.util.ArrayList;
import movie.Movie;
import hall.CinemaHall;
import seat.Seat;

public class Showtime {
    private final int showtimeId;
    private final Movie movie;
    private final CinemaHall cinemaHall;
    private final String time;
    // Course reference: Week 11 - ArrayList collection.
    private final ArrayList<Seat> seats = new ArrayList<>();
    public Showtime(int showtimeId, Movie movie, CinemaHall cinemaHall, String time) {
        this.showtimeId=showtimeId; this.movie=movie; this.cinemaHall=cinemaHall; this.time=time;
        for (int i=1; i<=cinemaHall.getCapacity(); i++) seats.add(new Seat(i));
    }
    public int getShowtimeId() { return showtimeId; }
    public Movie getMovie() { return movie; }
    public CinemaHall getCinemaHall() { return cinemaHall; }
    public String getTime() { return time; }
    public ArrayList<Seat> getSeats() { return new ArrayList<>(seats); }
    public int getAvailableSeats() { int count=0; for (Seat seat:seats) if (!seat.isReserved()) count++; return count; }
    public Seat findSeat(int number) { for (Seat seat:seats) if (seat.getSeatNumber()==number) return seat; return null; }
    @Override public String toString() { return movie.getTitle() + " — " + time + " — " + cinemaHall.getHallName(); }
    public void displayShowtime() { System.out.println(showtimeId+". "+movie.getTitle()+" | "+time+" | "+cinemaHall.getHallName()+" | "+getAvailableSeats()+" available"); }
}
