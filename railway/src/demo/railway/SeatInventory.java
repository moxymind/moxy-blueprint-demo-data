package demo.railway;

import java.util.HashSet;
import java.util.Set;

public final class SeatInventory {
    private final Set<String> heldSeats = new HashSet<>();

    public synchronized boolean hold(String seat) {
        if (seat == null || seat.isEmpty()) {
            throw new IllegalArgumentException("Seat must be provided");
        }
        return heldSeats.add(seat);
    }
}
