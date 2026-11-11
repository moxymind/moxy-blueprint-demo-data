package demo.healthcare;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class DischargeAudit {
    private final List<String> events = new ArrayList<>();

    public void record(String actor, DischargeEvent event, Instant at) {
        events.add(Objects.requireNonNull(actor) + " | "
                + Objects.requireNonNull(event) + " | " + Objects.requireNonNull(at));
    }

    public List<String> history() {
        return Collections.unmodifiableList(new ArrayList<>(events));
    }
}
