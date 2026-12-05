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

    public void addTask(ProjectName projectName, Description description, Day createdOn) {
        Project project = projectNamed(projectName);
        project.add(new Task(nextId(), description, createdOn));
    }

    public void addTask(ProjectName projectName, TaskId id, Description description, Day createdOn) {
        Project project = projectNamed(projectName);
        if (ownerOrNull(id) != null) {
            throw new DuplicateTaskIdException();
        }
        project.add(new Task(id, description, createdOn));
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

    public void delete(TaskId id) {
        ownerOf(id).remove(id);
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
        return ownerOf(id).findOrNull(id);
    }

    private Project ownerOf(TaskId id) {
        Project owner = ownerOrNull(id);
        if (owner == null) {
            throw new TaskNotFoundException();
        }
        return owner;
    }

    private Project ownerOrNull(TaskId id) {
        Project owner = null;
        for (Project project : projects.values()) {
            if (project.findOrNull(id) != null) {
                owner = project;
            }
        }
        return owner;
    }

    private TaskId nextId() {
        lastId++;
        TaskId candidate = new TaskId(String.valueOf(lastId));
        while (ownerOrNull(candidate) != null) {
            lastId++;
            candidate = new TaskId(String.valueOf(lastId));
        }
        return candidate;
    }
}
