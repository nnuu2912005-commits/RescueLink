package models;

/** A request for aid made by a registered beneficiary. */
public class AidRequest {

    private final String id;
    private final int beneficiaryId;
    private final String aidType;
    private final int quantity;
    private final Priority priority;
    private String status;

    public AidRequest(String id, int beneficiaryId, String aidType, int quantity, Priority priority) {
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

    public Priority getPriority() {
        return priority;
    }

    public String getStatus() {
        return status;
    }

    public void markProcessed() {
        status = "Processed";
    }

    @Override
    public String toString() {
        return id + " | beneficiary " + beneficiaryId + " | " + aidType + " x" + quantity
                + " | " + priority + " | " + status;
    }
}
