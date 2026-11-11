package demo.general;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

public final class SlotInventory {
    private final Set<Instant> confirmed = new HashSet<>();

    public synchronized boolean reserve(Instant slot) {
        return confirmed.add(slot);
    }

    public synchronized boolean isAvailable(Instant slot) {
        return !confirmed.contains(slot);
    }
}
