package com.codurance.training.tasks.domain.view;

import com.codurance.training.tasks.domain.Projects;
import com.codurance.training.tasks.record.ListingRecord;

public interface View {
    ListingRecord arrange(Projects projects);
}
