# Swing Presentation Layer

The desktop window opens from `main.Main`. The graphical classes are in separate packages and call the existing core booking classes.

- `guimain.CinemaFrame` creates the application window, sidebar, movie page and navigation cards.
- `guimain.Theme` holds the shared monochrome colors and common controls.
- `guibooking.BookingPanel` selects a movie, showtime, seat, ticket type, discount and simulated payment method. It calls `BookingManager` and shows a receipt after successful booking.
- `guirecords.RecordsPanel` displays booking history with cancellation and a dynamically generated sales report.

## Booking flow

Select a movie and showtime, choose an available seat, enter customer name and email, select a ticket type and payment method, then confirm. The `CINEMA10` code gives 10% off when applied. The booking manager processes the simulated payment and reserves the seat. Cancellation refunds the simulated payment and releases the seat.

The interface does not store a second copy of the business rules. Customer and booking data remain in memory for the running session.
