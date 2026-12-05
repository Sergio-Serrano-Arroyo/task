package com.codurance.training.tasks.application;

import com.codurance.training.tasks.domain.Deadline;
import com.codurance.training.tasks.domain.Description;
import com.codurance.training.tasks.domain.Project;
import com.codurance.training.tasks.domain.ProjectName;
import com.codurance.training.tasks.domain.ProjectNotFoundException;
import com.codurance.training.tasks.domain.Projects;
import com.codurance.training.tasks.domain.TaskId;
import com.codurance.training.tasks.domain.TaskNotFoundException;
import com.codurance.training.tasks.domain.view.View;

public final class TaskManager {
    private final Projects projects = new Projects();
    private final Report report;

    public TaskManager(Report report) {
        this.report = report;
    }

    public void addProject(ProjectName name) {
        projects.add(new Project(name));
    }

    public void addTask(ProjectName projectName, Description description) {
        try {
            projects.addTask(projectName, description);
        } catch (ProjectNotFoundException e) {
            report.projectNotFound(projectName);
        }
    }

    public void check(TaskId id) {
        try {
            projects.check(id);
        } catch (TaskNotFoundException e) {
            report.taskNotFound(id);
        }
    }

    public void uncheck(TaskId id) {
        try {
            projects.uncheck(id);
        } catch (TaskNotFoundException e) {
            report.taskNotFound(id);
        }
    }

    public void assignDeadline(TaskId id, Deadline deadline) {
        try {
            projects.assignDeadline(id, deadline);
        } catch (TaskNotFoundException e) {
            report.taskNotFound(id);
        }
    }

    public void view(View view) {
        report.listing(view.arrange(projects));
    }
}
