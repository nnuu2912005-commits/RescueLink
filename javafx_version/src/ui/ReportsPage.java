package ui;

import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import models.AidRequest;
import models.ReliefCenter;
import services.Inventory;
import services.RescueService;
import structures.SinglyLinkedList;

/** Inventory statistics, pending requests and processed requests. */
public class ReportsPage extends Page {

    private final TableView<String[]> stockTable
            = table("No supplies", 150, "Item", "Warehouse", "In centers", "Total");
    private final TableView<String[]> centerTable
            = table("No centers", 150, "Center", "Location", "Stored", "Capacity");
    private final TableView<String[]> pendingTable
            = table("No pending requests", 200, "Request", "Beneficiary", "Aid type", "Qty", "Priority", "Status");
    private final TableView<String[]> processedTable
            = table("No processed requests yet", 200, "Request", "Beneficiary", "Aid type", "Details");
    private final Label summary = wrappedLabel();

    public ReportsPage(MainWindow window, RescueService service) {
        super(window, service, "Reports", "Statistics of the supplies and the requests");
        processedTable.getColumns().get(3).setPrefWidth(400);
        getChildren().addAll(
                card("Summary", summary),
                sideBySide(card("Supplies, lowest stock first (Selection Sort)", stockTable),
                        card("Relief centers", centerTable)),
                card("Pending requests", pendingTable),
                card("Processed requests", processedTable));
    }

    @Override
    protected void refresh() {
        Inventory inventory = service.getInventory();
        int emergency = service.getEmergencyRequests().size();
        int normal = service.getNormalRequests().size();
        int[] order = inventory.getItemsSortedByTotal();
        summary.setText("Pending: " + (emergency + normal) + " (" + emergency + " emergency, " + normal
                + " normal)     Processed: " + service.getArchive().size()
                + "     Lowest stock: " + inventory.getItems()[order[0]].getName());

        stockTable.getItems().clear();
        for (int item : order) {
            int total = inventory.getItemTotal(item);
            int warehouse = inventory.getWarehouseQuantity(item);
            stockTable.getItems().add(new String[]{inventory.getItems()[item].getName(), "" + warehouse,
                "" + (total - warehouse), "" + total});
        }

        centerTable.getItems().clear();
        for (int i = 0; i < inventory.getCenters().length; i++) {
            ReliefCenter center = inventory.getCenters()[i];
            centerTable.getItems().add(new String[]{center.getName(), center.getLocation(),
                "" + inventory.getCenterTotal(i), "" + center.getCapacity()});
        }

        pendingTable.getItems().clear();
        addPending(service.getEmergencyRequests().toArray());
        addPending(service.getNormalRequests().toArray());

        processedTable.getItems().clear();
        for (SinglyLinkedList.Node node : service.getArchive().toArray()) {
            processedTable.getItems().add(new String[]{node.getRequestId(), "" + node.getBeneficiaryId(),
                node.getAidType(), node.getDetails()});
        }
    }

    private void addPending(Object[] requests) {
        for (Object item : requests) {
            AidRequest r = (AidRequest) item;
            pendingTable.getItems().add(new String[]{r.getId(), "" + r.getBeneficiaryId(), r.getAidType(),
                "" + r.getQuantity(), r.getPriority().toString(), r.getStatus()});
        }
    }
}
