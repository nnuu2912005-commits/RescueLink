package models;

// A request for help. Priority: 1 = Critical, 2 = High, 3 = Normal
public class AidRequest {

    private String id;
    private int beneficiaryId;
    private String aidType;
    private int quantity;
    private int priority;
    private String status;

    public AidRequest(String id, int beneficiaryId, String aidType, int quantity, int priority) {
        this.id = id;
        this.beneficiaryId = beneficiaryId;
        this.aidType = aidType;
        this.quantity = quantity;
        this.priority = priority;
        this.status = "Pending";
    }

    public String getId() {
        return id;
    }

    public int getBeneficiaryId() {
        return beneficiaryId;
    }

    public String getAidType() {
        return aidType;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getPriorityName() {
        if (priority == 1) {
            return "Critical";
        }
        if (priority == 2) {
            return "High";
        }
        return "Normal";
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String toString() {
        return id + " | beneficiary " + beneficiaryId + " | " + aidType + " x" + quantity
                + " | " + getPriorityName() + " | " + status;
    }
}
