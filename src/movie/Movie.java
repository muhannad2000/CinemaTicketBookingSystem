package movie;

public class Movie {
    private final int movieId;
    private String title;
    private String genre;
    private int duration;

    public Movie(int movieId, String title, String genre, int duration) {
        this.movieId = movieId; this.title = title; this.genre = genre; this.duration = duration;
    }
    public int getMovieId() { return movieId; }
    public String getTitle() { return title; }
    public String getGenre() { return genre; }
    public int getDuration() { return duration; }
    public void setTitle(String title) { this.title = title; }
    public void setGenre(String genre) { this.genre = genre; }
    public void setDuration(int duration) { if (duration > 0) this.duration = duration; }
    public void displayInfo() { System.out.println(this); }
    @Override public String toString() { return movieId + ". " + title + " (" + genre + ", " + duration + " min)"; }
}
