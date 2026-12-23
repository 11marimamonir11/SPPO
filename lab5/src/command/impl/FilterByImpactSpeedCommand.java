package command.impl;

import command.Command;
import manager.CollectionManager;
import model.HumanBeing;

/**
 * Prints elements whose impactSpeed equals the given value.
 */
public class FilterByImpactSpeedCommand implements Command {

    private final CollectionManager collectionManager;

    public FilterByImpactSpeedCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public void execute(String[] args) {

        if (args.length < 1) {
            System.out.println("Usage: filter_by_impact_speed impactSpeed");
            return;
        }

        double value;
        try {
            value = Double.parseDouble(args[0]);
        } catch (NumberFormatException e) {
            System.out.println("impactSpeed must be a number.");
            return;
        }

        boolean found = false;

        for (HumanBeing hb : collectionManager.getStack()) {
            if (Double.compare(hb.getImpactSpeed(), value) == 0) {
                System.out.println(hb);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No elements with impactSpeed = " + value);
        }
    }

    @Override
    public String getDescription() {
        return "print elements with the given impactSpeed";
    }
}
