package com.codurance.training.tasks;

import com.codurance.training.tasks.domain.Day;
import com.codurance.training.tasks.domain.FixedCalendar;
import java.io.BufferedReader;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.PrintWriter;
import org.junit.Test;

import static java.lang.System.lineSeparator;
import static org.junit.Assert.assertEquals;

public final class ApplicationTest {

    private String run(String... commands) {
        StringBuilder input = new StringBuilder();
        for (String command : commands) {
            input.append(command).append(lineSeparator());
        }
        input.append("quit").append(lineSeparator());
        StringWriter output = new StringWriter();
        PrintWriter writer = new PrintWriter(output);
        new TaskList(new BufferedReader(new StringReader(input.toString())), writer,
                new FixedCalendar(new Day("2026-12-05"))).run();
        writer.flush();
        return output.toString();
    }

    private String runWithoutPrompts(String... commands) {
        return run(commands).replace("> ", "");
    }

    private String lines(String... lines) {
        StringBuilder text = new StringBuilder();
        for (String line : lines) {
            text.append(line).append(lineSeparator());
        }
        return text.toString();
    }

    @Test
    public void showsThePromptBeforeEachCommandAndAfterTheLastOne() {
        assertEquals("> > > ", run("show", "show"));
    }

    @Test
    public void showsNothingWhenThereAreNoProjects() {
        assertEquals("", runWithoutPrompts("show"));
    }

    @Test
    public void showsProjectsWithTheirTasks() {
        String output = runWithoutPrompts(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "add task secrets Destroy all humans.",
                "add project training",
                "add task training Four Elements of Simple Design",
                "add task training SOLID",
                "add task training Coupling and Cohesion",
                "show");
        assertEquals(lines(
                "secrets",
                "    [ ] 1: Eat more donuts.",
                "    [ ] 2: Destroy all humans.",
                "",
                "training",
                "    [ ] 3: Four Elements of Simple Design",
                "    [ ] 4: SOLID",
                "    [ ] 5: Coupling and Cohesion",
                ""), output);
    }

    @Test
    public void showsAProjectWithoutTasks() {
        assertEquals(lines("secrets", ""), runWithoutPrompts("add project secrets", "show"));
    }

    @Test
    public void checksAndUnchecksATask() {
        String output = runWithoutPrompts(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "check 1",
                "show",
                "uncheck 1",
                "show");
        assertEquals(lines(
                "secrets",
                "    [x] 1: Eat more donuts.",
                "",
                "secrets",
                "    [ ] 1: Eat more donuts.",
                ""), output);
    }

    @Test
    public void checksATaskOfAnyProject() {
        String output = runWithoutPrompts(
                "add project one",
                "add project two",
                "add task one A",
                "add task two B",
                "check 2",
                "show");
        assertEquals(lines(
                "one",
                "    [ ] 1: A",
                "",
                "two",
                "    [x] 2: B",
                ""), output);
    }

    @Test
    public void reportsAnUnknownTaskWhenChecking() {
        assertEquals(lines("Could not find a task with an ID of 99."), runWithoutPrompts("check 99"));
    }

    @Test
    public void reportsAnUnknownTaskWhenUnchecking() {
        assertEquals(lines("Could not find a task with an ID of 7."), runWithoutPrompts("uncheck 7"));
    }

    @Test
    public void reportsAnUnknownProjectWhenAddingATask() {
        assertEquals(lines("Could not find a project with the name \"nope\"."),
                runWithoutPrompts("add task nope Something"));
    }

    @Test
    public void doesNotConsumeAnIdWhenTheProjectDoesNotExist() {
        String output = runWithoutPrompts(
                "add task nope Something",
                "add project secrets",
                "add task secrets Eat more donuts.",
                "show");
        assertEquals(lines(
                "Could not find a project with the name \"nope\".",
                "secrets",
                "    [ ] 1: Eat more donuts.",
                ""), output);
    }

    @Test
    public void reportsAnUnknownCommand() {
        assertEquals(lines("I don't know what the command \"foo\" is."), runWithoutPrompts("foo"));
    }

    @Test
    public void showsTheHelp() {
        assertEquals("> " + lines(
                "Commands:",
                "  show",
                "  add project <project name>",
                "  add task <project name> <task description>",
                "  check <task ID>",
                "  uncheck <task ID>",
                "  deadline <task ID> <date>",
                "  today",
                "") + "> ", run("help"));
    }

    @Test
    public void assignsADeadlineToAnExistingTaskWithoutPrintingAnything() {
        String output = runWithoutPrompts(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "deadline 1 2026-12-24");
        assertEquals("", output);
    }

    @Test
    public void reportsAnUnknownTaskWhenAssigningADeadline() {
        assertEquals(lines("Could not find a task with an ID of 5."), runWithoutPrompts("deadline 5 2026-12-24"));
    }

    @Test
    public void reportsAnInvalidDate() {
        String output = runWithoutPrompts(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "deadline 1 tomorrow",
                "deadline 1 2026-02-30");
        assertEquals(lines(
                "Invalid date \"tomorrow\". Use the format yyyy-MM-dd.",
                "Invalid date \"2026-02-30\". Use the format yyyy-MM-dd."), output);
    }

    @Test
    public void reportsAnInvalidTaskIdWhenAssigningADeadline() {
        assertEquals(lines("Invalid task ID \"abc\". IDs must be numbers."), runWithoutPrompts("deadline abc 2026-12-24"));
    }

    @Test
    public void reportsMissingArgumentsWhenAssigningADeadline() {
        assertEquals(lines(
                "Missing arguments for the command \"deadline\".",
                "Missing arguments for the command \"deadline\"."), runWithoutPrompts("deadline", "deadline 1"));
    }

    @Test
    public void todayShowsThePendingTasksWhoseDeadlineIsToday() {
        String output = runWithoutPrompts(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "add task secrets Destroy all humans.",
                "add task secrets Sleep.",
                "add task secrets Dream.",
                "deadline 1 2026-12-05",
                "deadline 2 2026-12-06",
                "deadline 3 2026-12-05",
                "check 3",
                "today");
        assertEquals(lines(
                "2026-12-05",
                "    [ ] 1: Eat more donuts.",
                ""), output);
    }

    @Test
    public void todayShowsTasksOfSeveralProjects() {
        String output = runWithoutPrompts(
                "add project one",
                "add project two",
                "add task one A",
                "add task two B",
                "deadline 2 2026-12-05",
                "deadline 1 2026-12-05",
                "today");
        assertEquals(lines(
                "2026-12-05",
                "    [ ] 1: A",
                "    [ ] 2: B",
                ""), output);
    }

    @Test
    public void todayShowsNothingWhenNoTaskIsDueToday() {
        String output = runWithoutPrompts(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "deadline 1 2026-12-06",
                "today");
        assertEquals("", output);
    }
}
