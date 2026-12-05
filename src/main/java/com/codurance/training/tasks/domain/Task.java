package com.codurance.training.tasks.domain;

import com.codurance.training.tasks.record.TaskRecord;

public final class Task {
    private final TaskId id;
    private final Description description;
    private final Day createdOn;
    private boolean done;
    private Deadline deadline = new Deadline();

    public Task(TaskId id, Description description, Day createdOn) {
        this.id = id;
        this.description = description;
        this.createdOn = createdOn;
        this.done = false;
    }

    public TaskId id() {
        return id;
    }

    public Day createdOn() {
        return createdOn;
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
