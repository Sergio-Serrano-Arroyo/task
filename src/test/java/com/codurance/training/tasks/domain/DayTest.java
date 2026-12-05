package com.codurance.training.tasks.domain;

import java.time.LocalDate;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

public final class DayTest {

    @Test
    public void parsesAnIsoDate() {
        assertEquals("2026-12-24", new Day("2026-12-24").asText().value());
    }

    @Test
    public void twoDaysWithTheSameDateAreEqual() {
        assertEquals(new Day("2026-12-24"), new Day(LocalDate.of(2026, 12, 24)));
        assertEquals(new Day("2026-12-24").hashCode(), new Day(LocalDate.of(2026, 12, 24)).hashCode());
    }

    @Test
    public void twoDaysWithDifferentDatesAreNotEqual() {
        assertNotEquals(new Day("2026-12-24"), new Day("2026-12-25"));
    }

    @Test(expected = InvalidDayException.class)
    public void rejectsTextThatIsNotADate() {
        new Day("tomorrow");
    }

    @Test(expected = InvalidDayException.class)
    public void rejectsADateThatDoesNotExist() {
        new Day("2026-02-30");
    }

    @Test(expected = InvalidDayException.class)
    public void rejectsAnotherDateFormat() {
        new Day("24/12/2026");
    }
}
