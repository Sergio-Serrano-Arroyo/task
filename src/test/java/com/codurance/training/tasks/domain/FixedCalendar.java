package com.codurance.training.tasks.domain;

public final class FixedCalendar implements Calendar {
    private final Day today;

    public FixedCalendar(Day today) {
        this.today = today;
    }

    @Override
    public Day today() {
        return today;
    }
}
