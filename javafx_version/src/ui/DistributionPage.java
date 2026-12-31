package ui;

import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import models.ReliefCenter;
import models.SupplyItem;
import services.RescueService;
import structures.CircularQueue;

/** Center turns (Circular Queue) and the package loading area (Deque). */
public class DistributionPage extends Page {

    private final ComboBox<SupplyItem> item = new ComboBox<>();
    private final TextField quantity = textField(90);
    private final ComboBox<ReliefCenter> center = new ComboBox<>();
    private final FlowPane packages = new FlowPane(8, 8);
    private final FlowPane slots = new FlowPane(8, 8);
    private final Label nextStep = wrappedLabel();

    public DistributionPage(MainWindow window, RescueService service) {
        super(window, service, "Distribution Management",
                "Load packages from the warehouse, then send them to the centers in turn");
        item.getItems().addAll(service.getInventory().getItems());
        center.getItems().addAll(service.getInventory().getCenters());
        getChildren().addAll(
                card("Load a package", row(field("Item", item), field("Quantity", quantity),
                        button("Load urgent (front)", () -> load(true)),
                        button("Load normal (rear)", () -> load(false)))),
                card("Loading area (Deque)", packages, nextStep,
                        row(button("Send front package to next center", () -> run(service::dispatchFrontPackage)),
                                secondaryButton("Return rear package to warehouse",
                                        () -> run(service::cancelRearPackage)))),
                card("Center turns (Circular Queue, fixed array)", slots,
                        row(field("Center", center),
                                button("Add to the queue", () -> run(() -> service.addCenterTurn(center.getValue()))),
                                secondaryButton("Remove from the front", () -> run(service::removeCenterTurn)))));
    }

    private void load(boolean urgent) {
        boolean success = run(() -> service.loadPackage(item.getSelectionModel().getSelectedIndex(),
                readNumber(quantity, "Quantity"), urgent));
        if (success) {
            quantity.clear();
        }
    }

    @Override
    protected void refresh() {
        packages.getChildren().clear();
        Object[] waiting = service.getLoadingArea().toArray();
        for (int i = 0; i < waiting.length; i++) {
            String position = i == 0 ? "FRONT" : i == waiting.length - 1 ? "REAR" : "";
            packages.getChildren().add(box(position, waiting[i].toString(), true));
        }

        slots.getChildren().clear();
        CircularQueue<ReliefCenter> turns = service.getCenterTurns();
        for (int i = 0; i < turns.capacity(); i++) {
            String position = "slot " + i;
            if (!turns.isEmpty() && i == turns.getFrontIndex()) {
                position += "  FRONT";
            }
            if (!turns.isEmpty() && i == turns.getRearIndex()) {
                position += "  REAR";
            }
            ReliefCenter waitingCenter = turns.getSlot(i);
            slots.getChildren().add(box(position, waitingCenter == null ? "free" : waitingCenter.getName(),
                    waitingCenter != null));
        }

        if (waiting.length == 0) {
            nextStep.setText("The loading area is empty.");
        } else if (turns.isEmpty()) {
            nextStep.setText("No center is waiting for a package.");
        } else {
            nextStep.setText("Next: " + waiting[0] + " goes to " + turns.peek().getName() + ".");
        }
    }

    private VBox box(String position, String text, boolean used) {
        Label positionLabel = new Label(position);
        positionLabel.getStyleClass().add("field-label");
        VBox box = new VBox(2, positionLabel, new Label(text));
        box.getStyleClass().addAll("slot", used ? "slot-used" : "slot-free");
        return box;
    }
}
