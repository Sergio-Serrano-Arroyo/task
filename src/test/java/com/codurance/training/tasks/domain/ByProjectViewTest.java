package com.codurance.training.tasks.domain;

import com.codurance.training.tasks.domain.view.ByProjectView;
import com.codurance.training.tasks.record.ListingRecord;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public final class ByProjectViewTest {

    @Test
    public void givesOneSectionPerProjectInCreationOrder() {
        Projects projects = new Projects();
        projects.add(new Project(new ProjectName("secrets")));
        projects.add(new Project(new ProjectName("training")));
        projects.addTask(new ProjectName("training"), new Description("SOLID"), new Day("2026-12-01"));
        projects.addTask(new ProjectName("secrets"), new Description("Eat more donuts."), new Day("2026-12-01"));
        ListingRecord listing = new ByProjectView().arrange(projects);
        assertEquals(2, listing.sections().size());
        assertEquals("secrets", listing.sections().get(0).title().value());
        assertEquals("training", listing.sections().get(1).title().value());
        assertEquals("2", listing.sections().get(0).tasks().get(0).id().value());
        assertEquals("1", listing.sections().get(1).tasks().get(0).id().value());
    }

    @Test
    public void givesNoSectionsWithoutProjects() {
        assertEquals(0, new ByProjectView().arrange(new Projects()).sections().size());
    }
}
