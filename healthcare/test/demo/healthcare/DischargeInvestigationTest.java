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
    }
}
