package com.codurance.training.tasks.infrastructure;

import com.codurance.training.tasks.application.TaskManager;
import com.codurance.training.tasks.domain.Description;
import com.codurance.training.tasks.domain.InvalidTaskIdException;
import com.codurance.training.tasks.domain.ProjectName;
import com.codurance.training.tasks.domain.TaskId;
import com.codurance.training.tasks.domain.view.ByProjectView;
import java.io.PrintWriter;

public final class CommandInterpreter {
    private final TaskManager manager;
    private final PrintWriter out;

    public CommandInterpreter(TaskManager manager, PrintWriter out) {
        this.manager = manager;
        this.out = out;
    }

    public void execute(String commandLine) {
        String[] commandRest = split(commandLine, 2);
        String command = commandRest[0];
        String rest = commandRest[1];
        if (command.equals("show")) {
            manager.view(new ByProjectView());
        } else if (command.equals("add")) {
            add(rest);
        } else if (command.equals("check")) {
            check(rest);
        } else if (command.equals("uncheck")) {
            uncheck(rest);
        } else if (command.equals("help")) {
            help();
        } else {
            error(command);
        }
    }

    private void add(String arguments) {
        String[] subcommandRest = split(arguments, 2);
        String subcommand = subcommandRest[0];
        String rest = subcommandRest[1];
        if (subcommand.equals("project")) {
            addProject(rest);
        } else if (subcommand.equals("task")) {
            addTask(rest);
        }
    }

    private void addProject(String name) {
        if (name.isEmpty()) {
            missingArguments("add project");
        } else {
            manager.addProject(new ProjectName(name));
        }
    }

    private void addTask(String arguments) {
        String[] projectTask = split(arguments, 2);
        if (projectTask[0].isEmpty() || projectTask[1].isEmpty()) {
            missingArguments("add task");
        } else {
            manager.addTask(new ProjectName(projectTask[0]), new Description(projectTask[1]));
        }
    }

    private void check(String idText) {
        if (idText.isEmpty()) {
            missingArguments("check");
        } else {
            try {
                manager.check(new TaskId(idText));
            } catch (InvalidTaskIdException e) {
                invalidTaskId(idText);
            }
        }
    }

    private void uncheck(String idText) {
        if (idText.isEmpty()) {
            missingArguments("uncheck");
        } else {
            try {
                manager.uncheck(new TaskId(idText));
            } catch (InvalidTaskIdException e) {
                invalidTaskId(idText);
            }
        }
    }

    private void help() {
        out.println("Commands:");
        out.println("  show");
        out.println("  add project <project name>");
        out.println("  add task <project name> <task description>");
        out.println("  check <task ID>");
        out.println("  uncheck <task ID>");
        out.println();
    }

    private void error(String command) {
        out.printf("I don't know what the command \"%s\" is.", command);
        out.println();
    }

    private void missingArguments(String command) {
        out.printf("Missing arguments for the command \"%s\".", command);
        out.println();
    }

    private void invalidTaskId(String idText) {
        out.printf("Invalid task ID \"%s\". IDs must be numbers.", idText);
        out.println();
    }

    private String[] split(String text, int parts) {
        String[] found = text.split(" ", parts);
        String[] padded = new String[parts];
        for (int i = 0; i < parts; i++) {
            padded[i] = i < found.length ? found[i] : "";
        }
        return padded;
    }
}
