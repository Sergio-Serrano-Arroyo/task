package com.codurance.training.tasks.infrastructure.command;

import java.io.PrintWriter;

public final class HelpCommand implements Command {
    private final PrintWriter out;

    public HelpCommand(PrintWriter out) {
        this.out = out;
    }

    @Override
    public void execute(String arguments) {
        out.println("Commands:");
        out.println("  view by project");
        out.println("  view by date");
        out.println("  view by deadline");
        out.println("  add project <project name>");
        out.println("  add task <project name> [--id <task ID>] <task description>");
        out.println("  check <task ID>");
        out.println("  uncheck <task ID>");
        out.println("  deadline <task ID> <date>");
        out.println("  today");
        out.println("  delete <task ID>");
        out.println();
    }
}
