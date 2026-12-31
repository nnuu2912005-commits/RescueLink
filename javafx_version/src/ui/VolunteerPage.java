package ui;

import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import models.ReliefCenter;
import models.Volunteer;
import services.RescueService;

/** Register volunteers and rotate the assignment (Singly Circular Linked List). */
public class VolunteerPage extends Page {

    private final TextField name = textField(200);
    private final ComboBox<ReliefCenter> center = new ComboBox<>();
    private final Label rotation = wrappedLabel();
    private final TableView<String[]> table
            = table("No volunteers yet", 240, "Turn", "ID", "Name", "Assigned center");

    public VolunteerPage(MainWindow window, RescueService service) {
        super(window, service, "Volunteer Management",
                "Circular Linked List: after the last volunteer the turn returns to the first");
        center.getItems().addAll(service.getInventory().getCenters());
        getChildren().addAll(
                card("Register a volunteer", row(field("Name", name), field("Relief center", center),
                        button("Register", this::register))),
                card("Rotation (the current volunteer is between brackets)", rotation,
                        button("Move to the next volunteer", () -> run(service::rotateVolunteer))),
                card("Order of the next assignments", table));
    }

    private void register() {
        if (run(() -> service.registerVolunteer(name.getText(), center.getValue()))) {
            name.clear();
        }
    }

    @Override
    protected void refresh() {
        rotation.setText(service.getVolunteers().display());
        table.getItems().clear();
        Object[] volunteers = service.getVolunteers().toArray();
        for (int i = 0; i < volunteers.length; i++) {
            Volunteer v = (Volunteer) volunteers[i];
            table.getItems().add(new String[]{i == 0 ? "Now" : "" + (i + 1), v.getId(), v.getName(),
                v.getAssignedCenter().getName()});
        }
    }
}
