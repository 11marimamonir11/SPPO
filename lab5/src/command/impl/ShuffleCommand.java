package command.impl;

import command.Command;
import manager.CollectionManager;
import model.HumanBeing;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ShuffleCommand implements Command {

    private final CollectionManager collectionManager;

    public ShuffleCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public void execute(String[] args) {
        if (collectionManager.getStack().isEmpty()) {
            System.out.println("Collection is empty.");
            return;
        }

        List<HumanBeing> list = new ArrayList<>(collectionManager.getStack());
        Collections.shuffle(list);

        collectionManager.getStack().clear();
        collectionManager.getStack().addAll(list);

        System.out.println("Collection shuffled.");
    }

    @Override
    public String getDescription() {
        return "shuffle the collection randomly";
    }
}
