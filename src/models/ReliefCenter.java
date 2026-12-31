package models;

public class ReliefCenter {

    private String id;
    private String name;
    private String location;
    private int capacity;

    public ReliefCenter(String id, String name, String location, int capacity) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.capacity = capacity;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    public int getCapacity() {
        return capacity;
    }

    public String toString() {
        return name;
    }
}
