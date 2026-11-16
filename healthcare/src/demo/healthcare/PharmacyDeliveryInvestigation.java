package demo.healthcare;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Local evidence comparison for MDT-75, MDT-84 and MDT-91.
 * Dispatch and receipt are separate observations, not proof of delivery.
 */
public final class PharmacyDeliveryInvestigation {
    public enum Kind {
        DISPATCH_ATTEMPT, ACKNOWLEDGEMENT, PHARMACY_RECEIPT, WARD_REPORT
    }

    public static final class Evidence {
        private final String eventId;
        private final String site;
        private final String release;
        private final Kind kind;
        private final Instant observedAt;
        private final String details;

        public Evidence(String eventId, String site, String release, Kind kind,
                        Instant observedAt, String details) {
            this.eventId = requireText(eventId, "Event ID");
            this.site = requireText(site, "Site");
            this.release = requireText(release, "Release");
            this.kind = Objects.requireNonNull(kind, "Evidence kind");
            this.observedAt = Objects.requireNonNull(observedAt, "Observation time");
            this.details = requireText(details, "Details");
        }

        public String eventId() {
            return eventId;
        }

        public String site() {
            return site;
        }

        public String release() {
            return release;
        }

        public Kind kind() {
            return kind;
        }

        public Instant observedAt() {
            return observedAt;
        }

        public String details() {
            return details;
        }
    }

    private final String eventId;
    private final String site;
    private final String release;
    private final List<Evidence> evidence = new ArrayList<>();

    public PharmacyDeliveryInvestigation(String eventId, String site, String release) {
        this.eventId = requireText(eventId, "Event ID");
        this.site = requireText(site, "Site");
        this.release = requireText(release, "Release");
    }

    public void add(Evidence observation) {
        Objects.requireNonNull(observation, "Evidence");
        if (!eventId.equals(observation.eventId()) || !site.equals(observation.site())
                || !release.equals(observation.release())) {
            throw new IllegalArgumentException("Evidence does not match the investigation");
        }
        evidence.add(observation);
    }

    public List<Evidence> observations() {
        return Collections.unmodifiableList(new ArrayList<>(evidence));
    }

    public int count(Kind kind) {
        Objects.requireNonNull(kind, "Evidence kind");
        int total = 0;
        for (Evidence observation : evidence) {
            if (observation.kind() == kind) {
                total++;
            }
        }
        return total;
    }

    public List<String> openQuestions() {
        List<String> questions = new ArrayList<>();
        if (count(Kind.DISPATCH_ATTEMPT) == 0) {
            questions.add("Obtain a matching dispatch attempt");
        }
        if (count(Kind.PHARMACY_RECEIPT) == 0) {
            questions.add("Confirm receipt with the pharmacy consumer");
        }
        if (count(Kind.WARD_REPORT) == 0) {
            questions.add("Obtain the ward reconciliation report");
        }
        if (count(Kind.DISPATCH_ATTEMPT) > 1) {
            questions.add("Compare retries and receipt IDs before claiming duplicate delivery");
        }
        questions.add("Verify subscription configuration and event timestamps");
        return Collections.unmodifiableList(questions);
    }

    public List<Evidence> chronologicalEvidence() {
        List<Evidence> ordered = new ArrayList<>(evidence);
        ordered.sort((first, second) -> first.observedAt().compareTo(second.observedAt()));
        return Collections.unmodifiableList(ordered);
    }

    public List<Evidence> evidenceOfKind(Kind kind) {
        Objects.requireNonNull(kind, "Evidence kind");
        List<Evidence> selected = new ArrayList<>();
        for (Evidence observation : evidence) {
            if (observation.kind() == kind) {
                selected.add(observation);
            }
        }
        return Collections.unmodifiableList(selected);
    }

    public String evidenceSummary() {
        int attempts = count(Kind.DISPATCH_ATTEMPT);
        int receipts = count(Kind.PHARMACY_RECEIPT);
        int reports = count(Kind.WARD_REPORT);
        String scope = eventId + " at " + site + " on release " + release;
        if (evidence.isEmpty()) {
            return scope + ": no synthetic evidence attached";
        }
        String result = scope + ": attempts=" + attempts + ", receipts=" + receipts;
        if (reports == 0) {
            result += ", ward report missing";
        } else {
            result += ", ward reports=" + reports;
        }
        int acknowledgements = count(Kind.ACKNOWLEDGEMENT);
        result += ", acknowledgements=" + acknowledgements;
        if (receipts == 0 && acknowledgements > 0) {
            result += "; an acknowledgement is not pharmacy receipt";
        }
        if (attempts > 1 && receipts < 2) {
            result += "; retries alone do not prove duplicate receipt";
        }
        return result;
    }

    public void sendNotification() {
        throw new UnsupportedOperationException("No pharmacy integration is implemented");
    }

    private static String requireText(String value, String name) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(name + " is required");
        }
        return value.trim();
    }
}
