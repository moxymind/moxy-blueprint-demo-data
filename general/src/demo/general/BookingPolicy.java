package demo.general;

import java.time.Duration;
import java.time.Instant;

public final class BookingPolicy {
    private BookingPolicy() {}

    public static boolean allowedUnderHistoricalRule(Instant now, Instant start) {
        return !now.isAfter(start.minus(Duration.ofHours(24)));
    }

    public static boolean allowedUnderProposedRule(Instant now, Instant start) {
        return now.isBefore(start);
    }
}
