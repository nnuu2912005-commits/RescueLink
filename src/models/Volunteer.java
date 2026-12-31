package models;

public class Volunteer {

    private String id;
    private String name;
    private ReliefCenter center;

    public Volunteer(String id, String name, ReliefCenter center) {
        this.id = id;
        this.name = name;
        this.center = center;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public ReliefCenter getCenter() {
        return center;
    }

    public void setCenter(ReliefCenter center) {
        this.center = center;
    }

    public String toString() {
        return id + " " + name;
    }
}
