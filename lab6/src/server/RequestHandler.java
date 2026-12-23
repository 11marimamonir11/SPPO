package server;

import common.model.HumanBeing;
import common.network.Request;
import common.network.Response;
import server.manager.CollectionManager;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class RequestHandler {
    private final CollectionManager collectionManager;

    public RequestHandler(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    public Response handle(Request request) {
        String command = request.getCommandName();
        HumanBeing obj = request.getObjectArgument();
        String arg = request.getCommandStringArgument();

        try {
            switch (command) {
                case "help":
                    return new Response("Available commands: help, info, show, add, update, remove_by_id, clear, execute_script, exit, add_if_min, shuffle, remove_greater, remove_all_by_minutes_of_waiting, filter_by_impact_speed, print_descending", null);

                case "info":
                    String info = "Type: " + collectionManager.getStack().getClass().getName() + "\n" +
                            "Init Date: " + collectionManager.getInitializationDate() + "\n" +
                            "Size: " + collectionManager.getStack().size();
                    return new Response(info, null);

                case "show":
                    // Stream API & Sorted by name
                    List<HumanBeing> sortedList = collectionManager.getStack().stream()
                            .sorted(Comparator.comparing(HumanBeing::getName, String.CASE_INSENSITIVE_ORDER))
                            .collect(Collectors.toList());
                    if (sortedList.isEmpty()) return new Response("Collection is empty.", null);
                    return new Response("Collection elements (sorted by name):", sortedList);

                case "add":
                    collectionManager.getStack().push(createNewElement(obj));
                    return new Response("Element successfully added!", null);

                case "update":
                    try {
                        int idToUpdate = Integer.parseInt(arg);
                        boolean updated = collectionManager.updateById(
                                idToUpdate, obj.getName(), obj.getCoordinates(), obj.getRealHero(),
                                obj.getHasToothpick(), obj.getImpactSpeed(), obj.getSoundtrackName(),
                                obj.getMinutesOfWaiting(), obj.getMood(), obj.getCar()
                        );
                        if (updated) return new Response("Element updated successfully.", null);
                        else return new Response("No element found with id=" + idToUpdate, null);
                    } catch (NumberFormatException e) {
                        return new Response("id must be a valid integer.", null);
                    }

                case "remove_by_id":
                    try {
                        int idToRemove = Integer.parseInt(arg);
                        boolean removed = collectionManager.removeById(idToRemove);
                        if (removed) return new Response(" Element removed.", null);
                        else return new Response("No element found with id=" + idToRemove, null);
                    } catch (NumberFormatException e) {
                        return new Response(" id must be a valid integer.", null);
                    }

                case "clear":
                    collectionManager.clear();
                    return new Response("Collection cleared.", null);

                case "add_if_min":
                    if (collectionManager.getStack().isEmpty()) {
                        collectionManager.getStack().push(createNewElement(obj));
                        return new Response(" Collection was empty. Element added.", null);
                    }
                    // Stream API
                    HumanBeing minElement = collectionManager.getStack().stream()
                            .min(Comparator.naturalOrder()).orElse(null);
                    if (minElement != null && obj.compareTo(minElement) < 0) {
                        collectionManager.getStack().push(createNewElement(obj));
                        return new Response(" Element is smaller than min. Added successfully.", null);
                    } else {
                        return new Response(" Element is NOT smaller than the minimum element. Not added.", null);
                    }

                case "shuffle":
                    Collections.shuffle(collectionManager.getStack());
                    return new Response(" Collection shuffled randomly.", null);

                case "remove_greater":
                    int initialSize = collectionManager.getStack().size();
                    // Lambda expression
                    collectionManager.getStack().removeIf(hb -> hb.compareTo(obj) > 0);
                    int removedCount = initialSize - collectionManager.getStack().size();
                    return new Response(" Removed " + removedCount + " elements greater than the given one.", null);

                case "remove_all_by_minutes_of_waiting":
                    try {
                        int targetMinutes = Integer.parseInt(arg);
                        // Lambda expression
                        boolean removedAny = collectionManager.getStack().removeIf(hb ->
                                hb.getMinutesOfWaiting() != null && hb.getMinutesOfWaiting().equals(targetMinutes));
                        if (removedAny) return new Response(" Elements removed successfully.", null);
                        else return new Response(" No elements found with minutesOfWaiting=" + targetMinutes, null);
                    } catch (NumberFormatException e) {
                        return new Response(" minutesOfWaiting must be an integer.", null);
                    }

                case "filter_by_impact_speed":
                    try {
                        double targetSpeed = Double.parseDouble(arg);
                        // Stream API
                        List<HumanBeing> filteredList = collectionManager.getStack().stream()
                                .filter(hb -> Double.compare(hb.getImpactSpeed(), targetSpeed) == 0)
                                .collect(Collectors.toList());
                        if (filteredList.isEmpty())
                            return new Response(" No elements with impactSpeed=" + targetSpeed, null);
                        return new Response("Elements with impactSpeed=" + targetSpeed + ":", filteredList);
                    } catch (NumberFormatException e) {
                        return new Response(" impactSpeed must be a number.", null);
                    }

                case "print_descending":
                    //  Stream API
                    List<HumanBeing> descList = collectionManager.getStack().stream()
                            .sorted(Comparator.comparing(HumanBeing::getName, String.CASE_INSENSITIVE_ORDER).reversed())
                            .collect(Collectors.toList());
                    if (descList.isEmpty()) return new Response("Collection is empty.", null);
                    return new Response("Collection elements (descending by name):", descList);

                default:
                    return new Response(" Unknown command: " + command, null);
            }
        } catch (Exception e) {
            return new Response(" Error executing command: " + e.getMessage(), null);
        }
    }

    // Helper method to assign proper Server ID and Date
    private HumanBeing createNewElement(HumanBeing obj) {
        return new HumanBeing(
                collectionManager.generateNextId(),
                obj.getName(),
                obj.getCoordinates(),
                java.time.LocalDate.now(),
                obj.getRealHero(),
                obj.getHasToothpick(),
                obj.getImpactSpeed(),
                obj.getSoundtrackName(),
                obj.getMinutesOfWaiting(),
                obj.getMood(),
                obj.getCar()
        );
    }
}