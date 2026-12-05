package com.codurance.training.tasks.domain;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

public final class TaskIdTest {

    @Test
    public void twoIdsWithTheSameValueAreEqual() {
        assertEquals(new TaskId("12"), new TaskId("12"));
        assertEquals(new TaskId("12").hashCode(), new TaskId("12").hashCode());
    }

    @Test
    public void twoIdsWithDifferentValuesAreNotEqual() {
        assertNotEquals(new TaskId("12"), new TaskId("13"));
    }

    @Test
    public void exposesItsValueAsText() {
        assertEquals("12", new TaskId("12").asText().value());
    }

    @Test(expected = InvalidTaskIdException.class)
    public void rejectsAnEmptyId() {
        new TaskId("");
    }

    @Test
    public void acceptsLettersAndDigits() {
        assertEquals("Donuts2", new TaskId("Donuts2").asText().value());
    }

    @Test(expected = InvalidTaskIdException.class)
    public void rejectsSpaces() {
        new TaskId("eat donuts");
    }

    @Test(expected = InvalidTaskIdException.class)
    public void rejectsSpecialCharacters() {
        new TaskId("eat-donuts");
    }
}
