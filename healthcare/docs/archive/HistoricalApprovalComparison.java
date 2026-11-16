package demo.healthcare.archive;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Synthetic comparison of MDT-70 and MDT-72, not a current approval policy.
 * Confluence: Ward discharge approvals (2013 working guide).
 */
public final class HistoricalApprovalComparison {
    public enum Pathway {
        STANDARD, EMERGENCY, TRANSFER
    }

    public static final class Observation {
        private final String requirement;
        private final boolean approvalsSatisfied;
        private final String limitation;

        private Observation(String requirement, boolean approvalsSatisfied, String limitation) {
            this.requirement = requirement;
            this.approvalsSatisfied = approvalsSatisfied;
            this.limitation = limitation;
        }

        public String requirement() {
            return requirement;
        }

        public boolean approvalsSatisfied() {
            return approvalsSatisfied;
        }

        public String limitation() {
            return limitation;
        }
    }

    public List<Observation> compare(
            Pathway pathway, boolean doctorApproved, boolean nurseApproved) {
        if (pathway == null) {
            throw new IllegalArgumentException("Pathway is required");
        }
        if (pathway != Pathway.STANDARD) {
            throw new UnsupportedOperationException(
                    "Exceptional approval requirements need policy review");
        }

        List<Observation> observations = new ArrayList<>();
        observations.add(new Observation(
                "MDT-70",
                doctorApproved && nurseApproved,
                "Historical standard workflow; deployment evidence is not established"));
        observations.add(new Observation(
                "MDT-72",
                doctorApproved,
                "Standard pathway only; no approved superseding decision is linked"));
        return Collections.unmodifiableList(observations);
    }

    public boolean requirementsDisagree(List<Observation> observations) {
        if (observations == null || observations.size() != 2) {
            throw new IllegalArgumentException("Two observations are required");
        }
        return observations.get(0).approvalsSatisfied()
                != observations.get(1).approvalsSatisfied();
    }
}
