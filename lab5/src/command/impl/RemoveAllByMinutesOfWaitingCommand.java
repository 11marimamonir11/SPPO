package command.impl;

import command.Command;
import manager.CollectionManager;
import model.HumanBeing;

import java.util.Iterator;

/**
 * Removes all elements whose minutesOfWaiting equals the given value.
 */

public class RemoveAllByMinutesOfWaitingCommand implements Command {

    private final CollectionManager collectionManager;

    public RemoveAllByMinutesOfWaitingCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public void execute(String[] args) {

        if (args.length < 1) {
            System.out.println("Usage: remove_all_by_minutes_of_waiting minutesOfWaiting");
            return;
        }

        int target;
        try {
            target = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            System.out.println("minutesOfWaiting must be an integer.");
            return;
        }

        int removed = 0;

        Iterator<HumanBeing> it = collectionManager.getStack().iterator();
        while (it.hasNext()) {
            HumanBeing hb = it.next();
            Integer mow = hb.getMinutesOfWaiting();
            if (mow != null && mow.equals(target)) {
                it.remove();
                removed++;
            }
        }

        System.out.println("Removed elements: " + removed);
    }

    @Override
    public String getDescription() {
        return "remove all elements with the given minutesOfWaiting";
    }
}
