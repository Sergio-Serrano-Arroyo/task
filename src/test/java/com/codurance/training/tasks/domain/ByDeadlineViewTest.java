package com.codurance.training.tasks.domain;

import com.codurance.training.tasks.domain.view.ByDeadlineView;
import com.codurance.training.tasks.record.ListingRecord;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public final class ByDeadlineViewTest {
    private Projects projects;

    @Before
    public void createProjects() {
        projects = new Projects();
        projects.add(new Project(new ProjectName("one")));
    }

    @Test
    public void givesNoSectionsWithoutTasks() {
        assertEquals(0, new ByDeadlineView().arrange(projects).sections().size());
    }

    @Test
    public void groupsTheTasksByDeadlineAndPutsTheOnesWithoutDeadlineLast() {
        projects.addTask(new ProjectName("one"), new Description("No rush"), new Day("2026-12-01"));
        projects.addTask(new ProjectName("one"), new Description("Later"), new Day("2026-12-01"));
        projects.addTask(new ProjectName("one"), new Description("Sooner"), new Day("2026-12-01"));
        projects.assignDeadline(new TaskId("2"), new Deadline(new Day("2026-12-24")));
        projects.assignDeadline(new TaskId("3"), new Deadline(new Day("2026-12-06")));
        ListingRecord listing = new ByDeadlineView().arrange(projects);
        assertEquals(3, listing.sections().size());
        assertEquals("2026-12-06", listing.sections().get(0).title().value());
        assertEquals("Sooner", listing.sections().get(0).tasks().get(0).description().value());
        assertEquals("2026-12-24", listing.sections().get(1).title().value());
        assertEquals("No deadline", listing.sections().get(2).title().value());
        assertEquals("No rush", listing.sections().get(2).tasks().get(0).description().value());
    }
}
