package demo.healthcare.engineering;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Synthetic MDT-78 and MDT-85 investigation; not a patient-history integration.
 * Confluence: Discharge summary pathway review.
 */
public final class SummaryPathwayInvestigation {
    public enum Pathway {
        STANDARD, EMERGENCY, TRANSFER
    }

    public enum HistoryObservation {
        PRESENT, MISSING, NOT_CHECKED
    }

    public static final class CaseObservation {
        private final String caseId;
        private final Pathway pathway;
        private final HistoryObservation history;

        public CaseObservation(String caseId, Pathway pathway, HistoryObservation history) {
            if (caseId == null || caseId.trim().isEmpty()) {
                throw new IllegalArgumentException("Synthetic case ID is required");
            }
            this.caseId = caseId.trim();
            this.pathway = Objects.requireNonNull(pathway, "Pathway is required");
            this.history = Objects.requireNonNull(history, "Observation is required");
        }

        public String caseId() {
            return caseId;
        }

        public Pathway pathway() {
            return pathway;
        }

        public HistoryObservation history() {
            return history;
        }
    }

    private final List<CaseObservation> observations = new ArrayList<>();

    public void add(CaseObservation observation) {
        observations.add(Objects.requireNonNull(observation, "Observation is required"));
    }

    public List<CaseObservation> observations() {
        return Collections.unmodifiableList(new ArrayList<>(observations));
    }

    public List<CaseObservation> needingFollowUp() {
        List<CaseObservation> result = new ArrayList<>();
        for (CaseObservation observation : observations) {
            if (observation.history() != HistoryObservation.PRESENT) {
                result.add(observation);
            }
        }
        return Collections.unmodifiableList(result);
    }

    public boolean includedInInitialVerification(Pathway pathway) {
        return Objects.requireNonNull(pathway, "Pathway is required") == Pathway.STANDARD;
    }

    public void publishToPatientHistory(CaseObservation observation) {
        Objects.requireNonNull(observation, "Observation is required");
        throw new UnsupportedOperationException("Patient-history integration is not implemented");
    }
}
