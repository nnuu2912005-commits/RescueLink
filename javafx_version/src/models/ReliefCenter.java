package models;

/** A center that receives supplies and serves the beneficiaries. */
public class ReliefCenter {

    private final String id;
    private final String name;
    private final String location;
    private final int capacity; // maximum number of stored units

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

    @Override
    public String toString() {
        return name;
    }
}
