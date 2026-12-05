package com.codurance.training.tasks.infrastructure;

import java.io.PrintWriter;

public final class ConsoleMessages {
    private final PrintWriter out;

    public ConsoleMessages(PrintWriter out) {
        this.out = out;
    }

    public void unknownCommand(String command) {
        out.printf("I don't know what the command \"%s\" is.", command);
        out.println();
    }

    public void unknownView(String name) {
        out.printf("I don't know what the view \"%s\" is.", name);
        out.println();
    }

    public void missingArguments(String command) {
        out.printf("Missing arguments for the command \"%s\".", command);
        out.println();
    }

    public void invalidDay(String dayText) {
        out.printf("Invalid date \"%s\". Use the format yyyy-MM-dd.", dayText);
        out.println();
    }

    public void invalidTaskId(String idText) {
        out.printf("Invalid task ID \"%s\". IDs may only contain letters and digits.", idText);
        out.println();
    }
}
