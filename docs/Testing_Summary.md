# Testing Summary

- Compiled the full source with `javac --release 17` after restoring the Swing presentation.
- Confirmed that the executable JAR starts and the Java process remains running with the desktop window.
- The core booking logic had previously passed focused checks for ticket prices, discounts, independent showtime seats, duplicate reservations, payment simulation, cancellation, seat release, rebooking and report totals.
- The restored Swing mouse workflow has not yet been manually exercised end to end.

Payment is simulated, and customer/booking records remain in memory only while the application runs.
