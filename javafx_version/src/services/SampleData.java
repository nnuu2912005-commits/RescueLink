package services;

import models.Priority;
import models.ReliefCenter;
import models.SupplyItem;

/** Realistic sample data for the demonstration. */
public class SampleData {

    public static RescueService createService() {
        SupplyItem[] items = {
            new SupplyItem("S101", "Water Box", "Water"),
            new SupplyItem("S102", "Food Package", "Food"),
            new SupplyItem("S103", "Medicine Kit", "Medical"),
            new SupplyItem("S104", "Family Tent", "Shelter"),
            new SupplyItem("S105", "Clothing Pack", "Clothing")
        };
        ReliefCenter[] centers = {
            new ReliefCenter("C01", "Central Center", "City Center", 600),
            new ReliefCenter("C02", "North Center", "North Area", 400),
            new ReliefCenter("C03", "South Center", "South Area", 300),
            new ReliefCenter("C04", "East Center", "East Area", 250)
        };
        int[] warehouse = {250, 200, 80, 40, 120};
        int[][] centerStock = {
            // Water, Food, Medicine, Tents, Clothing
            {120, 90, 50, 10, 40}, // Central
            {100, 80, 30, 8, 25},  // North
            {70, 60, 20, 5, 15},   // South
            {40, 35, 10, 4, 10}    // East
        };

        RescueService service = new RescueService(new Inventory(items, centers, warehouse, centerStock));

        String[] categories = {"Food", "Water", "Medical", "Shelter", "Clothing", "Transport"};
        for (String category : categories) {
            service.addCategory(category);
        }
        for (ReliefCenter center : centers) {
            service.addCenterTurn(center);
        }

        service.registerVolunteer("Sara Hassan", centers[0]);
        service.registerVolunteer("Omar Khaled", centers[1]);
        service.registerVolunteer("Lina Yousef", centers[2]);
        service.registerVolunteer("Mahmoud Saleh", centers[3]);

        // The IDs are not inserted in order, so the tree is reasonably balanced.
        service.registerBeneficiary(1004, "Ahmed Ali", "North Area", "0599000104", 6);
        service.registerBeneficiary(1002, "Mona Ibrahim", "South Area", "0599000102", 4);
        service.registerBeneficiary(1006, "Yousef Nasser", "East Area", "0599000106", 8);
        service.registerBeneficiary(1001, "Huda Salem", "City Center", "0599000101", 3);
        service.registerBeneficiary(1003, "Khaled Omar", "North Area", "0599000103", 5);
        service.registerBeneficiary(1005, "Rana Adel", "South Area", "0599000105", 7);
        service.registerBeneficiary(1007, "Samir Hamdan", "East Area", "0599000107", 2);

        service.createRequest(1002, "Food", 4, Priority.NORMAL);
        service.createRequest(1006, "Shelter", 2, Priority.HIGH);
        service.createRequest(1004, "Medical", 3, Priority.CRITICAL);
        service.createRequest(1005, "Water", 7, Priority.NORMAL);
        service.createRequest(1007, "Transport", 1, Priority.HIGH);

        service.loadPackage(0, 40, false);
        service.loadPackage(1, 30, false);
        service.loadPackage(2, 15, true);
        return service;
    }
}
