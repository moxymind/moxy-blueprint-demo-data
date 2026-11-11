package demo.healthcare;

public final class DischargeReview {
    private DischargeReview() {}

    public static boolean historicalApprovals(boolean doctor, boolean nurse) {
        return doctor && nurse;
    }

    public static boolean standardApprovals2018(boolean doctor) {
        return doctor;
    }

    public static boolean emergencyCanComplete(boolean manualConfirmation) {
        return manualConfirmation;
    }

    public static boolean canReleaseBed(boolean dischargeComplete, boolean wardReady) {
        return dischargeComplete && wardReady;
    }
}
