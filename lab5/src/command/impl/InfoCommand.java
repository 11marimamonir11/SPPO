package command.impl;

import command.Command;
import manager.CollectionManager;

/**
 * Prints information about the collection.
 */

public class InfoCommand implements Command {

    private final CollectionManager collectionManager;

    public InfoCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public void execute(String[] args) {
        System.out.println("Collection type: " + collectionManager.getStack().getClass().getName());
        System.out.println("Initialization date: " + collectionManager.getInitializationDate());
        System.out.println("Number of elements: " + collectionManager.getStack().size());
    }

    @Override
    public String getDescription() {
        return "print information about the collection";
    }
}
