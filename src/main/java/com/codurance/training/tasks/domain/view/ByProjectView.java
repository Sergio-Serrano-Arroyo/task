package com.codurance.training.tasks.domain.view;

import com.codurance.training.tasks.domain.Project;
import com.codurance.training.tasks.domain.Projects;
import com.codurance.training.tasks.record.ListingRecord;
import com.codurance.training.tasks.record.SectionRecord;
import java.util.ArrayList;
import java.util.List;

public final class ByProjectView implements View {
    @Override
    public ListingRecord arrange(Projects projects) {
        List<SectionRecord> sections = new ArrayList<>();
        for (Project project : projects) {
            sections.add(project.toRecord());
        }
        return new ListingRecord(sections);
    }
}
