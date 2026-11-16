package demo.healthcare;

import java.time.Instant;
import java.util.Objects;

public final class DischargeLifecycle {
    public enum Status {
        ACTIVE,
        DISCHARGED
    }

    private final DischargeAudit audit;
    private String currentWard;
    private Status status = Status.ACTIVE;
    private boolean bedReady;
    private boolean bedReleased;

    public DischargeLifecycle(String initialWard, DischargeAudit audit) {
        this.currentWard = requireText(initialWard, "Ward");
        this.audit = Objects.requireNonNull(audit, "Audit is required");
    }

    public void transferTo(String ward, String actor, Instant at) {
        requireActive();
        String destination = requireText(ward, "Ward");
        if (currentWard.equals(destination)) {
            throw new IllegalArgumentException("Transfer destination must differ from current ward");
        }
        audit.record(actor, DischargeEvent.WARD_TRANSFER,
                currentWard + " -> " + destination, at);
        currentWard = destination;
    }

    public void recordDischargeCompletion(String actor, Instant at) {
        requireActive();
        audit.record(actor, DischargeEvent.DISCHARGE_COMPLETED, at);
        status = Status.DISCHARGED;
    }

    public void confirmBedReady(String actor, Instant at) {
        if (bedReleased) {
            throw new IllegalStateException("A released bed cannot be confirmed ready again");
        }
        audit.record(actor, DischargeEvent.BED_READY_CONFIRMED, at);
        bedReady = true;
    }

    public void releaseBed(String actor, Instant at) {
        if (!DischargeReview.canReleaseBed(status == Status.DISCHARGED, bedReady)) {
            throw new IllegalStateException("Bed release requires discharge completion and ward confirmation");
        }
        if (bedReleased) {
            throw new IllegalStateException("Bed has already been released");
        }
        audit.record(actor, DischargeEvent.BED_RELEASED, at);
        bedReleased = true;
    }

    public String currentWard() {
        return currentWard;
    }

    public Status status() {
        return status;
    }

    public boolean isBedReady() {
        return bedReady;
    }

    public boolean isBedReleased() {
        return bedReleased;
    }

    private void requireActive() {
        if (status != Status.ACTIVE) {
            throw new IllegalStateException("A completed discharge cannot be changed");
        }
    }

    private static String requireText(String value, String name) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(name + " must be provided");
        }
        return value.trim();
    }
}
