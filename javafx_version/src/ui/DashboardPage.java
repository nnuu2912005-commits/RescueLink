package ui;

import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import services.Inventory;
import services.RescueService;

/** Home page: the current situation and what comes next. */
public class DashboardPage extends Page {

    private final Label beneficiaries = new Label();
    private final Label emergency = new Label();
    private final Label normal = new Label();
    private final Label processed = new Label();
    private final Label nextEmergency = wrappedLabel();
    private final Label nextNormal = wrappedLabel();
    private final Label nextCenter = wrappedLabel();
    private final Label nextVolunteer = wrappedLabel();
    private final Label nextPackage = wrappedLabel();
    private final Label lastOperation = wrappedLabel();
    private final Label supplies = wrappedLabel();

    public DashboardPage(MainWindow window, RescueService service) {
        super(window, service, "Dashboard", "The current situation of the relief operation");
        getChildren().addAll(
                sideBySide(numberCard("Registered beneficiaries", beneficiaries),
                        numberCard("Emergency requests waiting", emergency),
                        numberCard("Normal requests waiting", normal),
                        numberCard("Processed requests", processed)),
                sideBySide(card("Next emergency request", nextEmergency),
                        card("Next normal request", nextNormal)),
                sideBySide(card("Next relief center", nextCenter),
                        card("Next volunteer", nextVolunteer),
                        card("Next package to send", nextPackage)),
                card("Available supplies (warehouse + centers)", supplies),
                card("Last operation", lastOperation));
    }

    private VBox numberCard(String text, Label number) {
        number.getStyleClass().add("big-number");
        VBox card = card(text, number);
        card.getStyleClass().add("number-card");
        return card;
    }

    @Override
    protected void refresh() {
        beneficiaries.setText("" + service.getBeneficiaries().size());
        emergency.setText("" + service.getEmergencyRequests().size());
        normal.setText("" + service.getNormalRequests().size());
        processed.setText("" + service.getArchive().size());

        // peek() throws an error when the structure is empty, so we check first.
        nextEmergency.setText(service.getEmergencyRequests().isEmpty()
                ? "No emergency requests" : service.getEmergencyRequests().peek().toString());
        nextNormal.setText(service.getNormalRequests().isEmpty()
                ? "No normal requests" : service.getNormalRequests().peek().toString());
        nextCenter.setText(service.getCenterTurns().isEmpty()
                ? "No center is waiting" : service.getCenterTurns().peek().getName());
        nextVolunteer.setText(service.getVolunteers().isEmpty()
                ? "No volunteers" : service.getVolunteers().getCurrent().toString());
        nextPackage.setText(service.getLoadingArea().isEmpty()
                ? "No packages" : service.getLoadingArea().peekFront().toString());
        lastOperation.setText(service.getHistory().isEmpty() ? "No operations" : service.peekHistory());

        Inventory inventory = service.getInventory();
        String text = "";
        for (int i = 0; i < inventory.getItems().length; i++) {
            text += (i == 0 ? "" : "     ") + inventory.getItems()[i].getName() + ": " + inventory.getItemTotal(i);
        }
        supplies.setText(text);
    }
}
