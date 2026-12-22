package seat;

public class Seat {
    private final int seatNumber;
    private boolean reserved;
    public Seat(int seatNumber) { this.seatNumber=seatNumber; }
    public int getSeatNumber() { return seatNumber; }
    public boolean reserve() { if (reserved) return false; reserved=true; return true; }
    public void release() { reserved=false; }
    public boolean isReserved() { return reserved; }
}
