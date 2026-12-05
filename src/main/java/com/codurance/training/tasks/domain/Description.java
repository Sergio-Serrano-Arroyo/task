package com.codurance.training.tasks.domain;

import com.codurance.training.tasks.record.Text;

public final class Description {
    private final String value;

    public Description(String value) {
        this.value = value;
    }

    public Text asText() {
        return new Text(value);
    }
}
