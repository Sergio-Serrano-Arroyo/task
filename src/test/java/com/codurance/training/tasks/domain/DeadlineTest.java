package com.codurance.training.tasks.domain;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public final class DeadlineTest {

    @Test
    public void twoDeadlinesOnTheSameDayAreEqual() {
        assertEquals(new Deadline(new Day("2026-12-24")), new Deadline(new Day("2026-12-24")));
        assertEquals(new Deadline(new Day("2026-12-24")).hashCode(), new Deadline(new Day("2026-12-24")).hashCode());
    }

    @Test
    public void deadlinesOnDifferentDaysAreNotEqual() {
        assertNotEquals(new Deadline(new Day("2026-12-24")), new Deadline(new Day("2026-12-25")));
    }

    @Test
    public void aDeadlineIsNotEqualToNoDeadline() {
        assertNotEquals(new Deadline(new Day("2026-12-24")), new Deadline());
    }

    @Test
    public void noDeadlinesAreEqual() {
        assertEquals(new Deadline(), new Deadline());
        assertEquals(new Deadline().hashCode(), new Deadline().hashCode());
    }

    @Test
    public void exposesItsDayOrAnExplicitTextWhenThereIsNone() {
        assertEquals("2026-12-24", new Deadline(new Day("2026-12-24")).asText().value());
        assertEquals("No deadline", new Deadline().asText().value());
    }

    @Test
    public void ordersDeadlinesChronologicallyWithNoDeadlineLast() {
        Deadline early = new Deadline(new Day("2026-12-01"));
        Deadline late = new Deadline(new Day("2026-12-24"));
        assertTrue(early.compareTo(late) < 0);
        assertTrue(late.compareTo(early) > 0);
        assertTrue(late.compareTo(new Deadline()) < 0);
        assertTrue(new Deadline().compareTo(early) > 0);
        assertEquals(0, new Deadline().compareTo(new Deadline()));
        assertEquals(0, early.compareTo(new Deadline(new Day("2026-12-01"))));
    }
}
