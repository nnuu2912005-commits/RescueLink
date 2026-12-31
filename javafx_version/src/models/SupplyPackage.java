package models;

/** A package waiting in the loading area. */
public class SupplyPackage {

    private final String id;
    private final int itemIndex; // position of the item in the inventory arrays
    private final String itemName;
    private final int quantity;

    public SupplyPackage(String id, int itemIndex, String itemName, int quantity) {
        this.id = id;
        this.itemIndex = itemIndex;
        this.itemName = itemName;
        this.quantity = quantity;
    }

    public String getId() {
        return id;
    }

    public int getItemIndex() {
        return itemIndex;
    }

    public String getItemName() {
        return itemName;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public String toString() {
        return id + " (" + quantity + " x " + itemName + ")";
    }
}
