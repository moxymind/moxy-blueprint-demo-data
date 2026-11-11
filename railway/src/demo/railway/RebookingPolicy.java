package demo.railway;

public final class RebookingPolicy {
    private RebookingPolicy() {}

    public static boolean historicalAgentApproval(boolean agentApproved) {
        return agentApproved;
    }

    public static boolean pilotSelfService(boolean cancelled) {
        return cancelled;
    }

    public static boolean historicalFareGate(boolean differencePaid) {
        return differencePaid;
    }

    public static boolean pilotFareWaiver(boolean cancelled) {
        return cancelled;
    }
}
