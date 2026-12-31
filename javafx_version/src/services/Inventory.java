package services;

import models.ReliefCenter;
import models.SupplyItem;

/**
 * Supply quantities stored in arrays.
 * warehouse[item]           = 1D array: units in the main warehouse
 * centerStock[center][item] = 2D array: units in each relief center
 */
public class Inventory {

    private final SupplyItem[] items;
    private final ReliefCenter[] centers;
    private final int[] warehouse;
    private final int[][] centerStock;

    public Inventory(SupplyItem[] items, ReliefCenter[] centers, int[] warehouse, int[][] centerStock) {
        this.items = items;
        this.centers = centers;
        this.warehouse = warehouse;
        this.centerStock = centerStock;
    }

    public void addToWarehouse(int item, int quantity) {
        warehouse[item] += quantity;
    }

    public void takeFromWarehouse(int item, int quantity) {
        if (warehouse[item] < quantity) {
            throw new IllegalStateException("The warehouse has only " + warehouse[item]
                    + " of " + items[item].getName() + ".");
        }
        warehouse[item] -= quantity;
    }

    public void addToCenter(int center, int item, int quantity) {
        int freeSpace = centers[center].getCapacity() - getCenterTotal(center);
        if (quantity > freeSpace) {
            throw new IllegalStateException(centers[center].getName() + " has space for only "
                    + freeSpace + " more units.");
        }
        centerStock[center][item] += quantity;
    }

    public void takeFromCenter(int center, int item, int quantity) {
        if (centerStock[center][item] < quantity) {
            throw new IllegalStateException(centers[center].getName() + " has only "
                    + centerStock[center][item] + " of " + items[item].getName() + ".");
        }
        centerStock[center][item] -= quantity;
    }

    /** Linear search for the item of an aid category. Returns -1 if there is none. */
    public int findItemByCategory(String category) {
        for (int i = 0; i < items.length; i++) {
            if (items[i].getCategory().equalsIgnoreCase(category)) {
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

    /**
     * Finds the center with the largest stock of an item (goes down one column
     * of the 2D array). Returns -1 when no center has the needed quantity.
     */
    public int findBestCenter(int item, int neededQuantity) {
        int best = 0;
        for (int center = 1; center < centers.length; center++) {
            if (centerStock[center][item] > centerStock[best][item]) {
                best = center;
            }
        }
        return centerStock[best][item] >= neededQuantity ? best : -1;
    }

    /** Sum of one row of the 2D array. */
    public int getCenterTotal(int center) {
        int total = 0;
        for (int item = 0; item < items.length; item++) {
            total += centerStock[center][item];
        }
        return total;
    }

    /** Warehouse + all centers (sum of one column of the 2D array). */
    public int getItemTotal(int item) {
        int total = warehouse[item];
        for (int center = 0; center < centers.length; center++) {
            total += centerStock[center][item];
        }
        return total;
    }

    /**
     * Item positions sorted from the lowest total to the highest, so the
     * supplies that need restocking come first. Selection Sort: O(n^2).
     */
    public int[] getItemsSortedByTotal() {
        int[] order = new int[items.length];
        for (int i = 0; i < order.length; i++) {
            order[i] = i;
        }
        for (int i = 0; i < order.length - 1; i++) {
            int smallest = i;
            for (int j = i + 1; j < order.length; j++) {
                if (getItemTotal(order[j]) < getItemTotal(order[smallest])) {
                    smallest = j;
                }
            }
            int temp = order[i];
            order[i] = order[smallest];
            order[smallest] = temp;
        }
        return order;
    }

    public int getWarehouseQuantity(int item) {
        return warehouse[item];
    }

    public int getCenterQuantity(int center, int item) {
        return centerStock[center][item];
    }

    public SupplyItem[] getItems() {
        return items;
    }

    public ReliefCenter[] getCenters() {
        return centers;
    }
}
