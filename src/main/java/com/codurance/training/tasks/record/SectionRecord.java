package com.codurance.training.tasks.record;

import java.util.List;

public final class SectionRecord {
    private final Text title;
    private final List<TaskRecord> tasks;

    public SectionRecord(Text title, List<TaskRecord> tasks) {
        this.title = title;
        this.tasks = tasks;
    }

    public Text title() {
        return title;
    }

    public List<TaskRecord> tasks() {
        return tasks;
    }
}
