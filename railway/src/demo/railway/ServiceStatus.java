package demo.railway;

public enum ServiceStatus {
    RUNNING,
    DELAYED,
    CANCELLED;

    public boolean isCancelled() {
        return this == CANCELLED;
    }
}
