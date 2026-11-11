package demo.railway;

public final class RailwayExampleTest {
    public static void main(String[] args) {
        if (RebookingPolicy.historicalAgentApproval(false)
                || !RebookingPolicy.pilotSelfService(true)) {
            throw new AssertionError("Approval examples should differ");
        }
        if (RebookingPolicy.historicalFareGate(false)
                || !RebookingPolicy.pilotFareWaiver(true)
                || ServiceStatus.DELAYED.isCancelled()) {
            throw new AssertionError("Policy or service status examples failed");
        }
    }
}
