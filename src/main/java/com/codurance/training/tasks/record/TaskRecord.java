package com.codurance.training.tasks.record;

public final class TaskRecord {
    private final Text id;
    private final Text description;
    private final boolean done;

    public TaskRecord(Text id, Text description, boolean done) {
        this.id = id;
        this.description = description;
        this.done = done;
    }

    public Text id() {
        return id;
    }

    public Text description() {
        return description;
    }

    public boolean isDone() {
        return done;
    }
}
