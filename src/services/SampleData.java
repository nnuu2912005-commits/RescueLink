package services;

import models.ReliefCenter;
import models.SupplyItem;

public class SampleData {

    public static RescueService createService() {
        SupplyItem[] items = new SupplyItem[5];
        items[0] = new SupplyItem("S101", "Water Box", "Water");
        items[1] = new SupplyItem("S102", "Food Package", "Food");
        items[2] = new SupplyItem("S103", "Medicine Kit", "Medical");
        items[3] = new SupplyItem("S104", "Family Tent", "Shelter");
        items[4] = new SupplyItem("S105", "Clothing Pack", "Clothing");

        ReliefCenter[] centers = new ReliefCenter[4];
        centers[0] = new ReliefCenter("C01", "Central Center", "City Center", 600);
        centers[1] = new ReliefCenter("C02", "North Center", "North Area", 400);
        centers[2] = new ReliefCenter("C03", "South Center", "South Area", 300);
        centers[3] = new ReliefCenter("C04", "East Center", "East Area", 250);

        int[] warehouse = {250, 200, 80, 40, 120};
        int[][] centerStock = {
            {120, 90, 50, 10, 40},
            {100, 80, 30, 8, 25},
            {70, 60, 20, 5, 15},
            {40, 35, 10, 4, 10}
        };

        RescueService service = new RescueService(new Inventory(items, centers, warehouse, centerStock));
        service.setShowMessages(false);

        service.addCategory("Food");
        service.addCategory("Water");
        service.addCategory("Medical");
        service.addCategory("Shelter");
        service.addCategory("Clothing");
        service.addCategory("Transport");

        for (int i = 0; i < centers.length; i++) {
            service.addCenterTurn(centers[i]);
        }

        service.registerVolunteer("Sara Hassan", centers[0]);
        service.registerVolunteer("Omar Khaled", centers[1]);
        service.registerVolunteer("Lina Yousef", centers[2]);
        service.registerVolunteer("Mahmoud Saleh", centers[3]);

        // We start from the middle (1004), so the tree is balanced
        service.registerBeneficiary(1004, "Ahmed Ali", "North Area", "0599000104", 6);
        service.registerBeneficiary(1002, "Mona Ibrahim", "South Area", "0599000102", 4);
        service.registerBeneficiary(1006, "Yousef Nasser", "East Area", "0599000106", 8);
        service.registerBeneficiary(1001, "Huda Salem", "City Center", "0599000101", 3);
        service.registerBeneficiary(1003, "Khaled Omar", "North Area", "0599000103", 5);
        service.registerBeneficiary(1005, "Rana Adel", "South Area", "0599000105", 7);
        service.registerBeneficiary(1007, "Samir Hamdan", "East Area", "0599000107", 2);

        service.createRequest(1002, "Food", 4, 3);
        service.createRequest(1006, "Shelter", 2, 2);
        service.createRequest(1004, "Medical", 3, 1);
        service.createRequest(1005, "Water", 7, 3);
        service.createRequest(1007, "Transport", 1, 2);

        service.loadPackage(0, 40, false);
        service.loadPackage(1, 30, false);
        service.loadPackage(2, 15, true);

        service.setShowMessages(true);
        return service;
    }
}
