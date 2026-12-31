package models;

// A person who needs help. Comparable, so the tree can compare two beneficiaries.
public class Beneficiary implements Comparable<Beneficiary> {

    private int id;
    private String name;
    private String area;
    private String phone;
    private int familySize;
    private int waitingRequests;

    public Beneficiary(int id, String name, String area, String phone, int familySize) {
        this.id = id;
        this.name = name;
        this.area = area;
        this.phone = phone;
        this.familySize = familySize;
        this.waitingRequests = 0;
    }

    // Used only for searching: the tree compares the ID and nothing else
    public Beneficiary(int id) {
        this.id = id;
    }

    // Negative: smaller ID, 0: the same ID, positive: larger ID
    public int compareTo(Beneficiary other) {
        if (id < other.id) {
            return -1;
        }
        if (id > other.id) {
            return 1;
        }
        return 0;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getWaitingRequests() {
        return waitingRequests;
    }

    public void addWaitingRequest() {
        waitingRequests++;
    }

    public void removeWaitingRequest() {
        waitingRequests--;
    }

    public String getDetails() {
        return id + " | " + name + " | " + area + " | " + phone + " | family of " + familySize;
    }

    public String toString() {
        return "" + id;
    }
}
