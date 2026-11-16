package demo.healthcare;

import demo.healthcare.archive.HistoricalApprovalComparison;
import demo.healthcare.engineering.SummaryPathwayInvestigation;
import demo.healthcare.onboarding.HandoffChecklistDraft;
import demo.healthcare.operations.CancellationReview;

public final class DocumentationExamplesTest {
    public static void main(String[] args) {
        HistoricalApprovalComparison approvals = new HistoricalApprovalComparison();
        if (!approvals.requirementsDisagree(approvals.compare(
                HistoricalApprovalComparison.Pathway.STANDARD, true, false))) {
            throw new AssertionError("Historical standard requirements should disagree");
        }
        expectUnsupported(() -> approvals.compare(
                HistoricalApprovalComparison.Pathway.EMERGENCY, true, true));

        SummaryPathwayInvestigation summaries = new SummaryPathwayInvestigation();
        SummaryPathwayInvestigation.CaseObservation standard =
                new SummaryPathwayInvestigation.CaseObservation("SYN-1",
                        SummaryPathwayInvestigation.Pathway.STANDARD,
                        SummaryPathwayInvestigation.HistoryObservation.PRESENT);
        summaries.add(standard);
        summaries.add(new SummaryPathwayInvestigation.CaseObservation("SYN-2",
                SummaryPathwayInvestigation.Pathway.EMERGENCY,
                SummaryPathwayInvestigation.HistoryObservation.NOT_CHECKED));
        if (summaries.needingFollowUp().size() != 1
                || summaries.includedInInitialVerification(
                        SummaryPathwayInvestigation.Pathway.EMERGENCY)) {
            throw new AssertionError("Emergency coverage remains unverified");
        }
        expectUnsupported(() -> summaries.publishToPatientHistory(standard));

        HandoffChecklistDraft handoff = new HandoffChecklistDraft();
        if (handoff.openItems().size() != 4 || handoff.referenceReadyForReview()) {
            throw new AssertionError("The initial handoff reference is incomplete");
        }
        handoff.assignDocumentOwner("synthetic-document-role");
        handoff.recordAuthoritativeLocation("synthetic-location");
        handoff.recordInstructionsLocationReviewed();
        handoff.recordFollowUpLocationReviewed();
        if (!handoff.referenceReadyForReview()) {
            throw new AssertionError("Completed draft should be ready for review");
        }
        expectUnsupported(handoff::publishReference);

        CancellationReview cancellation = new CancellationReview();
        CancellationReview.ReviewItem bed = cancellation.addEffect(
                CancellationReview.Effect.BED_RELEASE, "synthetic-bed-event");
        cancellation.addEffect(CancellationReview.Effect.BILLING_ACTION, "synthetic-billing-event");
        cancellation.addEffect(CancellationReview.Effect.PHARMACY_NOTIFICATION, "synthetic-message");
        bed.recordReview("synthetic-ward-role", "Review required; no reversal performed");
        if (cancellation.pendingCount() != 2
                || bed.status() != CancellationReview.ReviewStatus.REVIEWED) {
            throw new AssertionError("Each downstream effect needs separate review");
        }
        expectUnsupported(cancellation::rollback);
    }

    private static void expectUnsupported(Runnable action) {
        try {
            action.run();
            throw new AssertionError("The unfinished operation must not succeed");
        } catch (UnsupportedOperationException expected) {
            // These operations require decisions outside this synthetic example.
        }
    }
}
