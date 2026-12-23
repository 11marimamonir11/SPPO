package command.impl;

import command.Command;
import manager.CollectionManager;
import model.Car;
import model.Coordinates;
import model.Mood;
import util.InputManager;

/**
 * Updates an existing element by id using interactive input.
 */

public class UpdateCommand implements Command {

    private final CollectionManager collectionManager;
    private final InputManager input;

    public UpdateCommand(CollectionManager collectionManager, InputManager input) {
        this.collectionManager = collectionManager;
        this.input = input;
    }

    @Override
    public void execute(String[] args) {

        if (args.length < 1) {
            System.out.println("Usage: update id");
            return;
        }

        int id;
        try {
            id = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            System.out.println("id must be an integer.");
            return;
        }

        if (collectionManager.findById(id).isEmpty()) {
            System.out.println("No element with id=" + id + " found.");
            return;
        }

        // Same input as add (but no id/creationDate)
        String name = input.readNonEmptyString("Enter name");

        int x = input.readInt("Enter coordinates.x");
        int y = input.readInt("Enter coordinates.y");
        Coordinates coordinates = new Coordinates(x, y);

        boolean realHero = input.readBoolean("Enter realHero");
        Boolean hasToothpick = input.readBooleanNullable("Enter hasToothpick");

        double impactSpeed;
        while (true) {
            impactSpeed = input.readDouble("Enter impactSpeed (> -64)");
            if (impactSpeed > -64) break;
            System.out.println("impactSpeed must be > -64. Try again.");
        }

        String soundtrackName = input.readNonEmptyString("Enter soundtrackName");
        Integer minutesOfWaiting = input.readIntNullable("Enter minutesOfWaiting");
        Mood mood = input.readEnum("Enter mood", Mood.class);

        Car car = null;
        boolean hasCar = input.readBoolean("Do you want to enter car? (true = yes, false = no)");
        if (hasCar) {
            String carName = input.readNonEmptyString("Enter car.name");
            Boolean carCool = input.readBooleanNullable("Enter car.cool");
            car = new Car(carName, carCool);
        }

        boolean updated = collectionManager.updateById(
                id,
                name,
                coordinates,
                realHero,
                hasToothpick,
                impactSpeed,
                soundtrackName,
                minutesOfWaiting,
                mood,
                car
        );

        if (!updated) {
            System.out.println("Update failed (element not found).");
        }
    }

    @Override
    public String getDescription() {
        return "update element by id";
    }
}
