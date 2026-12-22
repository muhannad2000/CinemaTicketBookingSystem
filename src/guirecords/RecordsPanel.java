package guirecords;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JLabel;
import javax.swing.table.DefaultTableModel;
import booking.Booking;
import guimain.Theme;
import manager.BookingManager;
import report.SalesReport;
import statistics.Statistics;
import movie.Movie;

public class RecordsPanel extends JPanel {
    private final BookingManager manager;
    private final boolean salesPage;
    private final Runnable onChange;
    private final DefaultTableModel model;
    private final JTable table;
    private final JLabel[] reportValues;

    public RecordsPanel(BookingManager manager, boolean salesPage, Runnable onChange) {
        this.manager = manager;
        this.salesPage = salesPage;
        this.onChange = onChange;
        setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(28, 30, 28, 30));
        JPanel heading = new JPanel(new BorderLayout(0, 5));
        heading.setOpaque(false);
        heading.add(Theme.label(salesPage ? "Sales Report" : "Bookings", 30, true, Theme.TEXT), BorderLayout.NORTH);
        if (salesPage) heading.add(Theme.label("A clear overview of ticket sales and booking activity.", 14, false, Theme.MUTED), BorderLayout.SOUTH);
        add(heading, BorderLayout.NORTH);
        if (salesPage) {
            String[] titles = {"Total Bookings", "Active Bookings", "Cancelled Bookings",
                    "Regular Tickets", "Student Tickets", "VIP Tickets", "Total Revenue",
                    "Average Ticket Price", "Most Popular Movie"};
            reportValues = new JLabel[titles.length];
            JPanel grid = new JPanel(new java.awt.GridLayout(3, 3, 14, 14));
            grid.setOpaque(false);
            grid.setBorder(BorderFactory.createEmptyBorder(22, 0, 0, 0));
            for (int i = 0; i < titles.length; i++) grid.add(metricCard(titles[i], i));
            add(grid, BorderLayout.CENTER);
            model = null;
            table = null;
        } else {
            reportValues = null;
            model = new DefaultTableModel(new Object[]{"Booking", "Customer", "Movie", "Showtime", "Seat", "Type", "Price", "Status"}, 0) {
                @Override public boolean isCellEditable(int row, int column) { return false; }
            };
            table = new JTable(model);
            table.setRowHeight(42);
            table.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13));
            table.setForeground(Theme.TEXT);
            table.setBackground(Theme.CARD);
            table.setGridColor(Theme.BORDER);
            table.setSelectionBackground(new Color(68, 68, 72));
            table.setSelectionForeground(Theme.TEXT);
            table.getTableHeader().setBackground(Theme.SOFT);
            table.getTableHeader().setForeground(Theme.TEXT);
            table.getTableHeader().setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 12));
            table.setFillsViewportHeight(true);
            add(new JScrollPane(table), BorderLayout.CENTER);
            JButton cancel = Theme.button("Cancel Selected Booking", true);
            cancel.addActionListener(event -> cancelSelected());
            JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            actions.setOpaque(false);
            actions.add(cancel);
            add(actions, BorderLayout.SOUTH);
        }
        refresh();
    }

    public void refresh() {
        if (salesPage) {
            ArrayList<Booking> bookings = manager.getBookings();
            Statistics stats = new Statistics();
            SalesReport report = new SalesReport();
            Movie popular = stats.findMostPopularMovie(bookings);
            String[] values = {
                    String.valueOf(bookings.size()),
                    String.valueOf(report.countActiveBookings(bookings)),
                    String.valueOf(report.countCancelledBookings(bookings)),
                    String.valueOf(stats.countRegularTickets(bookings)),
                    String.valueOf(stats.countStudentTickets(bookings)),
                    String.valueOf(stats.countVIPTickets(bookings)),
                    String.format(java.util.Locale.US, "%.2f TL", report.calculateTotalRevenue(bookings)),
                    String.format(java.util.Locale.US, "%.2f TL", stats.calculateAverageTicketPrice(bookings)),
                    popular == null ? "—" : popular.getTitle()
            };
            for (int i = 0; i < reportValues.length; i++) reportValues[i].setText(values[i]);
            return;
        }
        model.setRowCount(0);
        for (Booking booking : manager.getBookings()) {
            model.addRow(new Object[]{
                    "#" + booking.getBookingId(),
                    booking.getTicket().getCustomer().getName(),
                    booking.getTicket().getShowtime().getMovie().getTitle(),
                    booking.getTicket().getShowtime().getTime(),
                    String.format("%02d", booking.getTicket().getSeat().getSeatNumber()),
                    booking.getTicket().getTicketType(),
                    String.format(java.util.Locale.US, "%.2f TL", booking.getPayment().getAmount()),
                    booking.isActive() ? "Active" : "Cancelled"
            });
        }
    }

    private JPanel metricCard(String title, int index) {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 16));
        card.add(Theme.label(title, 14, false, Theme.MUTED), BorderLayout.NORTH);
        JLabel value = Theme.label("0", index == 8 ? 20 : 27, true, Theme.TEXT);
        reportValues[index] = value;
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private void cancelSelected() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) return;
        int bookingId = Integer.parseInt(model.getValueAt(selectedRow, 0).toString().substring(1));
        if (manager.cancelBooking(bookingId)) {
            refresh();
            onChange.run();
        }
    }
}
