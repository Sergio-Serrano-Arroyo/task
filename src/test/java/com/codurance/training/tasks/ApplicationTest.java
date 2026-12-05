package com.codurance.training.tasks;

import com.codurance.training.tasks.domain.Calendar;
import com.codurance.training.tasks.domain.Day;
import com.codurance.training.tasks.domain.FixedCalendar;
import com.codurance.training.tasks.domain.SequenceCalendar;
import java.io.BufferedReader;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.PrintWriter;
import org.junit.Test;

import static java.lang.System.lineSeparator;
import static org.junit.Assert.assertEquals;

public final class ApplicationTest {

    private String run(String... commands) {
        return runWith(new FixedCalendar(new Day("2026-12-05")), commands);
    }

    private String runWith(Calendar calendar, String... commands) {
        StringBuilder input = new StringBuilder();
        for (String command : commands) {
            input.append(command).append(lineSeparator());
        }
        input.append("quit").append(lineSeparator());
        StringWriter output = new StringWriter();
        PrintWriter writer = new PrintWriter(output);
        new TaskList(new BufferedReader(new StringReader(input.toString())), writer, calendar).run();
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
        assertEquals("> > > ", run("view by project", "view by project"));
    }

    @Test
    public void showsNothingWhenThereAreNoProjects() {
        assertEquals("", runWithoutPrompts("view by project"));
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
                "view by project");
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
        assertEquals(lines("secrets", ""), runWithoutPrompts("add project secrets", "view by project"));
    }

    @Test
    public void checksAndUnchecksATask() {
        String output = runWithoutPrompts(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "check 1",
                "view by project",
                "uncheck 1",
                "view by project");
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
                "view by project");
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
                "view by project");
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
                "  view by project",
                "  view by date",
                "  view by deadline",
                "  add project <project name>",
                "  add task <project name> [--id <task ID>] <task description>",
                "  check <task ID>",
                "  uncheck <task ID>",
                "  deadline <task ID> <date>",
                "  today",
                "  delete <task ID>",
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
        assertEquals(lines("Invalid task ID \"do-nuts\". IDs may only contain letters and digits."), runWithoutPrompts("deadline do-nuts 2026-12-24"));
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

    @Test
    public void usesACustomIdInAllTheCommands() {
        String output = runWithoutPrompts(
                "add project secrets",
                "add task secrets --id donuts Eat more donuts.",
                "deadline donuts 2026-12-05",
                "check donuts",
                "view by project",
                "uncheck donuts",
                "today");
        assertEquals(lines(
                "secrets",
                "    [x] donuts: Eat more donuts.",
                "",
                "2026-12-05",
                "    [ ] donuts: Eat more donuts.",
                ""), output);
    }

    @Test
    public void automaticIdsSkipTheOnesAlreadyInUse() {
        String output = runWithoutPrompts(
                "add project secrets",
                "add task secrets --id 1 Eat more donuts.",
                "add task secrets Destroy all humans.",
                "view by project");
        assertEquals(lines(
                "secrets",
                "    [ ] 1: Eat more donuts.",
                "    [ ] 2: Destroy all humans.",
                ""), output);
    }

    @Test
    public void rejectsACustomIdAlreadyInUse() {
        String output = runWithoutPrompts(
                "add project one",
                "add project two",
                "add task one --id donuts A",
                "add task two --id donuts B",
                "add task two C",
                "add task two E",
                "add task two --id 2 D");
        assertEquals(lines(
                "A task with the ID \"donuts\" already exists.",
                "A task with the ID \"2\" already exists."), output);
    }

    @Test
    public void rejectsACustomIdWithSpecialCharacters() {
        assertEquals(lines("Invalid task ID \"do-nuts\". IDs may only contain letters and digits."),
                runWithoutPrompts("add project secrets", "add task secrets --id do-nuts Eat more donuts."));
    }

    @Test
    public void reportsMissingArgumentsWhenAddingATaskWithAnId() {
        assertEquals(lines(
                "Missing arguments for the command \"add task\".",
                "Missing arguments for the command \"add task\"."),
                runWithoutPrompts("add project secrets", "add task secrets --id", "add task secrets --id donuts"));
    }

    @Test
    public void reportsAnUnknownProjectWhenAddingATaskWithAnId() {
        assertEquals(lines("Could not find a project with the name \"nope\"."),
                runWithoutPrompts("add task nope --id donuts Something"));
    }

    @Test
    public void reportsAnInvalidTaskIdWhenChecking() {
        assertEquals(lines("Invalid task ID \"do-nuts\". IDs may only contain letters and digits."),
                runWithoutPrompts("check do-nuts"));
    }

    @Test
    public void deletesATaskPermanently() {
        String output = runWithoutPrompts(
                "add project one",
                "add project two",
                "add task one A",
                "add task two B",
                "delete 1",
                "view by project",
                "check 1");
        assertEquals(lines(
                "one",
                "",
                "two",
                "    [ ] 2: B",
                "",
                "Could not find a task with an ID of 1."), output);
    }

    @Test
    public void deletesATaskWithACustomId() {
        String output = runWithoutPrompts(
                "add project secrets",
                "add task secrets --id donuts Eat more donuts.",
                "delete donuts",
                "view by project");
        assertEquals(lines("secrets", ""), output);
    }

    @Test
    public void aDeletedTaskDoesNotAppearInToday() {
        String output = runWithoutPrompts(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "deadline 1 2026-12-05",
                "delete 1",
                "today");
        assertEquals("", output);
    }

    @Test
    public void doesNotReuseTheIdOfADeletedTask() {
        String output = runWithoutPrompts(
                "add project secrets",
                "add task secrets A",
                "delete 1",
                "add task secrets B",
                "view by project");
        assertEquals(lines("secrets", "    [ ] 2: B", ""), output);
    }

    @Test
    public void reportsAnUnknownTaskWhenDeleting() {
        assertEquals(lines("Could not find a task with an ID of 4."), runWithoutPrompts("delete 4"));
    }

    @Test
    public void reportsAnInvalidTaskIdWhenDeleting() {
        assertEquals(lines("Invalid task ID \"do-nuts\". IDs may only contain letters and digits."),
                runWithoutPrompts("delete do-nuts"));
    }

    @Test
    public void reportsMissingArgumentsWhenDeleting() {
        assertEquals(lines("Missing arguments for the command \"delete\"."), runWithoutPrompts("delete"));
    }

    @Test
    public void theOldShowCommandDoesNotExistAnymore() {
        assertEquals(lines("I don't know what the command \"show\" is."), runWithoutPrompts("show"));
    }

    @Test
    public void reportsAnUnknownView() {
        assertEquals(lines(
                "I don't know what the view \"colour\" is.",
                "I don't know what the view \"project\" is."),
                runWithoutPrompts("view by colour", "view project"));
    }

    @Test
    public void reportsMissingArgumentsWhenViewing() {
        assertEquals(lines(
                "Missing arguments for the command \"view\".",
                "Missing arguments for the command \"view\"."),
                runWithoutPrompts("view", "view by"));
    }

    @Test
    public void viewByDateGroupsTheTasksByTheDayTheyWereCreated() {
        Calendar calendar = new SequenceCalendar("2026-12-03", "2026-12-01", "2026-12-03", "2026-12-01");
        String output = runWith(calendar,
                "add project one",
                "add project two",
                "add task one A",
                "add task one B",
                "add task two C",
                "add task two D",
                "check 3",
                "view by date").replace("> ", "");
        assertEquals(lines(
                "2026-12-01",
                "    [ ] 2: B",
                "    [ ] 4: D",
                "",
                "2026-12-03",
                "    [ ] 1: A",
                "    [x] 3: C",
                ""), output);
    }

    @Test
    public void viewByDeadlineGroupsTheTasksByDeadlineWithoutDeadlineLast() {
        String output = runWithoutPrompts(
                "add project one",
                "add project two",
                "add task one A",
                "add task one B",
                "add task two C",
                "add task two D",
                "deadline 1 2026-12-24",
                "deadline 3 2026-12-06",
                "deadline 4 2026-12-24",
                "view by deadline");
        assertEquals(lines(
                "2026-12-06",
                "    [ ] 3: C",
                "",
                "2026-12-24",
                "    [ ] 1: A",
                "    [ ] 4: D",
                "",
                "No deadline",
                "    [ ] 2: B",
                ""), output);
    }

    @Test
    public void viewByDeadlineShowsTheNewDeadlineAfterChangingIt() {
        String output = runWithoutPrompts(
                "add project one",
                "add task one A",
                "deadline 1 2026-12-24",
                "deadline 1 2026-12-10",
                "view by deadline");
        assertEquals(lines("2026-12-10", "    [ ] 1: A", ""), output);
    }

    @Test
    public void viewsShowNothingWithoutTasks() {
        assertEquals("", runWithoutPrompts("view by date", "view by deadline"));
    }
}
