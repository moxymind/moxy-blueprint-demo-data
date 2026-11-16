package demo.healthcare;

import java.time.Instant;

public final class DischargeInvestigationTest {
    public static void main(String[] args) {
        DischargeSummaryService service = new DischargeSummaryService();
        if (service.generate(DischargeSummaryService.Pathway.STANDARD).isEmpty()) {
            throw new AssertionError("Standard example should return a summary");
        }
        try {
            service.generate(DischargeSummaryService.Pathway.EMERGENCY);
            throw new AssertionError("Emergency summary remains unfinished");
        } catch (UnsupportedOperationException expected) {
            // The initial standard-path example does not cover emergency cases.
        }
        DischargeAudit audit = new DischargeAudit();
        audit.record("ward-role", DischargeEvent.APPROVAL_RECORDED, Instant.parse("2026-03-10T12:00:00Z"));
        audit.record("ward-role", DischargeEvent.DISCHARGE_COMPLETED, Instant.parse("2026-03-10T12:05:00Z"));
        if (audit.history().size() != 2 || audit.history().get(0).equals(audit.history().get(1))) {
            throw new AssertionError("Approval and completion events must remain distinct");
        }

        DischargeAudit lifecycleAudit = new DischargeAudit();
        DischargeLifecycle lifecycle = new DischargeLifecycle("Ward A", lifecycleAudit);
        lifecycle.transferTo("Ward B", "ward-role", Instant.parse("2026-03-10T12:10:00Z"));
        if (!"Ward B".equals(lifecycle.currentWard())
                || lifecycle.status() != DischargeLifecycle.Status.ACTIVE) {
            throw new AssertionError("A ward transfer must not complete a discharge");
        }
        expectIllegalState(() -> lifecycle.releaseBed(
                "ward-role", Instant.parse("2026-03-10T12:11:00Z")));
        lifecycle.confirmBedReady("ward-role", Instant.parse("2026-03-10T12:12:00Z"));
        expectIllegalState(() -> lifecycle.releaseBed(
                "ward-role", Instant.parse("2026-03-10T12:13:00Z")));
        lifecycle.recordDischargeCompletion(
                "authorized-role", Instant.parse("2026-03-10T12:14:00Z"));
        lifecycle.releaseBed("ward-role", Instant.parse("2026-03-10T12:15:00Z"));
        if (lifecycle.status() != DischargeLifecycle.Status.DISCHARGED
                || !lifecycle.isBedReleased()
                || lifecycleAudit.history().size() != 4
                || !lifecycleAudit.history().get(0).contains("Ward A -> Ward B")) {
            throw new AssertionError("Completion and confirmed bed release must be audited");
        }
    }

    private static void expectIllegalState(Runnable action) {
        try {
            action.run();
            throw new AssertionError("Expected the lifecycle precondition to reject the action");
        } catch (IllegalStateException expected) {
            // The action is intentionally blocked until its preconditions are met.
        }
    }
}
