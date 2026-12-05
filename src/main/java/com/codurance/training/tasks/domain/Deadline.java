package com.codurance.training.tasks.domain;

import java.util.Objects;

public final class Deadline {
    private final Day day;

    public Deadline() {
        this.day = null;
    }

    public Deadline(Day day) {
        this.day = day;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Deadline && Objects.equals(day, ((Deadline) other).day);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(day);
    }
}
