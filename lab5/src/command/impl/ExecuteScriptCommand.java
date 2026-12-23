package command.impl;

import app.CommandRegistry;
import command.Command;
import util.InputManager;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.HashSet;
import java.util.Scanner;
import java.util.Set;

/**
 * Reads and executes commands from a script file.
 */
public class ExecuteScriptCommand implements Command {

    private final CommandRegistry registry;
    private final InputManager inputManager;
    private final Set<String> runningScripts = new HashSet<>();

    public ExecuteScriptCommand(CommandRegistry registry, InputManager inputManager) {
        this.registry = registry;
        this.inputManager = inputManager;
    }

    @Override
    public void execute(String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: execute_script file_name");
            return;
        }

        String scriptName = args[0];
        File file = new File(scriptName);

        try {
            String canonicalPath = file.getCanonicalPath();

            if (runningScripts.contains(canonicalPath)) {
                System.out.println("Recursion detected: script is already running -> " + scriptName);
                return;
            }

            runningScripts.add(canonicalPath);

            Scanner oldScanner = inputManager.getScanner();

            try (Scanner fileScanner = new Scanner(file)) {
                inputManager.setScanner(fileScanner);

                while (fileScanner.hasNextLine()) {
                    String line = fileScanner.nextLine().trim();
                    if (line.isEmpty()) continue;

                    System.out.println("> " + line);

                    String[] parts = line.split(" ");
                    String commandName = parts[0];

                    String[] commandArgs = new String[parts.length - 1];
                    System.arraycopy(parts, 1, commandArgs, 0, commandArgs.length);

                    boolean ok = registry.executeCommand(commandName, commandArgs);
                    if (!ok) {
                        System.out.println("Unknown command in script: " + commandName);
                    }
                }
            } finally {
                inputManager.setScanner(oldScanner);
                runningScripts.remove(canonicalPath);
            }

        } catch (FileNotFoundException e) {
            System.out.println("Script file not found: " + scriptName);
        } catch (Exception e) {
            System.out.println("Error executing script: " + e.getMessage());
        }
    }

    @Override
    public String getDescription() {
        return "execute commands from a script file";
    }
}
