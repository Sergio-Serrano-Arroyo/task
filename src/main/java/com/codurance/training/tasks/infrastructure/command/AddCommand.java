package com.codurance.training.tasks.infrastructure.command;

import com.codurance.training.tasks.application.TaskManager;
import com.codurance.training.tasks.domain.Description;
import com.codurance.training.tasks.domain.InvalidTaskIdException;
import com.codurance.training.tasks.domain.ProjectName;
import com.codurance.training.tasks.domain.TaskId;
import com.codurance.training.tasks.infrastructure.ConsoleMessages;

public final class AddCommand implements Command {
    private static final String ID_OPTION = "--id";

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
        String projectName = projectTask.part(0);
        String taskText = projectTask.part(1);
        if (projectName.isEmpty() || taskText.isEmpty()) {
            messages.missingArguments("add task");
        } else if (taskText.equals(ID_OPTION) || taskText.startsWith(ID_OPTION + " ")) {
            addTaskWithId(new ProjectName(projectName), taskText.substring(ID_OPTION.length()).trim());
        } else {
            manager.addTask(new ProjectName(projectName), new Description(taskText));
        }
    }

    private void addTaskWithId(ProjectName projectName, String arguments) {
        Arguments idDescription = new Arguments(arguments, 2);
        String idText = idDescription.part(0);
        String descriptionText = idDescription.part(1);
        if (idText.isEmpty() || descriptionText.isEmpty()) {
            messages.missingArguments("add task");
        } else {
            try {
                manager.addTask(projectName, new TaskId(idText), new Description(descriptionText));
            } catch (InvalidTaskIdException e) {
                messages.invalidTaskId(idText);
            }
        }
    }
}
