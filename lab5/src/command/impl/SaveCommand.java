package command.impl;

import command.Command;
import manager.CollectionManager;

/**
 * Saves the collection to the file.
 */

public class SaveCommand implements Command {

    private final CollectionManager collectionManager;

    public SaveCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public void execute(String[] args) {
        collectionManager.saveToFile();
    }

    @Override
    public String getDescription() {
        return "save the collection to file";
    }
}

