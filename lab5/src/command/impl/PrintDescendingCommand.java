package command.impl;

import command.Command;
import manager.CollectionManager;
import model.HumanBeing;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Prints elements of the collection in descending order.
 */

public class PrintDescendingCommand implements Command {

    private final CollectionManager collectionManager;

    public PrintDescendingCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public void execute(String[] args) {
        if (collectionManager.getStack().isEmpty()) {
            System.out.println("Collection is empty.");
            return;
        }

        List<HumanBeing> list = new ArrayList<>(collectionManager.getStack());
        list.sort(Collections.reverseOrder()); // descending using Comparable

        for (HumanBeing hb : list) {
            System.out.println(hb);
        }
    }

    @Override
    public String getDescription() {
        return "print elements in descending order";
    }
}
