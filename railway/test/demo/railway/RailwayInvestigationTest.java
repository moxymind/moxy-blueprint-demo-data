package demo.railway;

public final class RailwayInvestigationTest {
    public static void main(String[] args) {
        SeatInventory seats = new SeatInventory();
        if (!seats.hold("A1") || seats.hold("A1")) {
            throw new AssertionError("A local seat hold cannot be duplicated");
        }
        try {
            new RebookingDraft().changeJourney("synthetic-ticket", "A1");
            throw new AssertionError("Rebooking draft must remain unfinished");
        } catch (UnsupportedOperationException expected) {
            // Rollback requirements have not been agreed.
        }
    }
}
