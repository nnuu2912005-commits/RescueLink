package ui;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import services.RescueService;

/** The main window: navigation on the left, the open page in the center, messages at the bottom. */
public class MainWindow {

    private static final String[] PAGE_NAMES = {
        "Dashboard", "Beneficiaries", "Aid Requests", "Inventory",
        "Distribution", "Volunteers", "Operation History", "Reports"
    };

    private final RescueService service;
    private final ToggleButton[] navigation = new ToggleButton[PAGE_NAMES.length];
    private final ScrollPane content = new ScrollPane();
    private final Label message = new Label();

    public MainWindow(RescueService service) {
        this.service = service;
    }

    public void show(Stage stage) {
        stage.setTitle("RescueLink - Disaster Relief Management");
        stage.setScene(createScene());
        stage.setMinWidth(900);
        stage.setMinHeight(560);
        stage.setOnCloseRequest(e -> {
            e.consume();            // stop the instant close, we close after the animation
            closeWithTransition(stage);
        });
        stage.show();
    }

    /** Fades the window out and shrinks it a little, then closes it. */
    private void closeWithTransition(Stage stage) {
        Node root = stage.getScene().getRoot();

        FadeTransition fade = new FadeTransition(Duration.millis(350), root);
        fade.setToValue(0);

        ScaleTransition shrink = new ScaleTransition(Duration.millis(350), root);
        shrink.setToX(0.92);
        shrink.setToY(0.92);

        ParallelTransition closing = new ParallelTransition(fade, shrink);
        closing.setOnFinished(e -> stage.close());
        closing.play();
    }

    public Scene createScene() {
        content.setFitToWidth(true);
        message.setMaxWidth(Double.MAX_VALUE);
        message.setWrapText(true);
        message.getStyleClass().add("message");

        BorderPane root = new BorderPane();
        root.setLeft(createNavigation());
        root.setCenter(content);
        root.setBottom(message);

        openPage(0);
        showMessage("Welcome to RescueLink. Sample data is loaded.", true);

        Scene scene = new Scene(root, 1120, 680);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        return scene;
    }

    private VBox createNavigation() {
        Label name = new Label("RescueLink");
        name.getStyleClass().add("app-name");
        Label description = new Label("Disaster Relief System");
        description.getStyleClass().add("app-description");
        VBox box = new VBox(4, name, description);
        box.getStyleClass().add("navigation");

        ToggleGroup group = new ToggleGroup();
        for (int i = 0; i < PAGE_NAMES.length; i++) {
            int page = i;
            navigation[i] = new ToggleButton(PAGE_NAMES[i]);
            navigation[i].setMaxWidth(Double.MAX_VALUE);
            navigation[i].setToggleGroup(group);
            navigation[i].setOnAction(e -> openPage(page));
            box.getChildren().add(navigation[i]);
        }
        return box;
    }

    /** Creates the page again each time, so it always shows the current data. */
    public void openPage(int number) {
        Page page = switch (number) {
            case 1 -> new BeneficiaryPage(this, service);
            case 2 -> new RequestPage(this, service);
            case 3 -> new InventoryPage(this, service);
            case 4 -> new DistributionPage(this, service);
            case 5 -> new VolunteerPage(this, service);
            case 6 -> new HistoryPage(this, service);
            case 7 -> new ReportsPage(this, service);
            default -> new DashboardPage(this, service);
        };
        page.refresh();
        navigation[number].setSelected(true);
        content.setContent(page);
        content.setVvalue(0);
        message.setText("");
        message.getStyleClass().removeAll("success", "error");
    }

    public void showMessage(String text, boolean success) {
        message.setText((success ? "✔  " : "✖  ") + text);
        message.getStyleClass().removeAll("success", "error");
        message.getStyleClass().add(success ? "success" : "error");
    }
}
