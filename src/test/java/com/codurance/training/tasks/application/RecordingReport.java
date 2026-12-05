package com.codurance.training.tasks.application;

import com.codurance.training.tasks.domain.ProjectName;
import com.codurance.training.tasks.domain.TaskId;
import com.codurance.training.tasks.record.ListingRecord;
import java.util.ArrayList;
import java.util.List;

public final class RecordingReport implements Report {
    private final List<String> events = new ArrayList<>();
    private ListingRecord lastListing;

    @Override
    public void projectNotFound(ProjectName name) {
        events.add("projectNotFound:" + name.asText().value());
    }

    @Override
    public void taskNotFound(TaskId id) {
        events.add("taskNotFound:" + id.asText().value());
    }

    @Override
    public void duplicatedTaskId(TaskId id) {
        events.add("duplicatedTaskId:" + id.asText().value());
    }

    @Override
    public void listing(ListingRecord listing) {
        events.add("listing");
        lastListing = listing;
    }

    public List<String> events() {
        return events;
    }

    public ListingRecord lastListing() {
        return lastListing;
    }
}
