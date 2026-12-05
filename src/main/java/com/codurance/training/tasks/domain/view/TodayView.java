package com.codurance.training.tasks.domain.view;

import com.codurance.training.tasks.domain.Day;
import com.codurance.training.tasks.domain.Deadline;
import com.codurance.training.tasks.domain.Project;
import com.codurance.training.tasks.domain.Projects;
import com.codurance.training.tasks.domain.Task;
import com.codurance.training.tasks.record.ListingRecord;
import com.codurance.training.tasks.record.SectionRecord;
import com.codurance.training.tasks.record.TaskRecord;
import java.util.ArrayList;
import java.util.List;

public final class TodayView implements View {
    private final Day today;

    public TodayView(Day today) {
        this.today = today;
    }

    @Override
    public ListingRecord arrange(Projects projects) {
        Deadline dueToday = new Deadline(today);
        List<TaskRecord> due = new ArrayList<>();
        for (Project project : projects) {
            for (Task task : project) {
                TaskRecord record = task.toRecord();
                if (!record.isDone() && task.deadline().equals(dueToday)) {
                    due.add(record);
                }
            }
        }
        List<SectionRecord> sections = new ArrayList<>();
        if (!due.isEmpty()) {
            sections.add(new SectionRecord(today.asText(), due));
        }
        return new ListingRecord(sections);
    }
}
