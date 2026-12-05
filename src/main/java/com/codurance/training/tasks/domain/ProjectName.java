package com.codurance.training.tasks.domain;

import com.codurance.training.tasks.record.Text;

public final class ProjectName {
    private final String value;

    public ProjectName(String value) {
        this.value = value;
    }

    public Text asText() {
        return new Text(value);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof ProjectName && value.equals(((ProjectName) other).value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }
}
