package command.impl;

import command.Command;
import manager.CollectionManager;
import model.Car;
import model.Coordinates;
import model.HumanBeing;
import model.Mood;
import util.InputManager;

import java.util.Collections;

/**
 * Adds a new element if it is less than the smallest element in the collection.
 */

public class AddIfMinCommand implements Command {

    private final CollectionManager collectionManager;
    private final InputManager input;

    public AddIfMinCommand(CollectionManager collectionManager, InputManager input) {
        this.collectionManager = collectionManager;
        this.input = input;
    }

    @Override
    public void execute(String[] args) {

        // Read fields like in add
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
        // (id is generated automatically only if we really add)
        HumanBeing temp = new HumanBeing(
                Integer.MAX_VALUE,
                name,
                coordinates,
                java.time.LocalDate.now(),
                realHero,
                hasToothpick,
                impactSpeed,
                soundtrackName,
                minutesOfWaiting,
                mood,
                car
        );

        // If empty then add
        if (collectionManager.getStack().isEmpty()) {
            collectionManager.addHumanBeing(name, coordinates, realHero, hasToothpick, impactSpeed,
                    soundtrackName, minutesOfWaiting, mood, car);
            System.out.println("Collection was empty -> element added.");
            return;
        }

        HumanBeing min = Collections.min(collectionManager.getStack());

        if (temp.compareTo(min) < 0) {
            collectionManager.addHumanBeing(name, coordinates, realHero, hasToothpick, impactSpeed,
                    soundtrackName, minutesOfWaiting, mood, car);
            System.out.println("Element is smaller than min -> added.");
        } else {
            System.out.println("Element is NOT smaller than min -> not added.");
        }
    }

    @Override
    public String getDescription() {
        return "add new element if it is smaller than the minimum element";
    }
}
