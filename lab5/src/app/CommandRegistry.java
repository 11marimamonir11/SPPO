package app;

import command.Command;

import java.util.HashMap;
import java.util.Map;

/**
 * Stores all commands and allows executing them by name.
 */
public class CommandRegistry {

    private final Map<String, Command> commands = new HashMap<>();

    //Registers a command by its name.

    public void register(String name, Command command) {
        commands.put(name, command);
    }

    //Executes command by name,return true if command exists, false otherwise

    public boolean executeCommand(String name, String[] args) {
        Command command = commands.get(name);
        if (command == null) {
            return false;
        }
        command.execute(args);
        return true;
    }

    public Map<String, Command> getCommands() {
        return commands;
    }
}

