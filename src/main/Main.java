package main;

import java.util.ArrayList;
import movie.Movie;
import hall.CinemaHall;
import showtime.Showtime;
import manager.BookingManager;
import guimain.CinemaFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        ArrayList<Movie> movies = createMovies();
        ArrayList<Showtime> showtimes = createShowtimes(movies);
        BookingManager manager = new BookingManager();

        SwingUtilities.invokeLater(new Runnable() {
            @Override
2public void run() {
                CinemaFrame frame = new CinemaFrame(movies, showtimes, manager);
                frame.setVisible(true);
            }
        });
    }

    public static ArrayList<Movie> createMovies() {
        ArrayList<Movie> movies = new ArrayList<Movie>();
        movies.add(new Movie(1, "Interstellar", "Science Fiction", 169));
        movies.add(new Movie(2, "Inception", "Science Fiction", 148));
        movies.add(new Movie(3, "The Dark Knight", "Action", 152));
        movies.add(new Movie(4, "Avatar", "Adventure", 162));
        movies.add(new Movie(5, "The Lion King", "Animation", 88));
        return movies;
    }

    public static ArrayList<Showtime> createShowtimes(ArrayList<Movie> movies) {
        ArrayList<Showtime> showtimes = new ArrayList<Showtime>();
        CinemaHall[] halls = {
            new CinemaHall(1, "Hall 1"),
            new CinemaHall(2, "Hall 2"),
            new CinemaHall(3, "Hall 3")
        };
        String[][] movieTimes = {
            {"12:00", "16:00", "20:00"}, {"12:00", "16:00", "20:00"},
            {"12:00", "16:00", "20:00"}, {"12:00", "16:00", "20:00"},
            {"12:00", "16:00", "20:00"}
        };
        int[] movieHalls = {0, 0, 1, 1, 2};
        int id = 1;
        for (int movieIndex = 0; movieIndex < movies.size(); movieIndex++) {
            for (String time : movieTimes[movieIndex]) {
                showtimes.add(new Showtime(id++, movies.get(movieIndex), halls[movieHalls[movieIndex]], time));
            }
        }
        return showtimes;
    }
}
