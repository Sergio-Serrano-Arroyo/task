package com.codurance.training.tasks.domain;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

public final class Projects implements Iterable<Project> {
    private final Map<ProjectName, Project> projects = new LinkedHashMap<>();
    private long lastId = 0;

    public void add(Project project) {
        projects.put(project.name(), project);
    }

    public void addTask(ProjectName projectName, Description description) {
        Project project = projectNamed(projectName);
        project.add(new Task(nextId(), description));
    }

    public void addTask(ProjectName projectName, TaskId id, Description description) {
        Project project = projectNamed(projectName);
        if (findOrNull(id) != null) {
            throw new DuplicateTaskIdException();
        }
        project.add(new Task(id, description));
    }

    public void check(TaskId id) {
        find(id).check();
    }

    public void uncheck(TaskId id) {
        find(id).uncheck();
    }

    public void assignDeadline(TaskId id, Deadline deadline) {
        find(id).assignDeadline(deadline);
    }

    @Override
    public Iterator<Project> iterator() {
        return projects.values().iterator();
    }

    private Project projectNamed(ProjectName name) {
        Project project = projects.get(name);
        if (project == null) {
            throw new ProjectNotFoundException();
        }
        return project;
    }

    private Task find(TaskId id) {
        Task found = findOrNull(id);
        if (found == null) {
            throw new TaskNotFoundException();
        }
        return found;
    }

    private Task findOrNull(TaskId id) {
        Task found = null;
        for (Project project : projects.values()) {
            Task candidate = project.findOrNull(id);
            if (candidate != null) {
                found = candidate;
            }
        }
        return found;
    }

    private TaskId nextId() {
        lastId++;
        TaskId candidate = new TaskId(String.valueOf(lastId));
        while (findOrNull(candidate) != null) {
            lastId++;
            candidate = new TaskId(String.valueOf(lastId));
        }
        return candidate;
    }
}
