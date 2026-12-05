package com.codurance.training.tasks.infrastructure.command;

import com.codurance.training.tasks.application.TaskManager;
import com.codurance.training.tasks.domain.Day;
import com.codurance.training.tasks.domain.Deadline;
import com.codurance.training.tasks.domain.InvalidDayException;
import com.codurance.training.tasks.domain.InvalidTaskIdException;
import com.codurance.training.tasks.domain.TaskId;
import com.codurance.training.tasks.infrastructure.ConsoleMessages;

public final class DeadlineCommand implements Command {
    private final TaskManager manager;
    private final ConsoleMessages messages;

    public DeadlineCommand(TaskManager manager, ConsoleMessages messages) {
        this.manager = manager;
        this.messages = messages;
    }

    @Override
    public void execute(String arguments) {
        Arguments idDay = new Arguments(arguments, 2);
        String idText = idDay.part(0);
        String dayText = idDay.part(1);
        if (idText.isEmpty() || dayText.isEmpty()) {
            messages.missingArguments("deadline");
        } else {
            assign(idText, dayText);
        }
    }

    private void assign(String idText, String dayText) {
        try {
            TaskId id = new TaskId(idText);
            manager.assignDeadline(id, new Deadline(new Day(dayText)));
        } catch (InvalidTaskIdException e) {
            messages.invalidTaskId(idText);
        } catch (InvalidDayException e) {
            messages.invalidDay(dayText);
        }
    }
}
