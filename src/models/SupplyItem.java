package models;

public class SupplyItem {

    private String id;
    private String name;
    private String category;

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

    public String toString() {
        return name;
    }
}
