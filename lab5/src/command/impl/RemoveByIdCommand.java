package command.impl;

import command.Command;
import manager.CollectionManager;

/**
 * Removes an element from the collection by id.
 */

public class RemoveByIdCommand implements Command {

    private final CollectionManager collectionManager;

    public RemoveByIdCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public void execute(String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: remove_by_id id");
            return;
        }

        int id;
        try {
            id = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            System.out.println("id must be an integer.");
            return;
        }

        boolean removed = collectionManager.removeById(id);
        if (removed) {
            System.out.println("Element with id=" + id + " removed.");
        } else {
            System.out.println("No element with id=" + id + " found.");
        }
    }

    @Override
    public String getDescription() {
        return "remove an element from the collection by id";
    }
}

