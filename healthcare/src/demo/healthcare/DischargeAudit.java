package demo.healthcare;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class DischargeAudit {
    private final List<String> events = new ArrayList<>();

    public void record(String actor, DischargeEvent event, Instant at) {
        record(actor, event, "", at);
    }

    public void record(String actor, DischargeEvent event, String details, Instant at) {
        String detail = Objects.requireNonNull(details);
        events.add(Objects.requireNonNull(actor) + " | "
                + Objects.requireNonNull(event)
                + (detail.isEmpty() ? "" : " | " + detail)
                + " | " + Objects.requireNonNull(at));
    }

    public List<String> history() {
        return Collections.unmodifiableList(new ArrayList<>(events));
    }
}
