package models;

/** A volunteer who delivers aid. The assigned center changes with each task. */
public class Volunteer {

    private final String id;
    private final String name;
    private ReliefCenter assignedCenter;

    public Volunteer(String id, String name, ReliefCenter assignedCenter) {
        this.id = id;
        this.name = name;
        this.assignedCenter = assignedCenter;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public ReliefCenter getAssignedCenter() {
        return assignedCenter;
    }

    public void setAssignedCenter(ReliefCenter assignedCenter) {
        this.assignedCenter = assignedCenter;
    }

    @Override
    public String toString() {
        return id + " " + name;
    }
}
