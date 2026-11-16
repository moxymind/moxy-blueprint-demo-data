package demo.healthcare;

public enum DischargeEvent {
    APPROVAL_RECORDED,
    WARD_TRANSFER,
    DISCHARGE_COMPLETED,
    BED_READY_CONFIRMED,
    BED_RELEASED;

    public boolean isCompletedDischarge() {
        return this == DISCHARGE_COMPLETED;
    }
}
