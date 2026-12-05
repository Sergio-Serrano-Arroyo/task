package com.codurance.training.tasks.infrastructure;

import com.codurance.training.tasks.application.Report;
import com.codurance.training.tasks.domain.ProjectName;
import com.codurance.training.tasks.domain.TaskId;
import com.codurance.training.tasks.record.ListingRecord;
import com.codurance.training.tasks.record.SectionRecord;
import com.codurance.training.tasks.record.TaskRecord;
import java.io.PrintWriter;

public final class ConsoleReport implements Report {
    private final PrintWriter out;

    public ConsoleReport(PrintWriter out) {
        this.out = out;
    }

    @Override
    public void projectNotFound(ProjectName name) {
        out.printf("Could not find a project with the name \"%s\".", name.asText().value());
        out.println();
    }

    @Override
    public void taskNotFound(TaskId id) {
        out.printf("Could not find a task with an ID of %s.", id.asText().value());
        out.println();
    }

    @Override
    public void duplicatedTaskId(TaskId id) {
        out.printf("A task with the ID \"%s\" already exists.", id.asText().value());
        out.println();
    }

    @Override
    public void listing(ListingRecord listing) {
        for (SectionRecord section : listing.sections()) {
            out.println(section.title().value());
            for (TaskRecord task : section.tasks()) {
                out.printf("    [%c] %s: %s%n", (task.isDone() ? 'x' : ' '), task.id().value(), task.description().value());
            }
            out.println();
        }
    }
}
