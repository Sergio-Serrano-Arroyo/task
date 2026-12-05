package com.codurance.training.tasks.infrastructure.command;

import com.codurance.training.tasks.application.TaskManager;
import com.codurance.training.tasks.domain.view.View;
import com.codurance.training.tasks.infrastructure.ConsoleMessages;
import com.codurance.training.tasks.infrastructure.ViewCatalog;

public final class ViewCommand implements Command {
    private static final String BY = "by";

    private final TaskManager manager;
    private final ViewCatalog catalog;
    private final ConsoleMessages messages;

    public ViewCommand(TaskManager manager, ViewCatalog catalog, ConsoleMessages messages) {
        this.manager = manager;
        this.catalog = catalog;
        this.messages = messages;
    }

    @Override
    public void execute(String arguments) {
        Arguments byName = new Arguments(arguments, 2);
        if (arguments.isEmpty() || (byName.part(0).equals(BY) && byName.part(1).isEmpty())) {
            messages.missingArguments("view");
        } else if (byName.part(0).equals(BY)) {
            show(byName.part(1));
        } else {
            messages.unknownView(arguments);
        }
    }

    private void show(String name) {
        View view = catalog.findOrNull(name);
        if (view == null) {
            messages.unknownView(name);
        } else {
            manager.view(view);
        }
    }
}
