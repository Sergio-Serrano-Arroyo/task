package com.codurance.training.tasks.application;

import com.codurance.training.tasks.domain.Day;
import com.codurance.training.tasks.domain.Deadline;
import com.codurance.training.tasks.domain.Description;
import com.codurance.training.tasks.domain.FixedCalendar;
import com.codurance.training.tasks.domain.ProjectName;
import com.codurance.training.tasks.domain.TaskId;
import com.codurance.training.tasks.domain.view.ByProjectView;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public final class TaskManagerTest {
    private RecordingReport report;
    private TaskManager manager;

    @Before
    public void createManager() {
        report = new RecordingReport();
        manager = new TaskManager(report, new FixedCalendar(new Day("2026-12-05")));
    }

    @Test
    public void reportsAnUnknownProjectWhenAddingATask() {
        manager.addTask(new ProjectName("nope"), new Description("Something"));
        assertEquals("projectNotFound:nope", report.events().get(0));
    }

    @Test
    public void reportsAnUnknownTaskWhenChecking() {
        manager.check(new TaskId("5"));
        assertEquals("taskNotFound:5", report.events().get(0));
    }

    @Test
    public void reportsAnUnknownTaskWhenUnchecking() {
        manager.uncheck(new TaskId("5"));
        assertEquals("taskNotFound:5", report.events().get(0));
    }

    @Test
    public void reportsTheListingOfTheRequestedView() {
        manager.addProject(new ProjectName("secrets"));
        manager.addTask(new ProjectName("secrets"), new Description("Eat more donuts."));
        manager.check(new TaskId("1"));
        manager.view(new ByProjectView());
        assertEquals("secrets", report.lastListing().sections().get(0).title().value());
        assertEquals("Eat more donuts.", report.lastListing().sections().get(0).tasks().get(0).description().value());
        assertEquals(true, report.lastListing().sections().get(0).tasks().get(0).isDone());
    }

    @Test
    public void reportsAnUnknownTaskWhenAssigningADeadline() {
        manager.assignDeadline(new TaskId("5"), new Deadline(new Day("2026-12-24")));
        assertEquals("taskNotFound:5", report.events().get(0));
    }

    @Test
    public void reportsNothingWhenTheDeadlineIsAssigned() {
        manager.addProject(new ProjectName("secrets"));
        manager.addTask(new ProjectName("secrets"), new Description("Eat more donuts."));
        manager.assignDeadline(new TaskId("1"), new Deadline(new Day("2026-12-24")));
        assertEquals(0, report.events().size());
    }

    @Test
    public void reportsTheTasksDueToday() {
        manager.addProject(new ProjectName("secrets"));
        manager.addTask(new ProjectName("secrets"), new Description("Eat more donuts."));
        manager.assignDeadline(new TaskId("1"), new Deadline(new Day("2026-12-05")));
        manager.today();
        assertEquals("2026-12-05", report.lastListing().sections().get(0).title().value());
        assertEquals("1", report.lastListing().sections().get(0).tasks().get(0).id().value());
    }

    @Test
    public void reportsADuplicatedTaskId() {
        manager.addProject(new ProjectName("secrets"));
        manager.addTask(new ProjectName("secrets"), new TaskId("donuts"), new Description("Eat more donuts."));
        manager.addTask(new ProjectName("secrets"), new TaskId("donuts"), new Description("Again"));
        assertEquals("duplicatedTaskId:donuts", report.events().get(0));
    }

    @Test
    public void reportsAnUnknownProjectWhenAddingATaskWithAnId() {
        manager.addTask(new ProjectName("nope"), new TaskId("donuts"), new Description("Something"));
        assertEquals("projectNotFound:nope", report.events().get(0));
    }

    @Test
    public void reportsAnUnknownTaskWhenDeleting() {
        manager.delete(new TaskId("5"));
        assertEquals("taskNotFound:5", report.events().get(0));
    }

    @Test
    public void deletedTasksDisappearFromTheView() {
        manager.addProject(new ProjectName("secrets"));
        manager.addTask(new ProjectName("secrets"), new Description("Eat more donuts."));
        manager.delete(new TaskId("1"));
        manager.view(new ByProjectView());
        assertEquals(0, report.lastListing().sections().get(0).tasks().size());
    }
}
