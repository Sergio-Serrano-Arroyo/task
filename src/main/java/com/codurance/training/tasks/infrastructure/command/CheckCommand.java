package com.codurance.training.tasks.infrastructure.command;

import com.codurance.training.tasks.application.TaskManager;
import com.codurance.training.tasks.domain.TaskId;
import com.codurance.training.tasks.infrastructure.ConsoleMessages;

public final class CheckCommand extends TaskIdCommand {
    private final TaskManager manager;

    public CheckCommand(TaskManager manager, ConsoleMessages messages) {
        super("check", messages);
        this.manager = manager;
    }

    @Override
    void apply(TaskId id) {
        manager.check(id);
    }
}
