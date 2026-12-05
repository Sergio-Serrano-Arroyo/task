package com.codurance.training.tasks.infrastructure.command;

import com.codurance.training.tasks.domain.InvalidTaskIdException;
import com.codurance.training.tasks.domain.TaskId;
import com.codurance.training.tasks.infrastructure.ConsoleMessages;

abstract class TaskIdCommand implements Command {
    private final String name;
    private final ConsoleMessages messages;

    TaskIdCommand(String name, ConsoleMessages messages) {
        this.name = name;
        this.messages = messages;
    }

    @Override
    public final void execute(String arguments) {
        if (arguments.isEmpty()) {
            messages.missingArguments(name);
        } else {
            try {
                apply(new TaskId(arguments));
            } catch (InvalidTaskIdException e) {
                messages.invalidTaskId(arguments);
            }
        }
    }

    abstract void apply(TaskId id);
}
