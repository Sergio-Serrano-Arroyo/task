package com.codurance.training.tasks.infrastructure;

import com.codurance.training.tasks.domain.Calendar;
import com.codurance.training.tasks.domain.Day;
import java.time.Clock;
import java.time.LocalDate;

public final class SystemCalendar implements Calendar {
    private final Clock clock;

    public SystemCalendar(Clock clock) {
        this.clock = clock;
    }

    @Override
    public Day today() {
        return new Day(LocalDate.now(clock));
    }
}
