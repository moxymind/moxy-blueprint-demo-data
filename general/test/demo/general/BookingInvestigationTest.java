package demo.general;

import java.time.Instant;

public final class BookingInvestigationTest {
    public static void main(String[] args) {
        Instant start = Instant.parse("2026-03-10T12:00:00Z");
        SlotInventory inventory = new SlotInventory();
        if (!inventory.reserve(start) || inventory.reserve(start) || inventory.isAvailable(start)) {
            throw new AssertionError("One in-memory inventory must not reserve a slot twice");
        }
        ReminderQueue queue = new ReminderQueue();
        queue.enqueue(start);
        try {
            queue.replaceAfterReschedule(start, start.plusSeconds(3600));
            throw new AssertionError("Unfinished reminder replacement must be explicit");
        } catch (UnsupportedOperationException expected) {
            if (!queue.pending().contains(start)) {
                throw new AssertionError("Pending reminder must not silently disappear");
            }
        }
    }
}
