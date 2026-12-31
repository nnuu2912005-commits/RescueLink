package models;

/** A person (family) registered to receive aid. */
public class Beneficiary {

    private final int id;
    private final String name;
    private final String area;
    private final String phone;
    private final int familySize;

    public Beneficiary(int id, String name, String area, String phone, int familySize) {
        this.id = id;
        this.name = name;
        this.area = area;
        this.phone = phone;
        this.familySize = familySize;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getArea() {
        return area;
    }

    public String getPhone() {
        return phone;
    }

    public int getFamilySize() {
        return familySize;
    }

    @Override
    public String toString() {
        return id + " - " + name + ", " + area + ", phone " + phone + ", family of " + familySize;
    }
}
