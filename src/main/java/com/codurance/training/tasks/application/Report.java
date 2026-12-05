package com.codurance.training.tasks.application;

import com.codurance.training.tasks.domain.ProjectName;
import com.codurance.training.tasks.domain.TaskId;
import com.codurance.training.tasks.record.ListingRecord;

public interface Report {
    void projectNotFound(ProjectName name);

    void taskNotFound(TaskId id);

    void duplicatedTaskId(TaskId id);

    void listing(ListingRecord listing);
}
