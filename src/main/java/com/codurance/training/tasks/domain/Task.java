package com.codurance.training.tasks.domain;

import com.codurance.training.tasks.record.TaskRecord;

public final class Task {
    private final TaskId id;
    private final Description description;
    private boolean done;
    private Deadline deadline = new Deadline();

    public Task(TaskId id, Description description) {
        this.id = id;
        this.description = description;
        this.done = false;
    }

    public TaskId id() {
        return id;
    }

    public Deadline deadline() {
        return deadline;
    }

    public void assignDeadline(Deadline deadline) {
        this.deadline = deadline;
    }

    public void check() {
        done = true;
    }

    public void uncheck() {
        done = false;
    }

    public TaskRecord toRecord() {
        return new TaskRecord(id.asText(), description.asText(), done);
    }
}
