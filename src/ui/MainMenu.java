package ui;

import java.util.Scanner;
import models.Beneficiary;
import models.ReliefCenter;
import models.SupplyItem;
import services.RescueService;
import structures.SimpleQueue;

public class MainMenu {

    private RescueService service;
    private Scanner in;

    public MainMenu(RescueService service) {
        this.service = service;
        this.in = new Scanner(System.in);
    }

    public void start() {
        int choice;
        do {
            System.out.println();
            System.out.println("========================================");
            System.out.println("           RESCUELINK SYSTEM");
            System.out.println("   Disaster Relief Management Platform");
            System.out.println("========================================");
            System.out.println("1. Beneficiary Management");
            System.out.println("2. Aid Request Management");
            System.out.println("3. Inventory Management");
            System.out.println("4. Distribution Management");
            System.out.println("5. Volunteer Management");
            System.out.println("6. Operation History");
            System.out.println("7. Reports");
            System.out.println("0. Exit");
            choice = readChoice(7);
            switch (choice) {
                case 1:
                    beneficiaryMenu();
                    break;
                case 2:
                    requestMenu();
                    break;
                case 3:
                    inventoryMenu();
                    break;
                case 4:
                    distributionMenu();
                    break;
                case 5:
                    volunteerMenu();
                    break;
                case 6:
                    historyMenu();
                    break;
                case 7:
                    reportMenu();
                    break;
            }
        } while (choice != 0);
        System.out.println("Goodbye");
    }

    private void beneficiaryMenu() {
        int choice;
        do {
            System.out.println();
            System.out.println("--- Beneficiary Management ---");
            System.out.println("1. Register a beneficiary");
            System.out.println("2. Search by ID");
            System.out.println("3. Delete by ID");
            System.out.println("4. Display all beneficiaries");
            System.out.println("5. Tree traversals");
            System.out.println("0. Back");
            choice = readChoice(5);
            switch (choice) {
                case 1:
                    int id = readNumber("ID: ");
                    String name = readText("Name: ");
                    String area = readText("Area: ");
                    String phone = readText("Phone: ");
                    int familySize = readNumber("Family size: ");
                    service.registerBeneficiary(id, name, area, phone, familySize);
                    break;
                case 2:
                    Beneficiary found = service.findBeneficiary(readNumber("ID: "));
                    if (found == null) {
                        System.out.println("ERROR: This ID is not registered");
                    } else {
                        System.out.println("Found: " + found.getDetails());
                    }
                    break;
                case 3:
                    service.deleteBeneficiary(readNumber("ID: "));
                    break;
                case 4:
                    displayBeneficiaries();
                    break;
                case 5:
                    System.out.print("In-order:   ");
                    service.getBeneficiaries().inOrder();
                    System.out.print("Pre-order:  ");
                    service.getBeneficiaries().preOrder();
                    System.out.print("Post-order: ");
                    service.getBeneficiaries().postOrder();
                    break;
            }
        } while (choice != 0);
    }

    private void displayBeneficiaries() {
        SimpleQueue<Beneficiary> queue = service.getBeneficiaries().toQueue();
        System.out.println("Number of beneficiaries: " + queue.size());
        while (!queue.isEmpty()) {
            System.out.println(queue.dequeue().getDetails());
        }
    }

    private void requestMenu() {
        int choice;
        do {
            System.out.println();
            System.out.println("--- Aid Request Management ---");
            System.out.println("1. Create a request");
            System.out.println("2. Process the most urgent emergency request");
            System.out.println("3. Process the oldest normal request");
            System.out.println("4. Display waiting requests");
            System.out.println("5. Cancel the first emergency request");
            System.out.println("6. Cancel the first normal request");
            System.out.println("7. Display the archive");
            System.out.println("8. Search in the archive");
            System.out.println("9. Delete from the archive");
            System.out.println("0. Back");
            choice = readChoice(9);
            switch (choice) {
                case 1:
                    int beneficiaryId = readNumber("Beneficiary ID: ");
                    String aidType = chooseCategory();
                    int quantity = readNumber("Quantity: ");
                    int priority = readNumber("Priority (1 = Critical, 2 = High, 3 = Normal): ");
                    service.createRequest(beneficiaryId, aidType, quantity, priority);
                    break;
                case 2:
                    service.processEmergencyRequest();
                    break;
                case 3:
                    service.processNormalRequest();
                    break;
                case 4:
                    displayWaitingRequests();
                    break;
                case 5:
                    service.cancelEmergencyRequest();
                    break;
                case 6:
                    service.cancelNormalRequest();
                    break;
                case 7:
                    service.getArchive().display();
                    break;
                case 8:
                    service.searchArchive(readText("Request ID (example R501): "));
                    break;
                case 9:
                    service.deleteFromArchive(readText("Request ID (example R501): "));
                    break;
            }
        } while (choice != 0);
    }

    private void displayWaitingRequests() {
        System.out.println("Emergency requests (Priority Queue):");
        service.getEmergencyRequests().display();
        System.out.println("Normal requests (Queue):");
        service.getNormalRequests().display();
    }

    private void inventoryMenu() {
        int choice;
        do {
            System.out.println();
            System.out.println("--- Inventory Management ---");
            System.out.println("1. Display supplies");
            System.out.println("2. Add supplies to the warehouse");
            System.out.println("3. Display categories");
            System.out.println("4. Add a category");
            System.out.println("5. Search for a category");
            System.out.println("6. Remove a category");
            System.out.println("0. Back");
            choice = readChoice(6);
            switch (choice) {
                case 1:
                    service.getInventory().display();
                    break;
                case 2:
                    int item = chooseItem();
                    int quantity = readNumber("Quantity: ");
                    service.addSupplies(item, quantity);
                    break;
                case 3:
                    service.getCategories().display();
                    break;
                case 4:
                    service.addCategory(readText("Category: "));
                    break;
                case 5:
                    if (service.getCategories().contains(readText("Category: "))) {
                        System.out.println("The category is found");
                    } else {
                        System.out.println("The category is not found");
                    }
                    break;
                case 6:
                    service.removeCategory(readText("Category: "));
                    break;
            }
        } while (choice != 0);
    }

    private void distributionMenu() {
        int choice;
        do {
            System.out.println();
            System.out.println("--- Distribution Management ---");
            System.out.println("1. Load a package");
            System.out.println("2. Display the loading area");
            System.out.println("3. Send the front package to the next center");
            System.out.println("4. Return the rear package to the warehouse");
            System.out.println("5. Display the center turns");
            System.out.println("6. Add a center to the turns");
            System.out.println("7. Remove the front center from the turns");
            System.out.println("0. Back");
            choice = readChoice(7);
            switch (choice) {
                case 1:
                    int item = chooseItem();
                    int quantity = readNumber("Quantity: ");
                    System.out.println("1. Front (urgent)");
                    System.out.println("2. Rear (normal)");
                    int place = readNumberBetween("Choose a number: ", 1, 2);
                    service.loadPackage(item, quantity, place == 1);
                    break;
                case 2:
                    service.getLoadingArea().display();
                    break;
                case 3:
                    service.sendPackage();
                    break;
                case 4:
                    service.returnLastPackage();
                    break;
                case 5:
                    service.getCenterTurns().display();
                    break;
                case 6:
                    service.addCenterTurn(chooseCenter());
                    break;
                case 7:
                    service.removeCenterTurn();
                    break;
            }
        } while (choice != 0);
    }

    private void volunteerMenu() {
        int choice;
        do {
            System.out.println();
            System.out.println("--- Volunteer Management ---");
            System.out.println("1. Register a volunteer");
            System.out.println("2. Display the volunteers (the current one is between [ ])");
            System.out.println("3. Move to the next volunteer");
            System.out.println("4. Remove the first volunteer");
            System.out.println("5. Remove the last volunteer");
            System.out.println("0. Back");
            choice = readChoice(5);
            switch (choice) {
                case 1:
                    String name = readText("Name: ");
                    service.registerVolunteer(name, chooseCenter());
                    break;
                case 2:
                    service.getVolunteers().display();
                    break;
                case 3:
                    service.nextVolunteer();
                    break;
                case 4:
                    service.removeFirstVolunteer();
                    break;
                case 5:
                    service.removeLastVolunteer();
                    break;
            }
        } while (choice != 0);
    }

    private void historyMenu() {
        int choice;
        do {
            System.out.println();
            System.out.println("--- Operation History ---");
            System.out.println("1. Display the operations (the newest first)");
            System.out.println("2. Show the last operation (peek)");
            System.out.println("3. Remove the last operation from the history (pop)");
            System.out.println("0. Back");
            choice = readChoice(3);
            switch (choice) {
                case 1:
                    service.getHistory().display();
                    break;
                case 2:
                    if (service.getHistory().isEmpty()) {
                        System.out.println("The history is empty");
                    } else {
                        System.out.println("Last operation: " + service.getHistory().peek());
                    }
                    break;
                case 3:
                    if (service.getHistory().isEmpty()) {
                        System.out.println("The history is empty");
                    } else {
                        System.out.println("Removed: " + service.getHistory().pop());
                    }
                    break;
            }
        } while (choice != 0);
    }

    private void reportMenu() {
        int choice;
        do {
            System.out.println();
            System.out.println("--- Reports ---");
            System.out.println("1. Inventory statistics");
            System.out.println("2. Pending requests");
            System.out.println("3. Processed requests");
            System.out.println("4. What comes next");
            System.out.println("0. Back");
            choice = readChoice(4);
            switch (choice) {
                case 1:
                    System.out.println("Supplies, the lowest first (Selection Sort):");
                    service.getInventory().displaySorted();
                    System.out.println("Relief centers:");
                    service.getInventory().displayCenters();
                    break;
                case 2:
                    displayWaitingRequests();
                    int pending = service.getEmergencyRequests().size() + service.getNormalRequests().size();
                    System.out.println("Number of pending requests: " + pending);
                    break;
                case 3:
                    service.getArchive().display();
                    System.out.println("Number of processed requests: " + service.getArchive().size());
                    break;
                case 4:
                    displayNext();
                    break;
            }
        } while (choice != 0);
    }

    private void displayNext() {
        if (!service.getEmergencyRequests().isEmpty()) {
            System.out.println("Next emergency request: " + service.getEmergencyRequests().peek());
        }
        if (!service.getNormalRequests().isEmpty()) {
            System.out.println("Next normal request: " + service.getNormalRequests().peek());
        }
        if (!service.getCenterTurns().isEmpty()) {
            System.out.println("Next center: " + service.getCenterTurns().peek());
        }
        if (!service.getLoadingArea().isEmpty()) {
            System.out.println("Next package: " + service.getLoadingArea().peekFirst());
        }
        if (!service.getVolunteers().isEmpty()) {
            System.out.println("Current volunteer: " + service.getVolunteers().getCurrent());
        }
    }

    private int readChoice(int max) {
        System.out.println();
        int choice = readNumberBetween("Enter your choice: ", 0, max);
        System.out.println();
        return choice;
    }

    private int readNumberBetween(String message, int min, int max) {
        int number = readNumber(message);
        while (number < min || number > max) {
            System.out.println("Invalid choice, enter a number from " + min + " to " + max);
            number = readNumber(message);
        }
        return number;
    }

    private int readNumber(String message) {
        System.out.print(message);
        while (!in.hasNextInt()) {
            in.nextLine();
            System.out.println("Please enter a number");
            System.out.print(message);
        }
        int number = in.nextInt();
        in.nextLine(); // remove the Enter that is left after the number
        return number;
    }

    private String readText(String message) {
        System.out.print(message);
        return in.nextLine().trim();
    }

    private int chooseItem() {
        SupplyItem[] items = service.getInventory().getItems();
        for (int i = 0; i < items.length; i++) {
            System.out.println((i + 1) + ". " + items[i]);
        }
        return readNumberBetween("Choose a number: ", 1, items.length) - 1;
    }

    private ReliefCenter chooseCenter() {
        ReliefCenter[] centers = service.getInventory().getCenters();
        for (int i = 0; i < centers.length; i++) {
            System.out.println((i + 1) + ". " + centers[i]);
        }
        return centers[readNumberBetween("Choose a number: ", 1, centers.length) - 1];
    }

    private String chooseCategory() {
        int size = service.getCategories().size();
        if (size == 0) {
            return "";
        }
        for (int i = 0; i < size; i++) {
            System.out.println((i + 1) + ". " + service.getCategories().get(i));
        }
        return service.getCategories().get(readNumberBetween("Choose a number: ", 1, size) - 1);
    }
}
