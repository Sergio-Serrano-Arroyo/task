package com.codurance.training.tasks.domain.view;

import com.codurance.training.tasks.domain.Deadline;
import com.codurance.training.tasks.domain.Project;
import com.codurance.training.tasks.domain.Projects;
import com.codurance.training.tasks.domain.Task;
import com.codurance.training.tasks.record.ListingRecord;
import com.codurance.training.tasks.record.SectionRecord;
import com.codurance.training.tasks.record.TaskRecord;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class ByDeadlineView implements View {
    @Override
    public ListingRecord arrange(Projects projects) {
        Map<Deadline, List<TaskRecord>> groups = new TreeMap<>();
        for (Project project : projects) {
            for (Task task : project) {
                List<TaskRecord> group = groups.get(task.deadline());
                if (group == null) {
                    group = new ArrayList<>();
                    groups.put(task.deadline(), group);
                }
                group.add(task.toRecord());
            }
        }
        List<SectionRecord> sections = new ArrayList<>();
        for (Map.Entry<Deadline, List<TaskRecord>> group : groups.entrySet()) {
            sections.add(new SectionRecord(group.getKey().asText(), group.getValue()));
        }
        return new ListingRecord(sections);
    }
}
