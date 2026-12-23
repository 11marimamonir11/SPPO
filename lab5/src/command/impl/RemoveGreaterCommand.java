package command.impl;

import command.Command;
import manager.CollectionManager;
import model.Car;
import model.Coordinates;
import model.HumanBeing;
import model.Mood;
import util.InputManager;

import java.util.Iterator;

/**
 * Removes all elements greater than the given element (by natural ordering).
 */

public class RemoveGreaterCommand implements Command {

    private final CollectionManager collectionManager;
    private final InputManager input;

    public RemoveGreaterCommand(CollectionManager collectionManager, InputManager input) {
        this.collectionManager = collectionManager;
        this.input = input;
    }

    @Override
    public void execute(String[] args) {

        if (collectionManager.getStack().isEmpty()) {
            System.out.println("Collection is empty.");
            return;
        }

        // Read fields like add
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

        // Candidate object for comparison (id must be > 0 to pass validation)
        HumanBeing candidate = new HumanBeing(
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

        int removedCount = 0;

        Iterator<HumanBeing> it = collectionManager.getStack().iterator();
        while (it.hasNext()) {
            HumanBeing hb = it.next();
            if (hb.compareTo(candidate) > 0) {
                it.remove();
                removedCount++;
            }
        }

        System.out.println("Removed elements: " + removedCount);
    }

    @Override
    public String getDescription() {
        return "remove all elements greater than the given one";
    }
}
