package demo.healthcare;

public enum DischargeEvent {
    APPROVAL_RECORDED,
    WARD_TRANSFER,
    DISCHARGE_COMPLETED;

    public boolean isCompletedDischarge() {
        return this == DISCHARGE_COMPLETED;
    }
}
