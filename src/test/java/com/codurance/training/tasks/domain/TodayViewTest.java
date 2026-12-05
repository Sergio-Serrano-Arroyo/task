package com.codurance.training.tasks.domain;

import com.codurance.training.tasks.domain.view.TodayView;
import com.codurance.training.tasks.record.ListingRecord;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public final class TodayViewTest {
    private Projects projects;
    private TodayView view;

    @Before
    public void createProjects() {
        projects = new Projects();
        projects.add(new Project(new ProjectName("secrets")));
        view = new TodayView(new Day("2026-12-05"));
    }

    private void addTask(String description, String deadline) {
        projects.addTask(new ProjectName("secrets"), new Description(description), new Day("2026-12-01"));
        if (!deadline.isEmpty()) {
            projects.assignDeadline(new TaskId(String.valueOf(count())), new Deadline(new Day(deadline)));
        }
    }

    private int count() {
        int count = 0;
        for (Project project : projects) {
            for (Task task : project) {
                count++;
            }
        }
        return count;
    }

    @Test
    public void givesTheTasksDueTodayInOneSectionTitledWithTheDay() {
        addTask("Today", "2026-12-05");
        ListingRecord listing = view.arrange(projects);
        assertEquals(1, listing.sections().size());
        assertEquals("2026-12-05", listing.sections().get(0).title().value());
        assertEquals("Today", listing.sections().get(0).tasks().get(0).description().value());
    }

    @Test
    public void ignoresTasksDueOnAnotherDayOrWithoutDeadline() {
        addTask("Tomorrow", "2026-12-06");
        addTask("Yesterday", "2026-12-04");
        addTask("Whenever", "");
        assertEquals(0, view.arrange(projects).sections().size());
    }

    @Test
    public void ignoresTasksAlreadyDone() {
        addTask("Done", "2026-12-05");
        projects.check(new TaskId("1"));
        assertEquals(0, view.arrange(projects).sections().size());
    }
}
