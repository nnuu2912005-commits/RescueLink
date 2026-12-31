package models;

public class SupplyPackage {

    private String id;
    private int itemIndex;
    private String itemName;
    private int quantity;

    public SupplyPackage(String id, int itemIndex, String itemName, int quantity) {
        this.id = id;
        this.itemIndex = itemIndex;
        this.itemName = itemName;
        this.quantity = quantity;
    }

    public int getItemIndex() {
        return itemIndex;
    }

    public int getQuantity() {
        return quantity;
    }

    public String toString() {
        return id + " (" + quantity + " x " + itemName + ")";
    }
}
