package guibooking;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicToggleButtonUI;
import javax.swing.plaf.basic.BasicRadioButtonUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import booking.Booking;
import customer.Customer;
import discount.Discount;
import guimain.CinemaFrame;
import guimain.Theme;
import manager.BookingManager;
import movie.Movie;
import receipt.Receipt;
import seat.Seat;
import showtime.Showtime;

public class BookingPanel extends JPanel {
    private final ArrayList<Movie> movies;
    private final ArrayList<Showtime> allShowtimes;
    private final BookingManager manager;
    private final CinemaFrame frame;
    private final Runnable onChange;
    private Movie selectedMovie;
    private final JLabel movieSelectionLabel = Theme.label("Select a movie", 16, false, Theme.TEXT);
    private final JComboBox<Showtime> showtimeBox = new JComboBox<Showtime>();
    private final RoundedControlPanel showtimeButtons = new RoundedControlPanel(
            new Color(24, 24, 24), new Color(24, 24, 24), 14);
    private final JTextField nameField = Theme.field("Customer name");
    private final JTextField emailField = Theme.field("Email address");
    private final JTextField codeField = Theme.field("Optional discount code");
    private final JLabel selectedSeatLabel = Theme.label("Select a seat", 13, false, Theme.MUTED);
    private final JLabel discountLabel = Theme.label("", 12, false, Theme.MUTED);
    private final JLabel totalLabel = Theme.label("150,00 TL", 26, true, Theme.TEXT);
    private final JLabel movieTitleLabel = Theme.label("Select a movie", 28, true, Theme.TEXT);
    private final JLabel movieInfoLabel = Theme.label("Movie information", 18, false, Theme.MUTED);
    private final JLabel movieSessionLabel = Theme.label("Hall 1  ·  12:00", 18, false, Theme.MUTED);
    private final JLabel summaryMovie = Theme.label("—", 16, false, Theme.TEXT);
    private final JLabel summaryTime = Theme.label("—", 16, false, Theme.TEXT);
    private final JLabel summarySeat = Theme.label("—", 16, false, Theme.TEXT);
    private final JLabel summaryType = Theme.label("Regular", 16, false, Theme.TEXT);
    private final JLabel summaryHall = Theme.label("—", 16, false, Theme.TEXT);
    private final JLabel originalPriceLabel = Theme.label("150,00 TL", 16, false, Theme.TEXT);
    private final JLabel discountAmountLabel = Theme.label("- 0,00 TL", 16, false, Theme.TEXT);
    private final JRadioButton regular = ticketOption("Regular", "150 TL", true);
    private final JRadioButton student = ticketOption("Student", "100 TL", false);
    private final JRadioButton vip = ticketOption("VIP", "250 TL", false);
    private final JRadioButton cash = paymentOption("Cash", true);
    private final JRadioButton card = paymentOption("Credit Card", false);
    private final ButtonGroup ticketGroup = new ButtonGroup();
    private final ButtonGroup paymentGroup = new ButtonGroup();
    private final JPanel seatsPanel = new JPanel(new GridLayout(4, 1, 0, 8));
    private JPanel ticketCardPanel = new JPanel();
    private JPanel regularCard;
    private JPanel studentCard;
    private JPanel vipCard;
    private final JLabel statusLabel = Theme.label("", 13, false, Theme.MUTED);
    private final Set<Integer> selectedSeats = new LinkedHashSet<Integer>();
    private double discountRate = 0.0;

    public BookingPanel(ArrayList<Movie> movies, ArrayList<Showtime> showtimes,
                        BookingManager manager, CinemaFrame frame, Runnable onChange) {
        this.movies = movies;
        this.allShowtimes = showtimes;
        this.manager = manager;
        this.frame = frame;
        this.onChange = onChange;
        if (!movies.isEmpty()) selectedMovie = movies.get(0);
        movieSelectionLabel.setText(selectedMovie == null ? "Select a movie" : selectedMovie.getTitle());
        showtimeButtons.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 0));
        setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout(26, 0));
        setBorder(BorderFactory.createEmptyBorder(25, 19, 14, 26));
        add(createBookingContent(), BorderLayout.CENTER);
        JPanel summaryWrap = new JPanel(new BorderLayout());
        summaryWrap.setOpaque(false);
        summaryWrap.add(createSummary(), BorderLayout.NORTH);
        summaryWrap.setPreferredSize(new Dimension(424, 0));
        summaryWrap.setBorder(BorderFactory.createEmptyBorder(67, 0, 0, 0));
        add(summaryWrap, BorderLayout.EAST);
        showtimeBox.addActionListener(event -> { selectedSeats.clear(); refreshSeats(); });
        ticketGroup.add(regular); ticketGroup.add(student); ticketGroup.add(vip);
        paymentGroup.add(cash); paymentGroup.add(card);
        regular.addActionListener(event -> { updatePrice(); updateTicketCards(); });
        student.addActionListener(event -> { updatePrice(); updateTicketCards(); });
        vip.addActionListener(event -> { updatePrice(); updateTicketCards(); });
        updateShowtimes();
        updateTicketCards();
    }

    private JPanel createBookingContent() {
        JPanel page = new JPanel(new BorderLayout());
        page.setOpaque(false);
        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new javax.swing.BoxLayout(content, javax.swing.BoxLayout.Y_AXIS));
        content.add(movieCard());
        content.add(gap(14));
        content.add(selectionRow());
        content.add(gap(14));
        content.add(seatCard());
        content.add(gap(18));
        content.add(ticketCard());
        content.add(gap(12));
        content.add(customerOptionsCard());
        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scroll.getViewport().setBackground(Theme.BACKGROUND);
        scroll.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 0));
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(8, 100));
        scroll.getVerticalScrollBar().setBackground(Theme.BACKGROUND);
        scroll.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                thumbColor = new Color(92, 92, 95);
                trackColor = Theme.BACKGROUND;
            }
            @Override protected JButton createDecreaseButton(int orientation) { return scrollArrow(); }
            @Override protected JButton createIncreaseButton(int orientation) { return scrollArrow(); }
            private JButton scrollArrow() {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                button.setMinimumSize(new Dimension(0, 0));
                button.setMaximumSize(new Dimension(0, 0));
                return button;
            }
        });
        page.add(scroll, BorderLayout.CENTER);
        return page;
    }

    private JPanel movieCard() {
        JPanel panel = Theme.card();
        panel.setLayout(new BorderLayout(16, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        JPanel poster = new MoviePoster();
        poster.setPreferredSize(new Dimension(110, 122));
        panel.add(poster, BorderLayout.WEST);
        JPanel details = new JPanel(new BorderLayout(0, 8));
        details.setOpaque(false);
        details.add(movieTitleLabel, BorderLayout.NORTH);
        details.add(movieInfoLabel, BorderLayout.CENTER);
        details.add(movieSessionLabel, BorderLayout.SOUTH);
        panel.add(details, BorderLayout.CENTER);
        panel.add(Theme.label("▾", 18, true, Theme.TEXT), BorderLayout.EAST);
        return panel;
    }

    private JPanel selectionRow() {
        JPanel panel = new JPanel(new BorderLayout(14, 0));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        JPanel moviePanel = movieSelector();
        moviePanel.setPreferredSize(new Dimension(296, 68));
        panel.add(moviePanel, BorderLayout.WEST);
        JPanel showPanel = new JPanel(new BorderLayout(0, 5));
        showPanel.setOpaque(false);
        showPanel.add(Theme.label("Showtime", 15, true, Theme.TEXT), BorderLayout.NORTH);
        showtimeButtons.setFill(new Color(24, 24, 24));
        showtimeButtons.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
        showPanel.add(showtimeButtons, BorderLayout.CENTER);
        panel.add(showPanel);
        return panel;
    }

    private JPanel movieSelector() {
        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.setOpaque(false);
        panel.add(Theme.label("Movie", 13, true, Theme.TEXT), BorderLayout.NORTH);
        RoundedControlPanel control = new RoundedControlPanel(Theme.SOFT, Theme.BORDER, 16);
        control.setPreferredSize(new Dimension(296, 44));
        control.setLayout(new BorderLayout());
        control.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        JPanel value = new JPanel(new BorderLayout());
        value.setOpaque(false);
        value.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        value.add(movieSelectionLabel, BorderLayout.CENTER);
        JLabel arrow = Theme.label("▾", 18, true, Theme.TEXT);
        value.add(arrow, BorderLayout.EAST);
        java.awt.event.MouseAdapter openList = new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent event) { showMovieOptions(control); }
        };
        control.addMouseListener(openList);
        value.addMouseListener(openList);
        movieSelectionLabel.addMouseListener(openList);
        arrow.addMouseListener(openList);
        control.add(value, BorderLayout.CENTER);
        panel.add(control, BorderLayout.CENTER);
        return panel;
    }

    private void showMovieOptions(java.awt.Component anchor) {
        javax.swing.JPopupMenu popup = new RoundedPopupMenu();
        int rowHeight = 54;
        for (Movie movie : movies) {
            javax.swing.JMenuItem item = new MovieMenuItem(movie.getTitle());
            item.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 16));
            item.setForeground(Theme.TEXT);
            item.setPreferredSize(new Dimension(Math.max(80, anchor.getWidth() - 16), rowHeight));
            item.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
            item.addActionListener(event -> selectMovie(movie));
            popup.add(item);
        }
        popup.setPopupSize(anchor.getWidth(), rowHeight * movies.size() + 16);
        popup.show(anchor, 0, anchor.getHeight() + 4);
    }

    private JPanel seatCard() {
        JPanel outer = Theme.card();
        outer.setLayout(new BorderLayout(0, 8));
        outer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 306));
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(Theme.label("Select your seat", 22, true, Theme.TEXT), BorderLayout.WEST);
        outer.add(top, BorderLayout.NORTH);
        JPanel center = new JPanel(new BorderLayout(14, 0));
        center.setOpaque(false);
        JPanel seating = new JPanel(new BorderLayout(0, 8));
        seating.setOpaque(false);
        seating.add(new ScreenIndicator(), BorderLayout.NORTH);
        seatsPanel.setOpaque(false);
        seating.add(seatsPanel, BorderLayout.CENTER);
        center.add(seating, BorderLayout.CENTER);
        JPanel legend = new JPanel(new GridLayout(3, 1, 0, 8));
        legend.setOpaque(false);
        legend.add(legendItem("Available", 0));
        legend.add(legendItem("Selected", 1));
        legend.add(legendItem("Reserved", 2));
        legend.setPreferredSize(new Dimension(140, 100));
        JPanel legendWrap = new JPanel(new java.awt.GridBagLayout());
        legendWrap.setOpaque(false);
        java.awt.GridBagConstraints legendPosition = new java.awt.GridBagConstraints();
        legendPosition.insets = new Insets(56, 0, 0, 0);
        legendWrap.add(legend, legendPosition);
        center.add(legendWrap, BorderLayout.EAST);
        outer.add(center, BorderLayout.CENTER);
        return outer;
    }

    private JPanel ticketCard() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        panel.add(Theme.label("Ticket Type", 18, true, Theme.TEXT), BorderLayout.NORTH);
        JPanel options = new JPanel(new GridLayout(1, 3, 10, 0));
        options.setOpaque(false);
        options.setPreferredSize(new Dimension(450, 72));
        regularCard = ticketCardOption(regular);
        studentCard = ticketCardOption(student);
        vipCard = ticketCardOption(vip);
        options.add(regularCard);
        options.add(studentCard);
        options.add(vipCard);
        ticketCardPanel = options;
        panel.add(options, BorderLayout.WEST);
        return panel;
    }

    private JPanel ticketCardOption(JRadioButton option) {
        JPanel panel = new TicketOptionPanel(option.isSelected());
        panel.setLayout(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(6, 5, 6, 5));
        option.setOpaque(false);
        option.setForeground(Theme.TEXT);
        option.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14));
        option.setPreferredSize(new Dimension(0, 72));
        panel.add(option, BorderLayout.CENTER);
        return panel;
    }

    private JPanel customerOptionsCard() {
        JPanel panel = Theme.card();
        panel.setLayout(new BorderLayout(8, 8));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        JPanel sections = new JPanel(new BorderLayout(18, 0));
        sections.setOpaque(false);
        JPanel discount = new JPanel(new BorderLayout(5, 10));
        discount.setOpaque(false);
        discount.setPreferredSize(new Dimension(420, 78));
        discount.add(Theme.label("Discount Code (Optional)", 16, true, Theme.TEXT), BorderLayout.NORTH);
        JPanel codeRow = new JPanel(new BorderLayout(5, 0));
        codeRow.setOpaque(false);
        codeRow.setPreferredSize(new Dimension(312, 38));
        JPanel codeHolder = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        codeHolder.setOpaque(false);
        codeRow.add(codeField, BorderLayout.CENTER);
        codeField.setPreferredSize(new Dimension(0, 38));
        javax.swing.JButton apply = Theme.button("Apply", false);
        apply.setPreferredSize(new Dimension(72, 38));
        apply.setBorder(BorderFactory.createEmptyBorder(8, 6, 8, 6));
        apply.addActionListener(event -> applyDiscount());
        codeRow.add(apply, BorderLayout.EAST);
        codeHolder.add(codeRow);
        discount.add(codeHolder, BorderLayout.CENTER);
        discount.add(discountLabel, BorderLayout.SOUTH);
        sections.add(discount, BorderLayout.WEST);
        JPanel payment = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        payment.setOpaque(false);
        cash.setForeground(Theme.TEXT); card.setForeground(Theme.TEXT);
        cash.setOpaque(false); card.setOpaque(false);
        payment.add(cash); payment.add(card);
        JPanel paymentSection = new JPanel(new BorderLayout(0, 5));
        paymentSection.setOpaque(false);
        paymentSection.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(0, 12, 0, 0)));
        paymentSection.add(Theme.label("Payment Method", 16, true, Theme.TEXT), BorderLayout.NORTH);
        paymentSection.add(payment, BorderLayout.CENTER);
        paymentSection.add(Theme.label("Payment is simulated.", 11, false, Theme.MUTED), BorderLayout.SOUTH);
        sections.add(paymentSection, BorderLayout.CENTER);
        panel.add(sections, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createSummary() {
        JPanel panel = Theme.card();
        panel.setPreferredSize(new Dimension(424, 610));
        panel.setMinimumSize(new Dimension(390, 610));
        panel.setLayout(new BorderLayout(0, 14));
        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new javax.swing.BoxLayout(body, javax.swing.BoxLayout.Y_AXIS));
        JLabel summaryTitle = Theme.label("Booking Summary", 22, true, Theme.TEXT);
        summaryTitle.setAlignmentX(LEFT_ALIGNMENT);
        body.add(summaryTitle);
        body.add(divider());
        body.add(gap(6));
        body.add(summaryRow("Movie", summaryMovie));
        body.add(summaryRow("Showtime", summaryTime));
        body.add(summaryRow("Cinema Hall", summaryHall));
        body.add(summaryRow("Seat", summarySeat));
        body.add(summaryRow("Ticket Type", summaryType));
        body.add(gap(8));
        body.add(divider());
        body.add(gap(8));
        body.add(summaryRow("Original Price", originalPriceLabel));
        body.add(summaryRow("Discount", discountAmountLabel));
        JPanel total = new TotalAmountPanel();
        total.setLayout(new BorderLayout(8, 0));
        total.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        total.add(Theme.label("Total Amount", 18, true, Theme.TEXT), BorderLayout.WEST);
        total.add(totalLabel, BorderLayout.EAST);
        total.setAlignmentX(LEFT_ALIGNMENT);
        total.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
        body.add(total);
        statusLabel.setAlignmentX(LEFT_ALIGNMENT);
        body.add(statusLabel);
        body.add(gap(14));
        panel.add(body, BorderLayout.CENTER);
        javax.swing.JButton confirm = Theme.button("Confirm Booking   →", true);
        confirm.setPreferredSize(new Dimension(392, 64));
        confirm.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 18));
        confirm.addActionListener(event -> confirmBooking());
        panel.add(confirm, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel summaryRow(String name, JLabel value) {
        JPanel row = new JPanel(new BorderLayout(7, 0));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(14, 0, 14, 0)));
        JPanel key = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 0));
        key.setOpaque(false);
        if (name.equals("Movie") || name.equals("Showtime") || name.equals("Cinema Hall")
                || name.equals("Seat") || name.equals("Ticket Type")) key.add(new SummaryGlyph(name));
        key.add(Theme.label(name, 15, false, Theme.MUTED));
        row.add(key, BorderLayout.WEST);
        row.add(value, BorderLayout.EAST);
        return row;
    }

    private JPanel legendItem(String text, int state) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        item.setOpaque(false);
        item.add(new LegendSwatch(state));
        item.add(Theme.label(text, 14, false, Theme.TEXT));
        return item;
    }

    private JPanel divider() {
        JPanel line = new JPanel();
        line.setOpaque(true);
        line.setBackground(Theme.BORDER);
        line.setPreferredSize(new Dimension(1, 1));
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        line.setAlignmentX(LEFT_ALIGNMENT);
        return line;
    }

    private static class RoundedControlPanel extends JPanel {
        private Color fill;
        private final Color stroke;
        private final int radius;
        RoundedControlPanel(Color fill, Color stroke, int radius) {
            this.fill = fill;
            this.stroke = stroke;
            this.radius = radius;
            setOpaque(false);
        }
        void setFill(Color fill) { this.fill = fill; repaint(); }
        @Override protected void paintComponent(java.awt.Graphics graphics) {
            java.awt.Graphics2D g = (java.awt.Graphics2D) graphics.create();
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(fill);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g.setColor(stroke);
            g.setStroke(new java.awt.BasicStroke(1f));
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static class RoundedPopupMenu extends javax.swing.JPopupMenu {
        RoundedPopupMenu() {
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        }
        @Override protected void paintComponent(java.awt.Graphics graphics) {
            java.awt.Graphics2D g = (java.awt.Graphics2D) graphics.create();
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Theme.CARD);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g.setColor(Theme.BORDER);
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static class MovieMenuItem extends javax.swing.JMenuItem {
        MovieMenuItem(String title) {
            super(title);
            setOpaque(false);
            setUI(new javax.swing.plaf.basic.BasicMenuItemUI());
        }
        @Override protected void paintComponent(java.awt.Graphics graphics) {
            java.awt.Graphics2D g = (java.awt.Graphics2D) graphics.create();
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            if (getModel().isArmed() || getModel().isSelected()) {
                g.setColor(new Color(70, 70, 72));
                g.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 14, 14);
            }
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static class TicketOptionPanel extends JPanel {
        private boolean selected;
        TicketOptionPanel(boolean selected) { this.selected = selected; setOpaque(false); }
        void setSelected(boolean selected) { this.selected = selected; repaint(); }
        @Override protected void paintComponent(java.awt.Graphics graphics) {
            java.awt.Graphics2D g = (java.awt.Graphics2D) graphics.create();
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Theme.CARD);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
            g.setColor(selected ? Theme.TEXT : Theme.BORDER);
            g.setStroke(new java.awt.BasicStroke(selected ? 2f : 1.2f));
            g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 20, 20);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static class LegendSwatch extends JPanel {
        private final int state;
        LegendSwatch(int state) { this.state = state; setOpaque(false); setPreferredSize(new Dimension(24, 24)); }
        @Override protected void paintComponent(java.awt.Graphics graphics) {
            java.awt.Graphics2D g = (java.awt.Graphics2D) graphics.create();
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(state == 1 ? Theme.TEXT : state == 2 ? Theme.BACKGROUND : new Color(58, 58, 60));
            g.fillRoundRect(0, 0, 23, 23, 10, 10);
            g.setColor(state == 1 ? Theme.TEXT : Theme.BORDER);
            g.drawRoundRect(0, 0, 23, 23, 10, 10);
            if (state == 2) {
                g.setColor(Theme.TEXT);
                g.drawLine(7, 7, 17, 17); g.drawLine(17, 7, 7, 17);
            }
            g.dispose();
        }
    }

    private static class SummaryGlyph extends JPanel {
        private final String name;
        SummaryGlyph(String name) { this.name = name; setOpaque(false); setPreferredSize(new Dimension(18, 18)); }
        @Override protected void paintComponent(java.awt.Graphics graphics) {
            java.awt.Graphics2D g = (java.awt.Graphics2D) graphics.create();
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Theme.TEXT); g.setStroke(new java.awt.BasicStroke(1.4f));
            if (name.equals("Movie")) {
                g.drawRect(2, 5, 14, 11); g.drawLine(2, 8, 16, 8);
                g.drawLine(4, 2, 7, 5); g.drawLine(9, 2, 12, 5); g.drawLine(14, 2, 17, 5);
            } else if (name.equals("Showtime")) {
                g.drawOval(2, 2, 14, 14); g.drawLine(9, 5, 9, 9); g.drawLine(9, 9, 13, 11);
            } else if (name.equals("Cinema Hall")) {
                g.drawRoundRect(2, 3, 14, 12, 2, 2); g.drawLine(4, 16, 14, 16);
            } else if (name.equals("Seat")) {
                g.drawRoundRect(4, 3, 10, 7, 3, 3); g.drawRoundRect(3, 9, 12, 6, 2, 2);
                g.drawLine(4, 14, 4, 17); g.drawLine(14, 14, 14, 17);
            } else {
                g.drawRoundRect(2, 5, 14, 9, 2, 2); g.drawLine(5, 5, 8, 2); g.drawLine(8, 2, 11, 5);
                g.drawLine(5, 14, 8, 17); g.drawLine(8, 17, 11, 14);
            }
            g.dispose();
        }
    }

    private static class TotalAmountPanel extends JPanel {
        TotalAmountPanel() { setOpaque(false); }
        @Override protected void paintComponent(java.awt.Graphics graphics) {
            java.awt.Graphics2D g = (java.awt.Graphics2D) graphics.create();
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(67, 67, 69));
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    public void selectMovie(Movie movie) {
        if (movie == null) return;
        selectedMovie = movie;
        movieSelectionLabel.setText(movie.getTitle());
        updateShowtimes();
    }

    private void updateShowtimes() {
        Movie selected = selectedMovie;
        selectedSeats.clear();
        showtimeButtons.removeAll();
        if (selected != null) {
            movieTitleLabel.setText(selected.getTitle());
            movieInfoLabel.setText(selected.getGenre() + "  ·  " + selected.getDuration() + " min");
            repaint();
        }
        showtimeBox.removeAllItems();
        for (Showtime showtime : allShowtimes) {
            if (selected != null && showtime.getMovie().getMovieId() == selected.getMovieId()) {
                showtimeBox.addItem(showtime);
                javax.swing.JButton button = Theme.button(showtime.getTime(), false);
                button.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 16));
                button.setPreferredSize(new Dimension(76, 44));
                button.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
                button.addActionListener(event -> showtimeBox.setSelectedItem(showtime));
                showtimeButtons.add(button);
            }
        }
        updateShowtimeButtons();
        showtimeButtons.revalidate(); showtimeButtons.repaint();
        refreshSeats();
        updatePrice();
    }

    public void refreshSeats() {
        seatsPanel.removeAll();
        Showtime showtime = (Showtime) showtimeBox.getSelectedItem();
        if (showtime == null) { seatsPanel.revalidate(); seatsPanel.repaint(); return; }
        selectedSeats.removeIf(number -> showtime.findSeat(number) == null || showtime.findSeat(number).isReserved());
        for (int row = 0; row < 4; row++) {
            JPanel seatRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
            seatRow.setOpaque(false);
            JLabel rowLabel = Theme.label(String.valueOf((char) ('A' + row)), 16, true, Theme.TEXT);
            rowLabel.setHorizontalAlignment(SwingConstants.CENTER);
            rowLabel.setPreferredSize(new Dimension(28, 38));
            seatRow.add(rowLabel);
            for (int column = 1; column <= 5; column++) {
            int number = row * 5 + column;
            final int seatNumber = number;
            Seat seat = showtime.findSeat(number);
            if (seat == null) continue;
            boolean selected = selectedSeats.contains(number);
            String seatLabel = seat.isReserved() ? "×" : "...";
            SeatButton button = new SeatButton(seatLabel,
                    seat.isReserved(), selected);
            button.setToolTipText("Seat " + String.format(Locale.US, "%02d", number));
            button.setPreferredSize(new Dimension(60, 38));
            button.setMinimumSize(new Dimension(60, 38));
            button.setEnabled(!seat.isReserved());
            button.addActionListener(event -> {
                if (selectedSeats.contains(seatNumber)) selectedSeats.remove(seatNumber);
                else selectedSeats.add(seatNumber);
                refreshSeats();
            });
            seatRow.add(button);
            }
            seatsPanel.add(seatRow);
        }
        selectedSeatLabel.setText(selectedSeats.isEmpty() ? "Select a seat" : selectedSeats.size() + " seat(s) selected");
        summaryMovie.setText(showtime.getMovie().getTitle());
        summaryTime.setText(showtime.getTime());
        summaryHall.setText(showtime.getCinemaHall().getHallName());
        movieSessionLabel.setText(showtime.getCinemaHall().getHallName() + "  ·  " + showtime.getTime());
        summarySeat.setText(selectedSeats.isEmpty() ? "—" : selectedSeats.toString().replace("[", "").replace("]", ""));
        seatsPanel.revalidate(); seatsPanel.repaint();
        updatePrice();
        updateShowtimeButtons();
    }

    private void applyDiscount() {
        String code = codeField.getText().trim();
        if (code.isEmpty()) { discountRate = 0; discountLabel.setText(""); updatePrice(); return; }
        if (Discount.PROMO_CODE.equalsIgnoreCase(code)) {
            discountRate = 0.10;
            discountLabel.setText("10% discount applied");
            discountLabel.setForeground(new Color(220, 220, 220));
        } else {
            discountRate = 0;
            discountLabel.setText("Code not recognized; full price applies.");
            discountLabel.setForeground(Theme.MUTED);
        }
        updatePrice();
    }

    private void updatePrice() {
        double price = selectedTicketPrice();
        double original = price * Math.max(1, selectedSeats.size());
        double discount = original * discountRate;
        Locale priceLocale = Locale.forLanguageTag("tr-TR");
        originalPriceLabel.setText(String.format(priceLocale, "%.2f TL", original));
        discountAmountLabel.setText(String.format(priceLocale, "- %.2f TL", discount));
        totalLabel.setText(String.format(priceLocale, "%.2f TL", original - discount));
        summaryType.setText(selectedTicketType());
    }

    private void updateShowtimeButtons() {
        Showtime selected = (Showtime) showtimeBox.getSelectedItem();
        for (int i = 0; i < showtimeButtons.getComponentCount(); i++) {
            javax.swing.JButton button = (javax.swing.JButton) showtimeButtons.getComponent(i);
            boolean active = selected != null && button.getText().equals(selected.getTime());
            button.putClientProperty("cinema.lightActive", active);
            button.setForeground(active ? Theme.BACKGROUND : Theme.TEXT);
            button.repaint();
            button.setFont(new java.awt.Font("SansSerif", active ? java.awt.Font.BOLD : java.awt.Font.PLAIN, 16));
        }
    }

    private void updateTicketCards() {
        setTicketCardBorder(regularCard, regular.isSelected());
        setTicketCardBorder(studentCard, student.isSelected());
        setTicketCardBorder(vipCard, vip.isSelected());
        ticketCardPanel.repaint();
    }

    private void setTicketCardBorder(JPanel panel, boolean selected) {
        if (panel == null) return;
        if (panel instanceof TicketOptionPanel) {
            ((TicketOptionPanel) panel).setSelected(selected);
        }
    }

    private double selectedTicketPrice() {
        if (student.isSelected()) return 100.0;
        if (vip.isSelected()) return 250.0;
        return 150.0;
    }

    private String selectedTicketType() {
        if (student.isSelected()) return "Student";
        if (vip.isSelected()) return "VIP";
        return "Regular";
    }

    private void confirmBooking() {
        if (nameField.getText().trim().isEmpty() || emailField.getText().trim().isEmpty()) {
            JPanel customerForm = new JPanel(new GridLayout(2, 2, 8, 8));
            customerForm.add(new JLabel("Customer name")); customerForm.add(nameField);
            customerForm.add(new JLabel("Email address")); customerForm.add(emailField);
            int answer = javax.swing.JOptionPane.showConfirmDialog(this, customerForm,
                    "Customer Information", javax.swing.JOptionPane.OK_CANCEL_OPTION,
                    javax.swing.JOptionPane.PLAIN_MESSAGE);
            if (answer != javax.swing.JOptionPane.OK_OPTION) return;
        }
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        Showtime showtime = (Showtime) showtimeBox.getSelectedItem();
        if (name.length() < 2 || !validEmail(email)) { showStatus("Enter a valid customer name and email."); return; }
        if (showtime == null || selectedSeats.isEmpty()) { showStatus("Select a showtime and at least one available seat."); return; }
        Customer customer = frame.findOrCreateCustomer(name, email);
        ArrayList<Booking> completed = new ArrayList<Booking>();
        for (int seatNumber : new ArrayList<Integer>(selectedSeats)) {
            Booking booking = manager.createBooking(customer, showtime, seatNumber, selectedTicketType(),
                    discountRate > 0 ? codeField.getText().trim() : "", card.isSelected() ? "Credit Card" : "Cash");
            if (booking == null) {
                for (Booking saved : completed) manager.cancelBooking(saved.getBookingId());
                showStatus("A selected seat is no longer available. Please choose seats again."); refreshSeats(); return;
            }
            completed.add(booking);
        }
        StringBuilder receiptText = new StringBuilder();
        for (Booking booking : completed) receiptText.append(new Receipt().generateReceipt(booking)).append("\n");
        JTextArea receipt = new JTextArea(receiptText.toString());
        receipt.setEditable(false);
        receipt.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 13));
        receipt.setBackground(Theme.CARD); receipt.setForeground(Theme.TEXT);
        javax.swing.JOptionPane.showMessageDialog(this, new JScrollPane(receipt), "Booking Receipt", javax.swing.JOptionPane.PLAIN_MESSAGE);
        showStatus("Booking confirmed. Receipt generated.");
        selectedSeats.clear(); codeField.setText(""); discountRate = 0; discountLabel.setText("");
        refreshSeats(); onChange.run();
    }

    private boolean validEmail(String email) {
        int at = email.indexOf('@');
        int dot = email.lastIndexOf('.');
        return at > 0 && dot > at + 1 && dot < email.length() - 1 && email.indexOf(' ') < 0;
    }

    private void showStatus(String text) {
        statusLabel.setText(text);
        statusLabel.setForeground(Theme.MUTED);
    }

    private static JRadioButton ticketOption(String name, String price, boolean selected) {
        JRadioButton button = new JRadioButton("<html><div style='font-size:12pt'><b>" + name
                + " Ticket</b><br>" + price + "</div></html>", selected);
        styleRadio(button);
        return button;
    }

    private static JRadioButton paymentOption(String name, boolean selected) {
        JRadioButton button = new JRadioButton(name, selected);
        styleRadio(button);
        return button;
    }

    private static void styleRadio(JRadioButton button) {
        button.setUI(new BasicRadioButtonUI());
        button.setIcon(new RadioMark(false));
        button.setSelectedIcon(new RadioMark(true));
        button.setFocusPainted(false);
    }

    private static class RadioMark implements javax.swing.Icon {
        private final boolean selected;
        RadioMark(boolean selected) { this.selected = selected; }
        public int getIconWidth() { return 16; }
        public int getIconHeight() { return 16; }
        public void paintIcon(java.awt.Component component, java.awt.Graphics graphics, int x, int y) {
            java.awt.Graphics2D g = (java.awt.Graphics2D) graphics.create();
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Theme.TEXT);
            g.drawOval(x + 1, y + 1, 13, 13);
            if (selected) g.fillOval(x + 5, y + 5, 6, 6);
            g.dispose();
        }
    }

    private static JPanel gap(int height) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(1, height));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        return panel;
    }

    private class MoviePoster extends JPanel {
        MoviePoster() { setOpaque(false); }
        @Override protected void paintComponent(java.awt.Graphics graphics) {
            java.awt.Graphics2D g = (java.awt.Graphics2D) graphics.create();
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g.setClip(new java.awt.geom.RoundRectangle2D.Float(0, 0, w, h, 14, 14));
            g.setPaint(new java.awt.GradientPaint(0, 0, new Color(104, 107, 111), 0, h, new Color(18, 19, 21)));
            g.fillRect(0, 0, w, h);
            int circle = 48;
            g.setColor(new Color(195, 196, 198));
            g.fillOval((w - circle) / 2, 18, circle, circle);
            g.setColor(new Color(49, 50, 52));
            g.fillOval((w - circle + 10) / 2, 25, circle - 10, circle - 10);
            g.setColor(new Color(160, 161, 163));
            g.fillPolygon(new int[]{0, w / 2, w}, new int[]{h - 34, h / 2, h - 34}, 3);
            g.setColor(new Color(28, 29, 31));
            g.fillRect(0, h - 31, w, 31);
            g.setColor(Theme.TEXT);
            g.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 9));
            String title = selectedMovie == null ? "CINEMA" : selectedMovie.getTitle().toUpperCase();
            if (title.length() > 16) title = title.substring(0, 16);
            java.awt.FontMetrics fm = g.getFontMetrics();
            g.drawString(title, (w - fm.stringWidth(title)) / 2, h - 11);
            g.dispose();
        }
    }

    private static class ScreenIndicator extends JPanel {
        ScreenIndicator() { setOpaque(false); setPreferredSize(new Dimension(260, 48)); }
        @Override protected void paintComponent(java.awt.Graphics graphics) {
            java.awt.Graphics2D g = (java.awt.Graphics2D) graphics.create();
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Theme.MUTED); g.setStroke(new java.awt.BasicStroke(3f));
            g.drawArc(8, 0, Math.max(20, getWidth() - 16), 55, 20, 140);
            g.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 11));
            String text = "S C R E E N";
            g.drawString(text, (getWidth() - g.getFontMetrics().stringWidth(text)) / 2, 40);
            g.dispose();
        }
    }

    private static class SeatButton extends JToggleButton {
        private final boolean reserved;
        private final boolean chosen;
        SeatButton(String label, boolean reserved, boolean chosen) {
            super(label);
            this.reserved = reserved;
            this.chosen = chosen;
            setUI(new BasicToggleButtonUI());
            setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14));
            setMargin(new Insets(0, 0, 0, 0));
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setRolloverEnabled(true);
        }
        @Override protected void paintComponent(java.awt.Graphics graphics) {
            java.awt.Graphics2D g = (java.awt.Graphics2D) graphics.create();
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            java.awt.Color fill = reserved ? Theme.BACKGROUND : chosen ? Theme.TEXT : Theme.SOFT;
            if (!reserved && getModel().isRollover()) fill = chosen ? new java.awt.Color(230, 230, 232) : new java.awt.Color(65, 65, 68);
            g.setColor(fill); g.fillRoundRect(0, 0, getWidth(), getHeight(), 13, 13);
            g.setColor(reserved ? Theme.MUTED : chosen ? Theme.BACKGROUND : Theme.TEXT);
            g.setFont(getFont());
            java.awt.FontMetrics fm = g.getFontMetrics();
            String value = getText();
            g.drawString(value, (getWidth() - fm.stringWidth(value)) / 2,
                    (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g.dispose();
        }
    }
}
