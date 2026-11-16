package demo.healthcare;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * MDT-77 synthetic standard-ward task coordination behind a pilot flag.
 * Task completion never constitutes clinical approval or discharge completion.
 */
public final class AdministrativePilotBoard {
    public enum Pathway {
        STANDARD, EMERGENCY, TRANSFER
    }

    public enum State {
        OPEN, BLOCKED, COMPLETED
    }

    public static final class Task {
        private final String taskId;
        private final String description;
        private final String owner;
        private final Instant createdAt;
        private State state = State.OPEN;
        private String note;

        private Task(String taskId, String description, String owner, Instant createdAt) {
            this.taskId = requireText(taskId, "Task ID");
            this.description = requireText(description, "Description");
            this.owner = requireText(owner, "Owner");
            this.createdAt = Objects.requireNonNull(createdAt, "Creation time");
        }

        public String taskId() {
            return taskId;
        }

        public String description() {
            return description;
        }

        public String owner() {
            return owner;
        }

        public Instant createdAt() {
            return createdAt;
        }

        public State state() {
            return state;
        }

        public String note() {
            return note;
        }
    }

    private final boolean enabled;
    private final String pilotWard;
    private final List<Task> tasks = new ArrayList<>();

    public AdministrativePilotBoard(boolean enabled, String pilotWard) {
        this.enabled = enabled;
        this.pilotWard = requireText(pilotWard, "Pilot ward");
    }

    public boolean supports(String ward, Pathway pathway) {
        return enabled && pilotWard.equals(requireText(ward, "Ward"))
                && Objects.requireNonNull(pathway, "Pathway") == Pathway.STANDARD;
    }

    public Task addTask(String ward, Pathway pathway, String taskId, String description,
                        String owner, Instant createdAt) {
        if (!supports(ward, pathway)) {
            throw new IllegalStateException("Pilot is not enabled for this ward and pathway");
        }
        Task task = new Task(taskId, description, owner, createdAt);
        for (Task existing : tasks) {
            if (existing.taskId().equals(task.taskId())) {
                throw new IllegalArgumentException("Duplicate task ID");
            }
        }
        tasks.add(task);
        return task;
    }

    public void recordOutcome(String taskId, State state, String note) {
        Task task = find(taskId);
        State checkedState = Objects.requireNonNull(state, "State");
        String checkedNote = requireText(note, "Outcome note");
        task.state = checkedState;
        task.note = checkedNote;
    }

    public List<Task> tasksForOwner(String owner) {
        String checkedOwner = requireText(owner, "Owner");
        List<Task> result = new ArrayList<>();
        for (Task task : tasks) {
            if (task.owner().equals(checkedOwner)) {
                result.add(task);
            }
        }
        return Collections.unmodifiableList(result);
    }

    public List<Task> tasksInState(State state) {
        Objects.requireNonNull(state, "State");
        List<Task> result = new ArrayList<>();
        for (Task task : tasks) {
            if (task.state() == state) {
                result.add(task);
            }
        }
        return Collections.unmodifiableList(result);
    }

    public List<String> handoffQuestions() {
        List<String> questions = new ArrayList<>();
        if (!enabled) {
            questions.add("Pilot is disabled; do not coordinate tasks here");
        } else {
            questions.add("Confirm pilot scope for ward " + pilotWard);
        }
        if (tasksInState(State.OPEN).isEmpty()) {
            questions.add("No open tasks are recorded in this local board");
        } else {
            questions.add("Review owners and outstanding administrative work");
        }
        if (!tasksInState(State.BLOCKED).isEmpty()) {
            questions.add("Escalate blocked tasks to their owners");
        }
        questions.add("Review billing and exceptional pathways separately");
        questions.add("Do not infer clinical approval from task status");
        return Collections.unmodifiableList(questions);
    }

    public int outstandingCount() {
        int open = tasksInState(State.OPEN).size();
        int blocked = tasksInState(State.BLOCKED).size();
        if (!enabled && !tasks.isEmpty()) {
            throw new IllegalStateException("Disabled pilot has recorded tasks");
        }
        return open + blocked;
    }

    public void completeDischarge() {
        throw new UnsupportedOperationException("Administrative tasks do not complete discharges");
    }

    private Task find(String taskId) {
        String checkedId = requireText(taskId, "Task ID");
        for (Task task : tasks) {
            if (task.taskId().equals(checkedId)) {
                return task;
            }
        }
        throw new IllegalArgumentException("Unknown task ID: " + checkedId);
    }

    private static String requireText(String value, String name) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(name + " is required");
        }
        return value.trim();
    }
}
