package com.codurance.training.tasks.application;

import com.codurance.training.tasks.domain.Calendar;
import com.codurance.training.tasks.domain.Deadline;
import com.codurance.training.tasks.domain.Description;
import com.codurance.training.tasks.domain.DuplicateTaskIdException;
import com.codurance.training.tasks.domain.Project;
import com.codurance.training.tasks.domain.ProjectName;
import com.codurance.training.tasks.domain.ProjectNotFoundException;
import com.codurance.training.tasks.domain.Projects;
import com.codurance.training.tasks.domain.TaskId;
import com.codurance.training.tasks.domain.TaskNotFoundException;
import com.codurance.training.tasks.domain.view.TodayView;
import com.codurance.training.tasks.domain.view.View;

public final class TaskManager {
    private final Projects projects = new Projects();
    private final Report report;
    private final Calendar calendar;

    public TaskManager(Report report, Calendar calendar) {
        this.report = report;
        this.calendar = calendar;
    }

    public void addProject(ProjectName name) {
        projects.add(new Project(name));
    }

    public void addTask(ProjectName projectName, Description description) {
        try {
            projects.addTask(projectName, description, calendar.today());
        } catch (ProjectNotFoundException e) {
            report.projectNotFound(projectName);
        }
    }

    public void addTask(ProjectName projectName, TaskId id, Description description) {
        try {
            projects.addTask(projectName, id, description, calendar.today());
        } catch (ProjectNotFoundException e) {
            report.projectNotFound(projectName);
        } catch (DuplicateTaskIdException e) {
            report.duplicatedTaskId(id);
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

    public void delete(TaskId id) {
        try {
            projects.delete(id);
        } catch (TaskNotFoundException e) {
            report.taskNotFound(id);
        }
    }

    public void today() {
        view(new TodayView(calendar.today()));
    }

    public void view(View view) {
        report.listing(view.arrange(projects));
    }
}
