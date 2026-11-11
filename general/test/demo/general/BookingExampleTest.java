package demo.general;

import java.time.Instant;

public final class BookingExampleTest {
    public static void main(String[] args) {
        Instant start = Instant.parse("2026-03-10T12:00:00Z");
        Instant late = Instant.parse("2026-03-10T10:00:00Z");
        if (BookingPolicy.allowedUnderHistoricalRule(late, start)
                || !BookingPolicy.allowedUnderProposedRule(late, start)) {
            throw new AssertionError("Cancellation rules should disagree");
        }
        Booking booking = new Booking(start);
        if (booking.reschedule(late, false) || !booking.getStart().equals(start)) {
            throw new AssertionError("A failed change must preserve the original");
        }
    }
}
