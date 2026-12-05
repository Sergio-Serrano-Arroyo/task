package com.codurance.training.tasks.infrastructure.command;

import com.codurance.training.tasks.application.TaskManager;

public final class TodayCommand implements Command {
    private final TaskManager manager;

    public TodayCommand(TaskManager manager) {
        this.manager = manager;
    }

    @Override
    public void execute(String arguments) {
        manager.today();
    }
}
