package command.impl;

import command.Command;

public class ExitCommand implements Command {

    @Override
    public void execute(String[] args) {

        System.out.println("Exiting program...");
        System.exit(0);
    }

    @Override
    public String getDescription() {
        return "terminate the program without saving";
    }
}
