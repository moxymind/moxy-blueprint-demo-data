package demo.healthcare;

public final class DischargeSummaryService {
    public enum Pathway { STANDARD, EMERGENCY, TRANSFER }

    public String generate(Pathway pathway) {
        if (pathway != Pathway.STANDARD) {
            throw new UnsupportedOperationException("Summary pathway not implemented");
        }
        return "Synthetic standard discharge summary";
    }
}
