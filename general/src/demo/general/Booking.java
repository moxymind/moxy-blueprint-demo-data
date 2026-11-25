package demo.general;

import java.time.Instant;
import java.util.Objects;

public final class Booking {
    private Instant start;

    public Booking(Instant start) {
        this.start = Objects.requireNonNull(start);
    }

    public Instant getStart() {
        return start;
    }

    public boolean reschedule(Instant replacement, boolean slotConfirmed) {
        Objects.requireNonNull(replacement);
        if (!slotConfirmed) {
            return false;
        }
        start = replacement;
        return true;
    }
}

