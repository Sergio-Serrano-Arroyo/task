package com.codurance.training.tasks.domain;

import com.codurance.training.tasks.record.TaskRecord;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class ProjectsTest {
    private Projects projects;

    @Before
    public void createProjects() {
        projects = new Projects();
        projects.add(new Project(new ProjectName("secrets")));
        projects.add(new Project(new ProjectName("training")));
    }

    private TaskRecord onlyTaskOf(String projectName) {
        TaskRecord found = null;
        for (Project project : projects) {
            if (project.name().equals(new ProjectName(projectName))) {
                found = project.toRecord().tasks().get(0);
            }
        }
        return found;
    }

    @Test
    public void givesSequentialIdsAcrossProjects() {
        projects.addTask(new ProjectName("secrets"), new Description("Eat more donuts."), new Day("2026-12-01"));
        projects.addTask(new ProjectName("training"), new Description("SOLID"), new Day("2026-12-01"));
        assertEquals("1", onlyTaskOf("secrets").id().value());
        assertEquals("2", onlyTaskOf("training").id().value());
    }

    @Test(expected = ProjectNotFoundException.class)
    public void rejectsATaskForAnUnknownProject() {
        projects.addTask(new ProjectName("nope"), new Description("Something"), new Day("2026-12-01"));
    }

    @Test
    public void doesNotConsumeAnIdWhenTheProjectIsUnknown() {
        try {
            projects.addTask(new ProjectName("nope"), new Description("Something"), new Day("2026-12-01"));
        } catch (ProjectNotFoundException e) {
            projects.addTask(new ProjectName("secrets"), new Description("Eat more donuts."), new Day("2026-12-01"));
        }
        assertEquals("1", onlyTaskOf("secrets").id().value());
    }

    @Test
    public void checksAndUnchecksATask() {
        projects.addTask(new ProjectName("secrets"), new Description("Eat more donuts."), new Day("2026-12-01"));
        projects.check(new TaskId("1"));
        assertTrue(onlyTaskOf("secrets").isDone());
        projects.uncheck(new TaskId("1"));
        assertFalse(onlyTaskOf("secrets").isDone());
    }

    @Test(expected = TaskNotFoundException.class)
    public void rejectsCheckingAnUnknownTask() {
        projects.check(new TaskId("9"));
    }

    @Test(expected = TaskNotFoundException.class)
    public void rejectsUncheckingAnUnknownTask() {
        projects.uncheck(new TaskId("9"));
    }

    @Test
    public void aTaskHasNoDeadlineAtFirst() {
        projects.addTask(new ProjectName("secrets"), new Description("Eat more donuts."), new Day("2026-12-01"));
        assertEquals(new Deadline(), taskNamed("secrets", "1").deadline());
    }

    @Test
    public void assignsADeadlineToATask() {
        projects.addTask(new ProjectName("secrets"), new Description("Eat more donuts."), new Day("2026-12-01"));
        projects.assignDeadline(new TaskId("1"), new Deadline(new Day("2026-12-24")));
        assertEquals(new Deadline(new Day("2026-12-24")), taskNamed("secrets", "1").deadline());
    }

    @Test(expected = TaskNotFoundException.class)
    public void rejectsAssigningADeadlineToAnUnknownTask() {
        projects.assignDeadline(new TaskId("9"), new Deadline(new Day("2026-12-24")));
    }

    private Task taskNamed(String projectName, String id) {
        Task found = null;
        for (Project project : projects) {
            if (project.name().equals(new ProjectName(projectName))) {
                found = project.findOrNull(new TaskId(id));
            }
        }
        return found;
    }

    @Test
    public void addsATaskWithACustomId() {
        projects.addTask(new ProjectName("secrets"), new TaskId("donuts"), new Description("Eat more donuts."), new Day("2026-12-01"));
        assertEquals("donuts", onlyTaskOf("secrets").id().value());
    }

    @Test(expected = DuplicateTaskIdException.class)
    public void rejectsACustomIdAlreadyUsedInAnotherProject() {
        projects.addTask(new ProjectName("secrets"), new TaskId("donuts"), new Description("Eat more donuts."), new Day("2026-12-01"));
        projects.addTask(new ProjectName("training"), new TaskId("donuts"), new Description("SOLID"), new Day("2026-12-01"));
    }

    @Test(expected = DuplicateTaskIdException.class)
    public void rejectsACustomIdAlreadyGivenAutomatically() {
        projects.addTask(new ProjectName("secrets"), new Description("Eat more donuts."), new Day("2026-12-01"));
        projects.addTask(new ProjectName("training"), new TaskId("1"), new Description("SOLID"), new Day("2026-12-01"));
    }

    @Test(expected = ProjectNotFoundException.class)
    public void rejectsACustomIdTaskForAnUnknownProject() {
        projects.addTask(new ProjectName("nope"), new TaskId("donuts"), new Description("Eat more donuts."), new Day("2026-12-01"));
    }

    @Test
    public void automaticIdsSkipTheCustomOnes() {
        projects.addTask(new ProjectName("secrets"), new TaskId("1"), new Description("Eat more donuts."), new Day("2026-12-01"));
        projects.addTask(new ProjectName("training"), new Description("SOLID"), new Day("2026-12-01"));
        assertEquals("2", onlyTaskOf("training").id().value());
    }

    @Test
    public void deletesATask() {
        projects.addTask(new ProjectName("secrets"), new Description("Eat more donuts."), new Day("2026-12-01"));
        projects.delete(new TaskId("1"));
        assertEquals(0, projects.iterator().next().toRecord().tasks().size());
    }

    @Test(expected = TaskNotFoundException.class)
    public void rejectsDeletingAnUnknownTask() {
        projects.delete(new TaskId("9"));
    }

    @Test(expected = TaskNotFoundException.class)
    public void aDeletedTaskCannotBeCheckedAnymore() {
        projects.addTask(new ProjectName("secrets"), new Description("Eat more donuts."), new Day("2026-12-01"));
        projects.delete(new TaskId("1"));
        projects.check(new TaskId("1"));
    }

    @Test
    public void aDeletedIdCanBeUsedAgainAsCustomId() {
        projects.addTask(new ProjectName("secrets"), new TaskId("donuts"), new Description("Eat more donuts."), new Day("2026-12-01"));
        projects.delete(new TaskId("donuts"));
        projects.addTask(new ProjectName("secrets"), new TaskId("donuts"), new Description("Again"), new Day("2026-12-01"));
        assertEquals("Again", projects.iterator().next().toRecord().tasks().get(0).description().value());
    }

    @Test
    public void rememberTheDayEachTaskWasCreated() {
        projects.addTask(new ProjectName("secrets"), new Description("Eat more donuts."), new Day("2026-12-03"));
        assertEquals(new Day("2026-12-03"), taskNamed("secrets", "1").createdOn());
    }
}
