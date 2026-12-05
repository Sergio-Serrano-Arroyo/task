package com.codurance.training.tasks.domain;

import com.codurance.training.tasks.record.Text;

public final class TaskId {
    private final String value;

    public TaskId(String value) {
        if (!value.matches("[A-Za-z0-9]+")) {
            throw new InvalidTaskIdException();
        }
        this.value = value;
    }

    public Text asText() {
        return new Text(value);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof TaskId && value.equals(((TaskId) other).value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }
}
