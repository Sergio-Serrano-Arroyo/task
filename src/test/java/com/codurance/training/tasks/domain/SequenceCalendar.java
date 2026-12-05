package com.codurance.training.tasks.domain;

public final class SequenceCalendar implements Calendar {
    private final Day[] days;
    private int next = 0;

    public SequenceCalendar(String... isoDays) {
        this.days = new Day[isoDays.length];
        for (int i = 0; i < isoDays.length; i++) {
            this.days[i] = new Day(isoDays[i]);
        }
    }

    @Override
    public Day today() {
        Day day = days[next];
        next++;
        return day;
    }
}
