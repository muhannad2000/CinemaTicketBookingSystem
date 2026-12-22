package statistics;

import java.util.ArrayList;
import booking.Booking;
import movie.Movie;

public class Statistics {
    private ArrayList<Booking> active(ArrayList<Booking> bookings) { ArrayList<Booking> result=new ArrayList<>(); for (Booking b:bookings) if (b.isActive()) result.add(b); return result; }
    public int countRegularTickets(ArrayList<Booking> bookings) { return countType(bookings,"Regular"); }
    public int countStudentTickets(ArrayList<Booking> bookings) { return countType(bookings,"Student"); }
    public int countVIPTickets(ArrayList<Booking> bookings) { return countType(bookings,"VIP"); }
    private int countType(ArrayList<Booking> bookings,String type) { int count=0; for (Booking b:active(bookings)) if (b.getTicket().getTicketType().equals(type)) count++; return count; }
    public Movie findMostPopularMovie(ArrayList<Booking> bookings) { Movie best=null; int bestCount=0; ArrayList<Movie> movies=new ArrayList<>(); ArrayList<Integer> counts=new ArrayList<>(); for (Booking b:active(bookings)) { Movie m=b.getTicket().getShowtime().getMovie(); int index=movies.indexOf(m); if(index<0){movies.add(m);counts.add(1);}else counts.set(index,counts.get(index)+1); } for(int i=0;i<movies.size();i++) if(counts.get(i)>bestCount){best=movies.get(i);bestCount=counts.get(i);} return best; }
    public double calculateAverageTicketPrice(ArrayList<Booking> bookings) { double total=0; int count=0; for(Booking b:active(bookings)){total+=b.getPayment().getAmount();count++;} return count==0?0:total/count; }
}
