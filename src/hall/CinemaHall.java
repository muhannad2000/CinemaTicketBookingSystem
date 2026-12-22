package hall;

public class CinemaHall {
    private final int hallId;
    private final String hallName;
    private final int capacity;
    public CinemaHall(int hallId, String hallName) { this(hallId, hallName, 20); }
    public CinemaHall(int hallId, String hallName, int capacity) { this.hallId=hallId; this.hallName=hallName; this.capacity=capacity; }
    public int getHallId() { return hallId; }
    public String getHallName() { return hallName; }
    public int getCapacity() { return capacity; }
    public void displayInfo() { System.out.println(hallName+" ("+capacity+" seats)"); }
}
