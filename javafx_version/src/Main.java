import javafx.application.Application;
import javafx.stage.Stage;
import services.SampleData;
import ui.MainWindow;

/** Starts the RescueLink application. */
public class Main extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        new MainWindow(SampleData.createService()).show(stage);
    }
}
