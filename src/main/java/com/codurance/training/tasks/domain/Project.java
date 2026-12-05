package com.codurance.training.tasks.domain;

import com.codurance.training.tasks.record.SectionRecord;
import com.codurance.training.tasks.record.TaskRecord;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Project implements Iterable<Task> {
    private final ProjectName name;
    private final Map<TaskId, Task> tasks = new LinkedHashMap<>();

    public Project(ProjectName name) {
        this.name = name;
    }

    public ProjectName name() {
        return name;
    }

    public void add(Task task) {
        tasks.put(task.id(), task);
    }

    public void remove(TaskId id) {
        tasks.remove(id);
    }

    public Task findOrNull(TaskId id) {
        return tasks.get(id);
    }

    public SectionRecord toRecord() {
        List<TaskRecord> records = new ArrayList<>();
        for (Task task : tasks.values()) {
            records.add(task.toRecord());
        }
        return new SectionRecord(name.asText(), records);
    }

    @Override
    public Iterator<Task> iterator() {
        return tasks.values().iterator();
    }
}
