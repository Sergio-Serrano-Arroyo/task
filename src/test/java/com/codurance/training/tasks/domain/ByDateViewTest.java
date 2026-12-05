package com.codurance.training.tasks.domain;

import com.codurance.training.tasks.domain.view.ByDateView;
import com.codurance.training.tasks.record.ListingRecord;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public final class ByDateViewTest {
    private Projects projects;

    @Before
    public void createProjects() {
        projects = new Projects();
        projects.add(new Project(new ProjectName("one")));
        projects.add(new Project(new ProjectName("two")));
    }

    @Test
    public void givesNoSectionsWithoutTasks() {
        assertEquals(0, new ByDateView().arrange(projects).sections().size());
    }

    @Test
    public void groupsTheTasksByCreationDayInChronologicalOrder() {
        projects.addTask(new ProjectName("one"), new Description("Late"), new Day("2026-12-10"));
        projects.addTask(new ProjectName("two"), new Description("Early"), new Day("2026-12-02"));
        projects.addTask(new ProjectName("one"), new Description("Also late"), new Day("2026-12-10"));
        ListingRecord listing = new ByDateView().arrange(projects);
        assertEquals(2, listing.sections().size());
        assertEquals("2026-12-02", listing.sections().get(0).title().value());
        assertEquals(1, listing.sections().get(0).tasks().size());
        assertEquals("2026-12-10", listing.sections().get(1).title().value());
        assertEquals(2, listing.sections().get(1).tasks().size());
        assertEquals("Late", listing.sections().get(1).tasks().get(0).description().value());
    }
}
