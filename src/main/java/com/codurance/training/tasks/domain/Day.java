package com.codurance.training.tasks.domain;

import com.codurance.training.tasks.record.Text;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public final class Day implements Comparable<Day> {
    private final LocalDate date;

    public Day(String isoText) {
        try {
            this.date = LocalDate.parse(isoText);
        } catch (DateTimeParseException e) {
            throw new InvalidDayException();
        }
    }

    public Day(LocalDate date) {
        this.date = date;
    }

    public Text asText() {
        return new Text(date.toString());
    }

    @Override
    public int compareTo(Day other) {
        return date.compareTo(other.date);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Day && date.equals(((Day) other).date);
    }

    @Override
    public int hashCode() {
        return date.hashCode();
    }
}
