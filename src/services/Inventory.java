package services;

import models.ReliefCenter;
import models.SupplyItem;

// warehouse[item]           -> 1D array: the main warehouse
// centerStock[center][item] -> 2D array: row = center, column = item
public class Inventory {

    private SupplyItem[] items;
    private ReliefCenter[] centers;
    private int[] warehouse;
    private int[][] centerStock;

    public Inventory(SupplyItem[] items, ReliefCenter[] centers, int[] warehouse, int[][] centerStock) {
        this.items = items;
        this.centers = centers;
        this.warehouse = warehouse;
        this.centerStock = centerStock;
    }

    public void changeWarehouse(int item, int quantity) {
        warehouse[item] = warehouse[item] + quantity;
    }

    public void changeCenter(int center, int item, int quantity) {
        centerStock[center][item] = centerStock[center][item] + quantity;
    }

    public int findItem(String category) {
        for (int i = 0; i < items.length; i++) {
            if (items[i].getCategory().equals(category)) {
                return i;
            }
        }
        return -1;
    }

    public int findCenter(ReliefCenter center) {
        for (int i = 0; i < centers.length; i++) {
            if (centers[i] == center) {
                return i;
            }
        }
        return -1;
    }

    public int findBestCenter(int item, int needed) {
        int best = 0;
        for (int i = 1; i < centers.length; i++) {
            if (centerStock[i][item] > centerStock[best][item]) {
                best = i;
            }
        }
        if (centerStock[best][item] >= needed) {
            return best;
        }
        return -1;
    }

    public int getCenterTotal(int center) {
        int total = 0;
        for (int i = 0; i < items.length; i++) {
            total = total + centerStock[center][i];
        }
        return total;
    }

    public int getItemTotal(int item) {
        int total = warehouse[item];
        for (int i = 0; i < centers.length; i++) {
            total = total + centerStock[i][item];
        }
        return total;
    }

    public int getFreeSpace(int center) {
        return centers[center].getCapacity() - getCenterTotal(center);
    }

    public void display() {
        String title = addSpaces("Item", 16) + addSpaces("Warehouse", 12);
        for (int i = 0; i < centers.length; i++) {
            title = title + addSpaces(centers[i].getName(), 16);
        }
        System.out.println(title + "Total");

        for (int i = 0; i < items.length; i++) {
            String line = addSpaces(items[i].getName(), 16) + addSpaces("" + warehouse[i], 12);
            for (int j = 0; j < centers.length; j++) {
                line = line + addSpaces("" + centerStock[j][i], 16);
            }
            System.out.println(line + getItemTotal(i));
        }
    }

    public void displaySorted() {
        int n = items.length;
        int[] order = new int[n]; // we sort the indexes, so the original arrays do not change
        for (int i = 0; i < n; i++) {
            order[i] = i;
        }
        for (int i = 0; i < n - 1; i++) {
            int minIndex = i;
            for (int j = i + 1; j < n; j++) {
                if (getItemTotal(order[j]) < getItemTotal(order[minIndex])) {
                    minIndex = j;
                }
            }
            int temp = order[i];
            order[i] = order[minIndex];
            order[minIndex] = temp;
        }
        for (int i = 0; i < n; i++) {
            System.out.println(addSpaces(items[order[i]].getName(), 16) + getItemTotal(order[i]));
        }
    }

    public void displayCenters() {
        for (int i = 0; i < centers.length; i++) {
            System.out.println(addSpaces(centers[i].getName(), 16) + getCenterTotal(i)
                    + " of " + centers[i].getCapacity() + " units");
        }
    }

    private String addSpaces(String text, int width) {
        while (text.length() < width) {
            text = text + " ";
        }
        return text;
    }

    public int getWarehouse(int item) {
        return warehouse[item];
    }

    public int getCenterStock(int center, int item) {
        return centerStock[center][item];
    }

    public SupplyItem[] getItems() {
        return items;
    }

    public ReliefCenter[] getCenters() {
        return centers;
    }
}
