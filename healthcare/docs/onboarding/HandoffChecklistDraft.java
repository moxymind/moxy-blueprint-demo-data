package demo.healthcare.onboarding;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Synthetic onboarding follow-up for MDT-94, not an approved ward checklist.
 * Confluence: Ward handoff checklist location.
 */
public final class HandoffChecklistDraft {
    private String documentOwner;
    private String authoritativeLocation;
    private boolean instructionsLocationReviewed;
    private boolean followUpLocationReviewed;

    public void assignDocumentOwner(String owner) {
        documentOwner = requireText(owner, "Document owner");
    }

    public void recordAuthoritativeLocation(String location) {
        authoritativeLocation = requireText(location, "Checklist location");
    }

    public void recordInstructionsLocationReviewed() {
        instructionsLocationReviewed = true;
    }

    public void recordFollowUpLocationReviewed() {
        followUpLocationReviewed = true;
    }

    public String documentOwner() {
        return documentOwner;
    }

    public String authoritativeLocation() {
        return authoritativeLocation;
    }

    public List<String> openItems() {
        List<String> items = new ArrayList<>();
        if (documentOwner == null) {
            items.add("Confirm the document owner");
        }
        if (authoritativeLocation == null) {
            items.add("Confirm the authoritative checklist location");
        }
        if (!instructionsLocationReviewed) {
            items.add("Review where discharge instructions are documented");
        }
        if (!followUpLocationReviewed) {
            items.add("Review where follow-up is documented");
        }
        return Collections.unmodifiableList(items);
    }

    public boolean referenceReadyForReview() {
        return openItems().isEmpty();
    }

    public void publishReference() {
        throw new UnsupportedOperationException("Publication requires an authorized review");
    }

    private static String requireText(String value, String name) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(name + " is required");
        }
        return value.trim();
    }
}
