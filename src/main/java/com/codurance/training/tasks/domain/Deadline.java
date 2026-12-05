package com.codurance.training.tasks.domain;

import com.codurance.training.tasks.record.Text;
import java.util.Objects;

public final class Deadline implements Comparable<Deadline> {
    private final Day day;

    public Deadline() {
        this.day = null;
    }

    public Deadline(Day day) {
        this.day = day;
    }

    public Text asText() {
        return day == null ? new Text("No deadline") : day.asText();
    }

    @Override
    public int compareTo(Deadline other) {
        int result;
        if (day == null && other.day == null) {
            result = 0;
        } else if (day == null) {
            result = 1;
        } else if (other.day == null) {
            result = -1;
        } else {
            result = day.compareTo(other.day);
        }
        return result;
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
