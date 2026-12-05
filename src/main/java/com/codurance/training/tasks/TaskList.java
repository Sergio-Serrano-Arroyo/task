package com.codurance.training.tasks;

import com.codurance.training.tasks.application.TaskManager;
import com.codurance.training.tasks.domain.Calendar;
import com.codurance.training.tasks.infrastructure.CommandInterpreter;
import com.codurance.training.tasks.infrastructure.ConsoleReport;
import com.codurance.training.tasks.infrastructure.SystemCalendar;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.time.Clock;

public final class TaskList {
    private static final String QUIT = "quit";

    private final BufferedReader in;
    private final PrintWriter out;
    private final CommandInterpreter interpreter;

    public static void main(String[] args) throws Exception {
        new TaskList().run();
    }

    public TaskList() {
        this(new BufferedReader(new InputStreamReader(System.in)), new PrintWriter(System.out),
                new SystemCalendar(Clock.systemDefaultZone()));
    }

    public TaskList(BufferedReader in, PrintWriter out, Calendar calendar) {
        this.in = in;
        this.out = out;
        this.interpreter = new CommandInterpreter(new TaskManager(new ConsoleReport(out), calendar), out);
    }

    public void run() {
        boolean running = true;
        while (running) {
            out.print("> ");
            out.flush();
            String command = readLine();
            if (command == null || command.equals(QUIT)) {
                running = false;
            } else {
                interpreter.execute(command);
            }
        }
    }

    private String readLine() {
        String line;
        try {
            line = in.readLine();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return line;
    }
}
