package command.impl;

import app.CommandRegistry;
import command.Command;

import java.util.Map;

/**
 * Prints help for all available commands.
 */

public class HelpCommand implements Command {

    private final CommandRegistry registry;

    public HelpCommand(CommandRegistry registry) {
        this.registry = registry;
    }

    @Override
    public void execute(String[] args) {
        System.out.println("Available commands:");
        for (Map.Entry<String, Command> entry : registry.getCommands().entrySet()) {
            System.out.println("  " + entry.getKey() + " : " + entry.getValue().getDescription());
        }
    }

    @Override
    public String getDescription() {
        return "show help for available commands";
    }
}
