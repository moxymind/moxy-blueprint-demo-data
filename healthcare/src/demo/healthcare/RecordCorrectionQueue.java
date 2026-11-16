package demo.healthcare;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * In-memory review notes for the MDT-87 and MDT-92 locked-record gap.
 * It neither changes a record nor implements an authorized correction process.
 */
public final class RecordCorrectionQueue {
    public enum Status {
        REQUESTED, REVIEWED, NEEDS_MORE_INFORMATION
    }

    public static final class Request {
        private final String requestId;
        private final String recordId;
        private final String reason;
        private final String requester;
        private final Instant requestedAt;
        private Status status;
        private String reviewer;
        private String reviewNote;

        private Request(String requestId, String recordId, String reason,
                        String requester, Instant requestedAt) {
            this.requestId = requireText(requestId, "Request ID");
            this.recordId = requireText(recordId, "Record ID");
            this.reason = requireText(reason, "Reason");
            this.requester = requireText(requester, "Requester");
            this.requestedAt = Objects.requireNonNull(requestedAt, "Request time");
            this.status = Status.REQUESTED;
        }

        public String requestId() {
            return requestId;
        }

        public String recordId() {
            return recordId;
        }

        public String reason() {
            return reason;
        }

        public String requester() {
            return requester;
        }

        public Instant requestedAt() {
            return requestedAt;
        }

        public Status status() {
            return status;
        }

        public String reviewer() {
            return reviewer;
        }

        public String reviewNote() {
            return reviewNote;
        }
    }

    private final List<Request> requests = new ArrayList<>();

    public Request submit(String requestId, String recordId, String reason,
                          String requester, Instant requestedAt) {
        Request request = new Request(requestId, recordId, reason, requester, requestedAt);
        for (Request existing : requests) {
            if (existing.requestId().equals(request.requestId())) {
                throw new IllegalArgumentException("Duplicate request ID");
            }
        }
        requests.add(request);
        return request;
    }

    public void review(String requestId, String reviewer, String note, boolean needsInformation) {
        Request request = find(requestId);
        String checkedReviewer = requireText(reviewer, "Reviewer");
        String checkedNote = requireText(note, "Review note");
        request.reviewer = checkedReviewer;
        request.reviewNote = checkedNote;
        request.status = needsInformation ? Status.NEEDS_MORE_INFORMATION : Status.REVIEWED;
    }

    public List<Request> requestsFor(String recordId) {
        String checkedId = requireText(recordId, "Record ID");
        List<Request> result = new ArrayList<>();
        for (Request request : requests) {
            if (request.recordId().equals(checkedId)) {
                result.add(request);
            }
        }
        return Collections.unmodifiableList(result);
    }

    public List<Request> pendingReviews() {
        List<Request> pending = new ArrayList<>();
        for (Request request : requests) {
            if (request.status() != Status.REVIEWED) {
                pending.add(request);
            }
        }
        return Collections.unmodifiableList(pending);
    }

    public List<String> followUp(String requestId) {
        Request request = find(requestId);
        List<String> steps = new ArrayList<>();
        steps.add("Confirm the record remains locked: " + request.recordId());
        steps.add("Review the stated reason: " + request.reason());
        if (request.status() == Status.REQUESTED) {
            steps.add("Assign a reviewer");
        } else if (request.status() == Status.NEEDS_MORE_INFORMATION) {
            steps.add("Request missing evidence from " + request.requester());
        } else {
            steps.add("Record the separate authorized correction outcome");
        }
        steps.add("Reconcile outstanding billing independently");
        return Collections.unmodifiableList(steps);
    }

    public String reviewSummary(String requestId) {
        Request request = find(requestId);
        String summary = request.requestId() + " | " + request.status();
        if (request.reviewer() == null) {
            return summary + " | no reviewer recorded";
        }
        if (request.status() == Status.NEEDS_MORE_INFORMATION) {
            summary += " | follow-up required";
        }
        summary += " | requested at " + request.requestedAt();
        return summary + " | " + request.reviewer() + " | " + request.reviewNote();
    }

    public void applyCorrection(String requestId) {
        find(requestId);
        throw new UnsupportedOperationException("Authorized correction integration is not implemented");
    }

    private Request find(String requestId) {
        String checkedId = requireText(requestId, "Request ID");
        for (Request request : requests) {
            if (request.requestId().equals(checkedId)) {
                return request;
            }
        }
        throw new IllegalArgumentException("Unknown request ID: " + checkedId);
    }

    private static String requireText(String value, String name) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(name + " is required");
        }
        return value.trim();
    }
}
