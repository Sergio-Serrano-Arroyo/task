package com.codurance.training.tasks.infrastructure.command;

import com.codurance.training.tasks.application.TaskManager;
import com.codurance.training.tasks.domain.TaskId;
import com.codurance.training.tasks.infrastructure.ConsoleMessages;

public final class DeleteCommand extends TaskIdCommand {
    private final TaskManager manager;

    public DeleteCommand(TaskManager manager, ConsoleMessages messages) {
        super("delete", messages);
        this.manager = manager;
    }

    @Override
    void apply(TaskId id) {
        manager.delete(id);
    }
}
