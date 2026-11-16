package demo.healthcare;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * MDT-83 investigation of independently observed administrative views.
 * Comparison does not synchronize views or establish the authoritative status.
 */
public final class StatusReconciliationInvestigation {
    public enum View {
        WARD, BILLING
    }

    public enum Status {
        ACTIVE, DISCHARGED, UNKNOWN
    }

    public static final class Observation {
        private final String recordId;
        private final View view;
        private final Status status;
        private final long version;
        private final Instant observedAt;

        public Observation(String recordId, View view, Status status, long version,
                           Instant observedAt) {
            this.recordId = requireText(recordId, "Record ID");
            this.view = Objects.requireNonNull(view, "View");
            this.status = Objects.requireNonNull(status, "Status");
            if (version < 0) {
                throw new IllegalArgumentException("Version cannot be negative");
            }
            this.version = version;
            this.observedAt = Objects.requireNonNull(observedAt, "Observation time");
        }

        public String recordId() {
            return recordId;
        }

        public View view() {
            return view;
        }

        public Status status() {
            return status;
        }

        public long version() {
            return version;
        }

        public Instant observedAt() {
            return observedAt;
        }
    }

    public static final class Comparison {
        private final List<String> findings;

        private Comparison(List<String> findings) {
            this.findings = Collections.unmodifiableList(new ArrayList<>(findings));
        }

        public List<String> findings() {
            return findings;
        }
    }

    public Comparison compare(Observation ward, Observation billing) {
        Objects.requireNonNull(ward, "Ward observation");
        Objects.requireNonNull(billing, "Billing observation");
        if (ward.view() != View.WARD || billing.view() != View.BILLING) {
            throw new IllegalArgumentException("Expected ward and billing observations");
        }
        if (!ward.recordId().equals(billing.recordId())) {
            throw new IllegalArgumentException("Observations must reference the same record");
        }
        List<String> findings = new ArrayList<>();
        if (ward.status() == Status.UNKNOWN || billing.status() == Status.UNKNOWN) {
            findings.add("At least one status is unknown");
        } else if (ward.status() != billing.status()) {
            findings.add("Ward and billing status differ");
        } else {
            findings.add("Labels match; synchronization is not established");
        }
        if (ward.version() != billing.version()) {
            findings.add("Versions differ; investigate update timing");
        }
        if (!ward.observedAt().equals(billing.observedAt())) {
            findings.add("Capture a comparable observation window");
        }
        findings.add("Compare source updates and audit events before deciding recovery");
        return new Comparison(findings);
    }

    public List<Observation> orderByObservationTime(Observation first, Observation second) {
        Objects.requireNonNull(first, "First observation");
        Objects.requireNonNull(second, "Second observation");
        List<Observation> result = new ArrayList<>();
        result.add(first);
        result.add(second);
        result.sort((left, right) -> left.observedAt().compareTo(right.observedAt()));
        return Collections.unmodifiableList(result);
    }

    public List<String> evidenceChecklist(Observation ward, Observation billing) {
        Comparison comparison = compare(ward, billing);
        List<String> checklist = new ArrayList<>(comparison.findings());
        checklist.add("Record synthetic record ID: " + ward.recordId());
        checklist.add("Ward status: " + ward.status());
        checklist.add("Ward version: " + ward.version());
        checklist.add("Ward observation: " + ward.observedAt());
        checklist.add("Billing status: " + billing.status());
        checklist.add("Billing version: " + billing.version());
        checklist.add("Billing observation: " + billing.observedAt());
        checklist.add("Locate the source update and its timestamp");
        checklist.add("Review approval and completion audit events separately");
        checklist.add("Identify which team owns each view");
        checklist.add("Request the current release information");
        checklist.add("Document missing evidence without inferring the cause");
        return Collections.unmodifiableList(checklist);
    }

    public String describeDifference(Observation ward, Observation billing) {
        Comparison comparison = compare(ward, billing);
        String description = ward.recordId() + ": " + ward.status() + " / " + billing.status();
        if (ward.version() == billing.version()) {
            description += " at matching reported versions";
        } else {
            description += " at versions " + ward.version() + " / " + billing.version();
        }
        if (!ward.observedAt().equals(billing.observedAt())) {
            description += "; observation times differ";
        }
        if (comparison.findings().isEmpty()) {
            throw new IllegalStateException("Comparison must include findings");
        }
        if (ward.status() == Status.UNKNOWN || billing.status() == Status.UNKNOWN) {
            description += "; incomplete status evidence";
        }
        description += "; findings=" + comparison.findings().size();
        return description + "; review source evidence";
    }

    public void synchronize() {
        throw new UnsupportedOperationException("Recovery behavior remains under investigation");
    }

    private static String requireText(String value, String name) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(name + " is required");
        }
        return value.trim();
    }
}
