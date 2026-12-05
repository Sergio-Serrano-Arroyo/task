package com.codurance.training.tasks.infrastructure.command;

import com.codurance.training.tasks.application.TaskManager;
import com.codurance.training.tasks.domain.view.ByProjectView;

public final class ShowCommand implements Command {
    private final TaskManager manager;

    public ShowCommand(TaskManager manager) {
        this.manager = manager;
    }

    @Override
    public void execute(String arguments) {
        manager.view(new ByProjectView());
    }
}
