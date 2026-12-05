package com.codurance.training.tasks.record;

import java.util.List;

public final class ListingRecord {
    private final List<SectionRecord> sections;

    public ListingRecord(List<SectionRecord> sections) {
        this.sections = sections;
    }

    public List<SectionRecord> sections() {
        return sections;
    }
}
