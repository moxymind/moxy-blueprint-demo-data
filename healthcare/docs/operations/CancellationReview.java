package demo.healthcare.operations;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Synthetic MDT-81 cancellation review; no rollback policy has been agreed.
 * Confluence: Cancelled discharge follow-up (unfinished).
 */
public final class CancellationReview {
    public enum Effect {
        BED_RELEASE, BILLING_ACTION, PHARMACY_NOTIFICATION
    }

    public enum ReviewStatus {
        NEEDS_REVIEW, REVIEWED
    }

    public static final class ReviewItem {
        private final Effect effect;
        private final String evidence;
        private ReviewStatus status = ReviewStatus.NEEDS_REVIEW;
        private String reviewer;
        private String outcome;

        private ReviewItem(Effect effect, String evidence) {
            this.effect = Objects.requireNonNull(effect, "Effect is required");
            this.evidence = requireText(evidence, "Synthetic evidence");
        }

        public Effect effect() {
            return effect;
        }

        public String evidence() {
            return evidence;
        }

        public ReviewStatus status() {
            return status;
        }

        public String reviewer() {
            return reviewer;
        }

        public String outcome() {
            return outcome;
        }

        public void recordReview(String reviewer, String outcome) {
            String checkedReviewer = requireText(reviewer, "Reviewer");
            String checkedOutcome = requireText(outcome, "Outcome");
            this.reviewer = checkedReviewer;
            this.outcome = checkedOutcome;
            this.status = ReviewStatus.REVIEWED;
        }
    }

    private final List<ReviewItem> items = new ArrayList<>();

    public ReviewItem addEffect(Effect effect, String evidence) {
        ReviewItem item = new ReviewItem(effect, evidence);
        items.add(item);
        return item;
    }

    public List<ReviewItem> items() {
        return Collections.unmodifiableList(new ArrayList<>(items));
    }

    public int pendingCount() {
        int pending = 0;
        for (ReviewItem item : items) {
            if (item.status() == ReviewStatus.NEEDS_REVIEW) {
                pending++;
            }
        }
        return pending;
    }

    public void rollback() {
        throw new UnsupportedOperationException("Automatic rollback has not been agreed");
    }

    private static String requireText(String value, String name) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(name + " is required");
        }
        return value.trim();
    }
}
