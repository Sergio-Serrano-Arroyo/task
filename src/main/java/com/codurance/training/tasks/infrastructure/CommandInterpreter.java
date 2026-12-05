package com.codurance.training.tasks.infrastructure;

import com.codurance.training.tasks.application.TaskManager;
import com.codurance.training.tasks.infrastructure.command.AddCommand;
import com.codurance.training.tasks.infrastructure.command.Arguments;
import com.codurance.training.tasks.infrastructure.command.CheckCommand;
import com.codurance.training.tasks.infrastructure.command.Command;
import com.codurance.training.tasks.infrastructure.command.DeadlineCommand;
import com.codurance.training.tasks.infrastructure.command.DeleteCommand;
import com.codurance.training.tasks.infrastructure.command.HelpCommand;
import com.codurance.training.tasks.infrastructure.command.TodayCommand;
import com.codurance.training.tasks.infrastructure.command.UncheckCommand;
import com.codurance.training.tasks.infrastructure.command.ViewCommand;
import java.io.PrintWriter;
import java.util.LinkedHashMap;
import java.util.Map;

public final class CommandInterpreter {
    private final Map<String, Command> commands = new LinkedHashMap<>();
    private final ConsoleMessages messages;

    public CommandInterpreter(TaskManager manager, PrintWriter out) {
        this.messages = new ConsoleMessages(out);
        commands.put("view", new ViewCommand(manager, new ViewCatalog(), messages));
        commands.put("add", new AddCommand(manager, messages));
        commands.put("check", new CheckCommand(manager, messages));
        commands.put("uncheck", new UncheckCommand(manager, messages));
        commands.put("deadline", new DeadlineCommand(manager, messages));
        commands.put("today", new TodayCommand(manager));
        commands.put("delete", new DeleteCommand(manager, messages));
        commands.put("help", new HelpCommand(out));
    }

    public void execute(String commandLine) {
        Arguments commandRest = new Arguments(commandLine, 2);
        String name = commandRest.part(0);
        Command command = commands.get(name);
        if (command == null) {
            messages.unknownCommand(name);
        } else {
            command.execute(commandRest.part(1));
        }
    }
}
