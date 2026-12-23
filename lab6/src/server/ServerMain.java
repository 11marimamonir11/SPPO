package server;

import server.manager.CollectionManager;

import java.util.Scanner;

public class ServerMain {
    public static void main(String[] args) {
        // Initialize the Collection Manager with a file name
        // Ensure this file exists, or the manager will create it when saving.
        String fileName = "data.csv";
        CollectionManager collectionManager = new CollectionManager(fileName);
        collectionManager.loadFromFile();

        // Create the Request Handler
        RequestHandler requestHandler = new RequestHandler(collectionManager);

        // Create and start the UDP Server in a separate background thread
        // so that we can still type commands in the Server console
        Server server = new Server(8080, requestHandler);
        Thread networkThread = new Thread(() -> server.start());
        networkThread.start();

        // Server interactive console (for save and exit)
        Scanner scanner = new Scanner(System.in);
        System.out.println("Server console ready. Type 'save' or 'exit'.");

        while (true) {
            String input = scanner.nextLine().trim();
            if (input.equalsIgnoreCase("save")) {
                collectionManager.saveToFile();
            } else if (input.equalsIgnoreCase("exit")) {
                collectionManager.saveToFile();
                System.out.println("Exiting server...");
                System.exit(0);
            } else {
                System.out.println("Unknown server command. Available: save, exit.");
            }
        }
    }
}