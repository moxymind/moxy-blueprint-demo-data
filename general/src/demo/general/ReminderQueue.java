package demo.general;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class ReminderQueue {
    private final List<Instant> queued = new ArrayList<>();

    public void enqueue(Instant start) {
        queued.add(Objects.requireNonNull(start));
    }

    public List<Instant> pending() {
        return Collections.unmodifiableList(new ArrayList<>(queued));
    }

    public void replaceAfterReschedule(Instant oldStart, Instant newStart) {
        throw new UnsupportedOperationException("Reminder replacement is not implemented");
    }
}
