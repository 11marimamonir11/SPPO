package server;

import common.model.HumanBeing;
import server.manager.CollectionManager;
import server.manager.DatabaseManager;

import java.util.List;
import java.util.Scanner;

public class ServerMain {
    public static void main(String[] args) {
        String dbUrl = System.getenv().getOrDefault("DB_URL", "jdbc:postgresql://localhost:5432/studs");
        String dbUser = System.getenv("DB_USER");
        String dbPass = System.getenv("DB_PASSWORD");

        if (dbUser == null || dbPass == null) {
            System.err.println("Set DB_USER and DB_PASSWORD before starting the server.");
            return;
        }

        try {
            System.out.println("Starting server...");
            DatabaseManager databaseManager = new DatabaseManager(dbUrl, dbUser, dbPass);
            CollectionManager collectionManager = new CollectionManager();

            //Load collection from Database into memory at startup
            List<HumanBeing> existingData = databaseManager.loadAll();
            for (HumanBeing hb : existingData) {
                collectionManager.addHumanBeing(hb);
            }
            System.out.println("Successfully loaded " + existingData.size() + " elements from the database.");

            // Setup Request Handler and Server
            RequestHandler requestHandler = new RequestHandler(collectionManager, databaseManager);
            Server server = new Server(8080, requestHandler);

            //start network server in a separate thread
            new Thread(server::start).start();

            System.out.println("Server is active on port 8080.");
            System.out.println("Commands: 'exit' to shut down server.");

            // Server console loop
            Scanner scanner = new Scanner(System.in);
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.equalsIgnoreCase("exit")) {
                    System.out.println("Shutting down server...");
                    System.exit(0);
                }
            }

        } catch (Exception e) {
            System.err.println("CRITICAL ERROR: Failed to start the server.");
            System.err.println("Reason: " + e.getMessage());
        }
    }
}
