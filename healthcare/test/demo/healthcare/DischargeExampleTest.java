package demo.healthcare;

public final class DischargeExampleTest {
    public static void main(String[] args) {
        if (DischargeReview.historicalApprovals(true, false)
                || !DischargeReview.standardApprovals2018(true)) {
            throw new AssertionError("Standard approval examples should differ");
        }
        if (DischargeReview.emergencyCanComplete(false)
                || DischargeReview.canReleaseBed(true, false)
                || DischargeEvent.WARD_TRANSFER.isCompletedDischarge()) {
            throw new AssertionError("Exceptional event checks failed");
        }
    }
}
