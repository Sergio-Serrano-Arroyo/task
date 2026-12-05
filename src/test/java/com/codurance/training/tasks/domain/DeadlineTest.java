package com.codurance.training.tasks.domain;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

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
}
