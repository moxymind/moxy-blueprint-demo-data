package demo.healthcare;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Synthetic comparison for MDT-73, MDT-74, MDT-87 and MDT-92.
 * The unresolved requirements are not an authorization to discharge.
 */
public final class BillingPolicyComparison {
    public enum Pathway {
        STANDARD, EMERGENCY, TRANSFER
    }

    public enum Outcome {
        BLOCKED, PERMITTED, OUT_OF_SCOPE
    }

    public static final class Case {
        private final String caseId;
        private final String site;
        private final Pathway pathway;
        private final boolean insured;
        private final boolean eligibleForDeferral;
        private final boolean billingComplete;
        private final boolean recordLocked;

        public Case(String caseId, String site, Pathway pathway, boolean insured,
                    boolean eligibleForDeferral, boolean billingComplete, boolean recordLocked) {
            this.caseId = requireText(caseId, "Case ID");
            this.site = requireText(site, "Site");
            this.pathway = Objects.requireNonNull(pathway, "Pathway");
            this.insured = insured;
            this.eligibleForDeferral = eligibleForDeferral;
            this.billingComplete = billingComplete;
            this.recordLocked = recordLocked;
        }

        public String caseId() {
            return caseId;
        }

        public String site() {
            return site;
        }

        public boolean recordLocked() {
            return recordLocked;
        }

        public boolean billingComplete() {
            return billingComplete;
        }

        private boolean coveredByBothRequirements() {
            return pathway == Pathway.STANDARD && insured && eligibleForDeferral;
        }
    }

    public static final class Comparison {
        private final Outcome requiredBilling;
        private final Outcome deferredBilling;
        private final List<String> followUp;

        private Comparison(Outcome requiredBilling, Outcome deferredBilling,
                           List<String> followUp) {
            this.requiredBilling = requiredBilling;
            this.deferredBilling = deferredBilling;
            this.followUp = Collections.unmodifiableList(new ArrayList<>(followUp));
        }

        public Outcome requiredBilling() {
            return requiredBilling;
        }

        public Outcome deferredBilling() {
            return deferredBilling;
        }

        public boolean conflicts() {
            return requiredBilling != deferredBilling;
        }

        public List<String> followUp() {
            return followUp;
        }
    }

    public Comparison compare(Case example) {
        Objects.requireNonNull(example, "Case");
        List<String> followUp = new ArrayList<>();
        if (!example.coveredByBothRequirements()) {
            followUp.add("Assess the pathway and eligibility with the policy owner");
            return new Comparison(Outcome.OUT_OF_SCOPE, Outcome.OUT_OF_SCOPE, followUp);
        }
        Outcome historical = example.billingComplete() ? Outcome.PERMITTED : Outcome.BLOCKED;
        Outcome deferred = Outcome.PERMITTED;
        if (historical != deferred) {
            followUp.add("MDT-73 and MDT-74 disagree for the same pending charge");
            followUp.add("Confirm the decision source and scope for " + example.site());
        }
        if (!example.billingComplete()) {
            followUp.add("Review outstanding charges under MDT-87");
        }
        if (example.recordLocked() && !example.billingComplete()) {
            followUp.add("Record a manual exception; do not bypass the MDT-92 lock");
        }
        return new Comparison(historical, deferred, followUp);
    }

    public String recordReview(Case example, String reviewer, Instant reviewedAt) {
        Objects.requireNonNull(example, "Case");
        String actor = requireText(reviewer, "Reviewer");
        Instant at = Objects.requireNonNull(reviewedAt, "Review time");
        Comparison result = compare(example);
        return example.caseId() + " | " + actor + " | " + at
                + " | MDT-73=" + result.requiredBilling()
                + " | MDT-74=" + result.deferredBilling();
    }

    public List<String> investigationChecklist(Case example) {
        Objects.requireNonNull(example, "Case");
        List<String> checklist = new ArrayList<>();
        checklist.add("Record the synthetic case ID: " + example.caseId());
        checklist.add("Confirm the site and release: " + example.site());
        if (example.pathway == Pathway.STANDARD) {
            checklist.add("Review standard-pathway scope");
        } else {
            checklist.add("Request separate exceptional-pathway review");
        }
        if (example.insured) {
            checklist.add("Verify the insured category");
        } else {
            checklist.add("Confirm policy for other coverage categories");
        }
        if (example.eligibleForDeferral) {
            checklist.add("Confirm the deferral eligibility decision");
        } else {
            checklist.add("Check non-deferral billing requirements");
        }
        if (example.billingComplete) {
            checklist.add("Attach synthetic billing-completion evidence");
        } else {
            checklist.add("Track the outstanding charges");
        }
        if (example.recordLocked) {
            checklist.add("Check the manual correction queue");
        } else {
            checklist.add("Verify whether the record should be locked");
        }
        checklist.add("Do not treat this comparison as approval");
        return Collections.unmodifiableList(checklist);
    }

    public void completeDischarge(Case example) {
        Objects.requireNonNull(example, "Case");
        throw new UnsupportedOperationException("Policy and authorization require human review");
    }

    private static String requireText(String value, String name) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(name + " is required");
        }
        return value.trim();
    }
}
