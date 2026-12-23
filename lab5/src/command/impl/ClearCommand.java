package command.impl;

import command.Command;
import manager.CollectionManager;

/**
 * Clears the collection.
 */

public class ClearCommand implements Command {

    private final CollectionManager collectionManager;

    public ClearCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public void execute(String[] args) {
        collectionManager.clear();
        System.out.println("Collection cleared.");
    }

    @Override
    public String getDescription() {
        return "clear the collection";
    }
}
