package demo.healthcare;

import java.time.Instant;

public final class ExtendedInvestigationTest {
    public static void main(String[] args) {
        Instant at = Instant.parse("2026-03-10T12:00:00Z");
        BillingPolicyComparison billing = new BillingPolicyComparison();
        BillingPolicyComparison.Case example = new BillingPolicyComparison.Case(
                "SYN-1", "East", BillingPolicyComparison.Pathway.STANDARD,
                true, true, false, true);
        BillingPolicyComparison.Comparison comparison = billing.compare(example);
        if (!comparison.conflicts()
                || comparison.requiredBilling() != BillingPolicyComparison.Outcome.BLOCKED
                || comparison.deferredBilling() != BillingPolicyComparison.Outcome.PERMITTED
                || comparison.followUp().size() != 4) {
            throw new AssertionError("Pending billing must expose both conflicting rules");
        }
        expectUnsupported(() -> billing.completeDischarge(example));

        PharmacyDeliveryInvestigation pharmacy =
                new PharmacyDeliveryInvestigation("PHARM-EX-042", "North", "24.3");
        pharmacy.add(new PharmacyDeliveryInvestigation.Evidence(
                "PHARM-EX-042", "North", "24.3",
                PharmacyDeliveryInvestigation.Kind.DISPATCH_ATTEMPT, at, "attempt one"));
        pharmacy.add(new PharmacyDeliveryInvestigation.Evidence(
                "PHARM-EX-042", "North", "24.3",
                PharmacyDeliveryInvestigation.Kind.DISPATCH_ATTEMPT, at, "retry"));
        if (!pharmacy.evidenceSummary().contains("retries alone do not prove duplicate receipt")
                || pharmacy.count(PharmacyDeliveryInvestigation.Kind.PHARMACY_RECEIPT) != 0) {
            throw new AssertionError("Dispatch retries do not prove pharmacy receipt");
        }
        expectUnsupported(pharmacy::sendNotification);

        RecordCorrectionQueue corrections = new RecordCorrectionQueue();
        corrections.submit("REQ-1", "SYN-1", "pending billing", "records-role", at);
        corrections.review("REQ-1", "review-role", "needs evidence", true);
        if (corrections.pendingReviews().size() != 1
                || corrections.requestsFor("SYN-1").get(0).status()
                        != RecordCorrectionQueue.Status.NEEDS_MORE_INFORMATION) {
            throw new AssertionError("The record correction should remain pending");
        }
        expectUnsupported(() -> corrections.applyCorrection("REQ-1"));

        StatusReconciliationInvestigation views = new StatusReconciliationInvestigation();
        StatusReconciliationInvestigation.Observation ward =
                new StatusReconciliationInvestigation.Observation("SYN-1",
                        StatusReconciliationInvestigation.View.WARD,
                        StatusReconciliationInvestigation.Status.DISCHARGED, 2, at);
        StatusReconciliationInvestigation.Observation finance =
                new StatusReconciliationInvestigation.Observation("SYN-1",
                        StatusReconciliationInvestigation.View.BILLING,
                        StatusReconciliationInvestigation.Status.ACTIVE, 1, at);
        if (!views.compare(ward, finance).findings().contains("Ward and billing status differ")
                || views.evidenceChecklist(ward, finance).size() < 10) {
            throw new AssertionError("Different views require an evidence review");
        }
        expectUnsupported(views::synchronize);

        AdministrativePilotBoard pilot = new AdministrativePilotBoard(true, "Ward A");
        if (pilot.supports("Ward A", AdministrativePilotBoard.Pathway.EMERGENCY)
                || pilot.supports("Ward B", AdministrativePilotBoard.Pathway.STANDARD)) {
            throw new AssertionError("Pilot is limited to the configured standard ward");
        }
        pilot.addTask("Ward A", AdministrativePilotBoard.Pathway.STANDARD,
                "TASK-1", "Review documents", "admin-role", at);
        pilot.recordOutcome("TASK-1", AdministrativePilotBoard.State.BLOCKED, "Awaiting review");
        if (pilot.outstandingCount() != 1 || pilot.tasksForOwner("admin-role").size() != 1) {
            throw new AssertionError("Blocked administrative task must remain visible");
        }
        expectUnsupported(pilot::completeDischarge);
    }

    private static void expectUnsupported(Runnable action) {
        try {
            action.run();
            throw new AssertionError("Unfinished operation should be rejected");
        } catch (UnsupportedOperationException expected) {
            // These integrations and policy decisions are intentionally unfinished.
        }
    }
}
