package command.impl;

import command.Command;
import manager.CollectionManager;
import model.HumanBeing;

/**
 * Prints all elements of the collection.
 */

public class ShowCommand implements Command {

    private final CollectionManager collectionManager;

    public ShowCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public void execute(String[] args) {
        if (collectionManager.getStack().isEmpty()) {
            System.out.println("Collection is empty.");
            return;
        }

        for (HumanBeing hb : collectionManager.getStack()) {
            System.out.println(hb);
        }
    }

    @Override
    public String getDescription() {
        return "print all elements in string representation";
    }
}
