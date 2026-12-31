package ui;

import javafx.scene.control.ListView;
import services.RescueService;

/** Recent operations, the newest first (Stack). */
public class HistoryPage extends Page {

    private final ListView<String> list = new ListView<>();

    public HistoryPage(MainWindow window, RescueService service) {
        super(window, service, "Operation History", "Stack: the last operation is displayed first");
        list.setPrefHeight(430);
        getChildren().add(card("Recent operations", list,
                row(button("Show the last operation (peek)", () -> run(() -> "Last: " + service.peekHistory())),
                        secondaryButton("Remove the last record (pop)", () -> run(service::popHistory)))));
    }

    @Override
    protected void refresh() {
        list.getItems().clear();
        for (Object operation : service.getHistory().toArray()) {
            list.getItems().add(operation.toString());
        }
    }
}
