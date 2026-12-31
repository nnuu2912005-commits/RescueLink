package ui;

import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import models.AidRequest;
import models.Priority;
import services.RescueService;
import structures.Bag;
import structures.SinglyLinkedList;

/** Create and process requests (Priority Queue, Simple Queue) and manage the archive (Singly Linked List). */
public class RequestPage extends Page {

    private final TextField beneficiaryId = textField(110);
    private final ComboBox<String> aidType = new ComboBox<>();
    private final TextField quantity = textField(80);
    private final ComboBox<Priority> priority = new ComboBox<>();
    private final TextField archiveId = textField(110);
    private final TableView<String[]> emergencyTable
            = table("No emergency requests", 170, "Request", "Beneficiary", "Aid type", "Qty", "Priority");
    private final TableView<String[]> normalTable
            = table("No normal requests", 170, "Request", "Beneficiary", "Aid type", "Qty", "Priority");
    private final TableView<String[]> archiveTable
            = table("No processed requests yet", 170, "Request", "Beneficiary", "Aid type", "Details");

    public RequestPage(MainWindow window, RescueService service) {
        super(window, service, "Aid Request Management",
                "Critical and High requests go to the Priority Queue, Normal requests go to the Queue");
        priority.getItems().addAll(Priority.values());
        priority.setValue(Priority.NORMAL);
        quantity.setText("1");

        Bag<String> categories = service.getCategories();
        for (int i = 0; i < categories.size(); i++) {
            aidType.getItems().add(categories.get(i));
        }

        archiveTable.getColumns().get(3).setPrefWidth(400);
        getChildren().addAll(
                card("Create a request", row(field("Beneficiary ID", beneficiaryId), field("Aid type", aidType),
                        field("Quantity", quantity), field("Priority", priority), button("Create", this::create))),
                sideBySide(
                        card("Emergency requests (Priority Queue)", emergencyTable,
                                row(button("Process most urgent", () -> run(service::processEmergencyRequest)),
                                        secondaryButton("Cancel first", () -> run(service::cancelEmergencyRequest)))),
                        card("Normal requests (FIFO Queue)", normalTable,
                                row(button("Process oldest", () -> run(service::processNormalRequest)),
                                        secondaryButton("Cancel first", () -> run(service::cancelNormalRequest))))),
                card("Archive of processed requests (Singly Linked List)", archiveTable,
                        row(field("Request ID", archiveId), button("Search", this::searchArchive),
                                secondaryButton("Delete", () -> run(()
                                        -> service.deleteArchivedRequest(archiveId.getText()))))));
    }

    private void create() {
        boolean success = run(() -> service.createRequest(readNumber(beneficiaryId, "Beneficiary ID"),
                aidType.getValue(), readNumber(quantity, "Quantity"), priority.getValue()));
        if (success) {
            beneficiaryId.clear();
            quantity.setText("1");
        }
    }

    private void searchArchive() {
        run(() -> "Found: " + service.findArchivedRequest(archiveId.getText()));
    }

    @Override
    protected void refresh() {
        fill(emergencyTable, service.getEmergencyRequests().toArray());
        fill(normalTable, service.getNormalRequests().toArray());
        archiveTable.getItems().clear();
        for (SinglyLinkedList.Node node : service.getArchive().toArray()) {
            archiveTable.getItems().add(new String[]{node.getRequestId(), "" + node.getBeneficiaryId(),
                node.getAidType(), node.getDetails()});
        }
    }

    private void fill(TableView<String[]> table, Object[] requests) {
        table.getItems().clear();
        for (Object item : requests) {
            AidRequest r = (AidRequest) item;
            table.getItems().add(new String[]{r.getId(), "" + r.getBeneficiaryId(), r.getAidType(),
                "" + r.getQuantity(), r.getPriority().getLevel() + " - " + r.getPriority()});
        }
    }
}
