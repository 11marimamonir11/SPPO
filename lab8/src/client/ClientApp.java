package client;

import common.model.Car;
import common.model.Coordinates;
import common.model.HumanBeing;
import common.model.Mood;
import common.network.Request;
import common.network.Response;
import java.io.File;
import java.io.FileNotFoundException;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Scanner;
import java.util.Set;
import util.InputManager;

public class ClientApp {
    private final UDPClient client;
    private final InputManager inputManager;
    private final Set<String> activeScripts;
    private String username;
    private String password;

    public ClientApp(UDPClient client) {
        this.client = client;
        this.inputManager = new InputManager(new Scanner(System.in));
        this.activeScripts = new HashSet();
    }

    public void start() {
        System.out.println("--- Welcome to the HumanBeing Collection Manager ---");
        System.out.println("Please log in or register (credentials will be sent to server).");
        this.username = this.inputManager.readNonEmptyString("Enter Username");
        this.password = this.inputManager.readNonEmptyString("Enter Password");
        System.out.println("Interactive mode started. Type 'help' for commands or 'exit' to quit.");

        while(true) {
            System.out.print("> ");
            if (!this.inputManager.getScanner().hasNextLine()) {
                return;
            }

            String line = this.inputManager.getScanner().nextLine().trim();
            this.processCommand(line);
        }
    }

    private void processCommand(String inputLine) {
        if (!inputLine.isEmpty()) {
            String[] parts = inputLine.split(" ", 2);
            String commandName = parts[0].toLowerCase();
            String commandArg = parts.length > 1 ? parts[1].trim() : "";
            if (commandName.equals("exit")) {
                System.out.println("Exiting client...");
                System.exit(0);
            }

            if (commandName.equals("save")) {
                System.out.println("Error: The 'save' command is only available on the server console.");
            } else if (commandName.equals("execute_script")) {
                this.executeScript(commandArg);
            } else {
                HumanBeing objectArg = null;
                if (commandName.equals("add") || commandName.equals("add_if_min") || commandName.equals("remove_greater") || commandName.equals("update")) {
                    if (commandName.equals("update") && commandArg.isEmpty()) {
                        System.out.println("Usage: update <id>");
                        return;
                    }

                    System.out.println("Please enter the object details:");

                    try {
                        objectArg = this.readHumanBeing();
                    } catch (Exception var10) {
                        System.out.println("Input error. Aborting command.");
                        return;
                    }
                }

                Request request = new Request(commandName, commandArg, objectArg, this.username, this.password);
                Response response = this.client.sendAndReceive(request);
                if (response != null) {
                    System.out.println(response.message());
                    if (response.collection() != null && !response.collection().isEmpty()) {
                        for(HumanBeing hb : response.collection()) {
                            System.out.println(hb);
                        }
                    }
                }

            }
        }
    }

    private void executeScript(String scriptName) {
        if (scriptName.isEmpty()) {
            System.out.println("Usage: execute_script <file_name>");
        } else {
            File file = new File(scriptName);

            try {
                String canonicalPath = file.getCanonicalPath();
                if (this.activeScripts.contains(canonicalPath)) {
                    System.out.println("Recursion detected: script " + scriptName + " is already running.");
                    return;
                }

                this.activeScripts.add(canonicalPath);
                Scanner oldScanner = this.inputManager.getScanner();

                try {
                    Scanner fileScanner = new Scanner(file);

                    try {
                        this.inputManager.setScanner(fileScanner);

                        while(fileScanner.hasNextLine()) {
                            String line = fileScanner.nextLine().trim();
                            System.out.println("> " + line);
                            this.processCommand(line);
                        }
                    } catch (Throwable var15) {
                        try {
                            fileScanner.close();
                        } catch (Throwable var14) {
                            var15.addSuppressed(var14);
                        }

                        throw var15;
                    }

                    fileScanner.close();
                } finally {
                    this.inputManager.setScanner(oldScanner);
                    this.activeScripts.remove(canonicalPath);
                }
            } catch (FileNotFoundException var17) {
                System.out.println("Script file not found: " + scriptName);
            } catch (Exception e) {
                System.out.println("Error executing script: " + e.getMessage());
            }

        }
    }

    private HumanBeing readHumanBeing() {
        String name = this.inputManager.readNonEmptyString("Enter name");
        int x = this.inputManager.readInt("Enter coordinates.x");
        int y = this.inputManager.readInt("Enter coordinates.y");
        Coordinates coordinates = new Coordinates(x, y);
        boolean realHero = this.inputManager.readBoolean("Enter realHero");
        Boolean hasToothpick = this.inputManager.readBooleanNullable("Enter hasToothpick");

        while(true) {
            double impactSpeed = this.inputManager.readDouble("Enter impactSpeed (> -64)");
            if (impactSpeed > (double)-64.0F) {
                String soundtrackName = this.inputManager.readNonEmptyString("Enter soundtrackName");
                Integer minutesOfWaiting = this.inputManager.readIntNullable("Enter minutesOfWaiting");
                Mood mood = (Mood)this.inputManager.readEnum("Enter mood", Mood.class);
                Car car = null;
                boolean hasCar = this.inputManager.readBoolean("Do you want to enter car? (true = yes, false = no)");
                if (hasCar) {
                    String carName = this.inputManager.readNonEmptyString("Enter car.name");
                    Boolean carCool = this.inputManager.readBooleanNullable("Enter car.cool");
                    car = new Car(carName, carCool);
                }

                return new HumanBeing(0, name, coordinates, LocalDate.now(), realHero, hasToothpick, impactSpeed, soundtrackName, minutesOfWaiting, mood, car, this.username);
            }

            System.out.println("impactSpeed must be > -64. Try again.");
        }
    }
}
