package models;

/**
 * A type of supply. Its quantity is not stored here: the quantities are kept
 * in the 1D and 2D arrays of the Inventory class, so they have one source only.
 */
public class SupplyItem {

    private final String id;
    private final String name;
    private final String category;

    public SupplyItem(String id, String name, String category) {
        this.id = id;
        this.name = name;
        this.category = category;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    @Override
    public String toString() {
        return name;
    }
}
