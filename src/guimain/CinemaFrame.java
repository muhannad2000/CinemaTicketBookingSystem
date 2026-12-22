package guimain;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.BasicStroke;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.Icon;
import customer.Customer;
import manager.BookingManager;
import movie.Movie;
import showtime.Showtime;
import guibooking.BookingPanel;
import guirecords.RecordsPanel;

public class CinemaFrame extends JFrame {
    private final ArrayList<Movie> movies;
    private final ArrayList<Showtime> showtimes;
    private final BookingManager manager;
    private final ArrayList<Customer> customers = new ArrayList<Customer>();
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, javax.swing.JButton> navigation = new LinkedHashMap<String, javax.swing.JButton>();
    private int nextCustomerId = 1;
    private BookingPanel bookingPanel;
    private RecordsPanel bookingsPanel;
    private RecordsPanel salesPanel;

    public CinemaFrame(ArrayList<Movie> movies, ArrayList<Showtime> showtimes, BookingManager manager) {
        super("CINEMA. | Ticket Booking System");
        this.movies = movies;
        this.showtimes = showtimes;
        this.manager = manager;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1280, 780));
        setSize(1423, 858);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout());
        add(createSidebar(), BorderLayout.WEST);
        content.setBackground(Theme.BACKGROUND);
        bookingPanel = new BookingPanel(movies, showtimes, manager, this, this::refreshPages);
        bookingsPanel = new RecordsPanel(manager, false, this::refreshPages);
        salesPanel = new RecordsPanel(manager, true, this::refreshPages);
        content.add(createMoviesPage(), "Movies");
        content.add(bookingPanel, "Book Ticket");
        content.add(bookingsPanel, "Bookings");
        content.add(salesPanel, "Sales Report");
        add(content, BorderLayout.CENTER);
        cards.show(content, "Book Ticket");
        Theme.setActive(navigation.get("Book Ticket"), true);
    }

    private JPanel createSidebar() {
        JPanel side = new JPanel(new BorderLayout());
        side.setPreferredSize(new Dimension(252, 0));
        side.setBackground(Theme.SIDEBAR);
        side.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER));
        JPanel brand = new JPanel(new BorderLayout());
        brand.setOpaque(false);
        brand.setBorder(BorderFactory.createEmptyBorder(28, 22, 25, 15));
        JLabel logo = Theme.label(" CINEMA.", 23, true, Theme.TEXT);
        logo.setIcon(new ClapperIcon());
        brand.add(logo, BorderLayout.NORTH);
        brand.add(Theme.label("     Ticket Booking System", 12, false, Theme.MUTED), BorderLayout.SOUTH);
        side.add(brand, BorderLayout.NORTH);
        JPanel nav = new JPanel();
        nav.setLayout(new javax.swing.BoxLayout(nav, javax.swing.BoxLayout.Y_AXIS));
        nav.setOpaque(false);
        nav.setBorder(BorderFactory.createEmptyBorder(44, 8, 10, 8));
        addNav(nav, "Movies");
        nav.add(javax.swing.Box.createVerticalStrut(12));
        addNav(nav, "Book Ticket");
        nav.add(javax.swing.Box.createVerticalStrut(12));
        addNav(nav, "Bookings");
        nav.add(javax.swing.Box.createVerticalStrut(12));
        addNav(nav, "Sales Report");
        side.add(nav, BorderLayout.CENTER);
        nav.add(javax.swing.Box.createVerticalGlue());
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 16, 14, 10));
        footer.add(Theme.label("PAYMENT IS SIMULATED", 10, true, Theme.MUTED));
        side.add(footer, BorderLayout.SOUTH);
        return side;
    }

    private void addNav(JPanel nav, String name) {
        javax.swing.JButton button = Theme.button(name, false);
        button.setIcon(new NavigationIcon(name));
        button.setIconTextGap(14);
        button.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 18));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setPreferredSize(new Dimension(236, 58));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        button.setAlignmentX(LEFT_ALIGNMENT);
        button.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 10));
        button.addActionListener(event -> {
            cards.show(content, name);
            for (Map.Entry<String, javax.swing.JButton> item : navigation.entrySet())
                Theme.setActive(item.getValue(), item.getKey().equals(name));
            refreshPages();
        });
        navigation.put(name, button);
        nav.add(button);
    }

    private JPanel createMoviesPage() {
        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setBackground(Theme.BACKGROUND);
        page.setBorder(BorderFactory.createEmptyBorder(28, 30, 28, 30));
        JPanel heading = new JPanel(new BorderLayout(0, 5));
        heading.setOpaque(false);
        heading.add(Theme.label("Movies", 30, true, Theme.TEXT), BorderLayout.NORTH);
        heading.add(Theme.label("Choose a film and see its available sessions.", 15, false, Theme.MUTED), BorderLayout.CENTER);
        page.add(heading, BorderLayout.NORTH);
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setBackground(Theme.BACKGROUND);
        int movieIndex = 0;
        for (Movie movie : movies) {
            JPanel item = Theme.card();
            item.setLayout(new BorderLayout(18, 0));
            item.setPreferredSize(new Dimension(520, 220));
            item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
            JPanel poster = new MoviePosterTile(movie.getTitle());
            poster.setPreferredSize(new Dimension(164, 164));
            item.add(poster, BorderLayout.WEST);
            JPanel details = new JPanel();
            details.setOpaque(false);
            details.setLayout(new javax.swing.BoxLayout(details, javax.swing.BoxLayout.Y_AXIS));
            details.add(Theme.label(movie.getTitle(), 21, true, Theme.TEXT));
            details.add(infoLine(movie.getGenre() + "  ·  " + movie.getDuration() + " min"));
            details.add(infoLine("Days: Every day"));
            details.add(infoLine("Showtimes: " + movieShowtimes(movie)));
            details.add(infoLine("Regular 150.00 TL  ·  Student 100.00 TL  ·  VIP 250.00 TL"));
            javax.swing.JButton book = Theme.button("Book a ticket", true);
            book.setPreferredSize(new Dimension(132, 36));
            book.setMinimumSize(new Dimension(132, 36));
            book.setMaximumSize(new Dimension(132, 36));
            book.addActionListener(event -> {
                bookingPanel.selectMovie(movie);
                cards.show(content, "Book Ticket");
            });
            item.add(details, BorderLayout.CENTER);
            JPanel action = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            action.setOpaque(false);
            action.add(book);
            item.add(action, BorderLayout.SOUTH);

            GridBagConstraints constraints = new GridBagConstraints();
            constraints.gridx = movieIndex % 2;
            constraints.gridy = movieIndex / 2;
            constraints.weightx = 1;
            constraints.weighty = 0;
            constraints.fill = GridBagConstraints.HORIZONTAL;
            constraints.anchor = GridBagConstraints.NORTH;
            constraints.insets = new java.awt.Insets(0, constraints.gridx == 0 ? 0 : 7, 14,
                    constraints.gridx == 0 ? 7 : 0);
            grid.add(item, constraints);
            movieIndex++;
        }
        GridBagConstraints filler = new GridBagConstraints();
        filler.gridx = 0; filler.gridy = (movies.size() + 1) / 2;
        filler.weighty = 1; filler.gridwidth = 2; filler.fill = GridBagConstraints.VERTICAL;
        JPanel emptySpace = new JPanel();
        emptySpace.setOpaque(false);
        grid.add(emptySpace, filler);
        JScrollPane scroll = new JScrollPane(grid);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.BACKGROUND);
        page.add(scroll, BorderLayout.CENTER);
        return page;
    }

    private JLabel infoLine(String text) {
        JLabel label = Theme.label(text, 13, false, Theme.MUTED);
        label.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));
        return label;
    }

    private String movieShowtimes(Movie movie) {
        StringBuilder times = new StringBuilder();
        for (Showtime showtime : showtimes) {
            if (showtime.getMovie().getMovieId() == movie.getMovieId()) {
                if (times.length() > 0) times.append("  ·  ");
                times.append(showtime.getTime());
            }
        }
        return times.toString();
    }

    private static class MoviePosterTile extends JPanel {
        private final String title;
        MoviePosterTile(String title) { this.title = title; setOpaque(false); }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g.setColor(new Color(52, 53, 57));
            g.fillRoundRect(0, 0, w, h, 20, 20);
            g.setColor(new Color(82, 83, 87));
            g.setStroke(new BasicStroke(2f));
            g.drawArc(w / 5, h / 7, w * 3 / 5, h * 3 / 5, 195, 150);
            g.drawLine(w / 6, h * 3 / 4, w * 5 / 6, h * 3 / 4);
            g.setColor(Theme.TEXT);
            g.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 11));
            String text = title.toUpperCase();
            java.awt.FontMetrics metrics = g.getFontMetrics();
            while (metrics.stringWidth(text) > w - 18 && text.length() > 4) {
                text = text.substring(0, text.length() - 1);
                metrics = g.getFontMetrics();
            }
            if (!text.equals(title.toUpperCase())) text = text.substring(0, Math.max(1, text.length() - 1)) + "…";
            g.drawString(text, (w - metrics.stringWidth(text)) / 2, h - 16);
            g.dispose();
        }
    }

    public Customer findOrCreateCustomer(String name, String email) {
        for (Customer customer : customers) {
            if (customer.getEmail().equalsIgnoreCase(email)) return customer;
        }
        Customer customer = new Customer(nextCustomerId++, name, email);
        customers.add(customer);
        return customer;
    }

    public void refreshPages() {
        if (bookingPanel != null) bookingPanel.refreshSeats();
        if (bookingsPanel != null) bookingsPanel.refresh();
        if (salesPanel != null) salesPanel.refresh();
    }

    private static class NavigationIcon implements Icon {
        private final String name;
        NavigationIcon(String name) { this.name = name; }
        public int getIconWidth() { return 22; }
        public int getIconHeight() { return 22; }
        public void paintIcon(java.awt.Component c, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.translate(x, y);
            g.setColor(Theme.TEXT);
            g.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (name.equals("Movies")) {
                g.drawLine(3, 10, 11, 3); g.drawLine(11, 3, 19, 10); g.drawRect(5, 10, 12, 10);
                g.drawLine(10, 13, 10, 20); g.drawLine(10, 13, 14, 13); g.drawLine(14, 13, 14, 20);
            } else if (name.equals("Book Ticket")) {
                g.drawRoundRect(3, 6, 16, 11, 3, 3); g.drawLine(8, 6, 8, 17);
                g.drawLine(5, 11, 6, 10); g.drawLine(15, 13, 16, 12);
            } else if (name.equals("Bookings")) {
                g.drawRoundRect(3, 4, 16, 16, 2, 2); g.drawLine(3, 8, 19, 8);
                g.drawLine(7, 2, 7, 6); g.drawLine(15, 2, 15, 6);
                g.drawLine(7, 12, 7, 12); g.drawLine(11, 12, 11, 12); g.drawLine(15, 12, 15, 12);
            } else {
                g.drawLine(3, 20, 3, 3); g.drawLine(3, 20, 20, 20);
                g.drawRect(6, 12, 3, 7); g.drawRect(11, 8, 3, 11); g.drawRect(16, 4, 3, 15);
            }
            g.dispose();
        }
    }

    private static class ClapperIcon implements Icon {
        public int getIconWidth() { return 42; }
        public int getIconHeight() { return 38; }
        public void paintIcon(java.awt.Component c, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.translate(x, y); g.setColor(Theme.TEXT);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.fillRoundRect(2, 14, 36, 22, 3, 3);
            g.fillPolygon(new int[]{2, 34, 38, 6}, new int[]{9, 2, 8, 15}, 4);
            g.setColor(Theme.SIDEBAR); g.setStroke(new BasicStroke(2f));
            g.drawLine(11, 8, 15, 13); g.drawLine(23, 5, 27, 10);
            g.dispose();
        }
    }
}
