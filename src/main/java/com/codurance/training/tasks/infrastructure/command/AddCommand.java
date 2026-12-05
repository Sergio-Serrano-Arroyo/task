package com.codurance.training.tasks.infrastructure.command;

import com.codurance.training.tasks.application.TaskManager;
import com.codurance.training.tasks.domain.Description;
import com.codurance.training.tasks.domain.ProjectName;
import com.codurance.training.tasks.infrastructure.ConsoleMessages;

public final class AddCommand implements Command {
    private final TaskManager manager;
    private final ConsoleMessages messages;

    public AddCommand(TaskManager manager, ConsoleMessages messages) {
        this.manager = manager;
        this.messages = messages;
    }

    @Override
    public void execute(String arguments) {
        Arguments subcommandRest = new Arguments(arguments, 2);
        String subcommand = subcommandRest.part(0);
        String rest = subcommandRest.part(1);
        if (subcommand.equals("project")) {
            addProject(rest);
        } else if (subcommand.equals("task")) {
            addTask(rest);
        }
    }

    private void addProject(String name) {
        if (name.isEmpty()) {
            messages.missingArguments("add project");
        } else {
            manager.addProject(new ProjectName(name));
        }
    }

    private void addTask(String arguments) {
        Arguments projectTask = new Arguments(arguments, 2);
        if (projectTask.part(0).isEmpty() || projectTask.part(1).isEmpty()) {
            messages.missingArguments("add task");
        } else {
            manager.addTask(new ProjectName(projectTask.part(0)), new Description(projectTask.part(1)));
        }
    }
}
