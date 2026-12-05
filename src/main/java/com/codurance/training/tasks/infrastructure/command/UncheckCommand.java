package com.codurance.training.tasks.infrastructure.command;

import com.codurance.training.tasks.application.TaskManager;
import com.codurance.training.tasks.domain.TaskId;
import com.codurance.training.tasks.infrastructure.ConsoleMessages;

public final class UncheckCommand extends TaskIdCommand {
    private final TaskManager manager;

    public UncheckCommand(TaskManager manager, ConsoleMessages messages) {
        super("uncheck", messages);
        this.manager = manager;
    }

    @Override
    void apply(TaskId id) {
        manager.uncheck(id);
    }
}
