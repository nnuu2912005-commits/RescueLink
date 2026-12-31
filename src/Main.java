import services.RescueService;
import services.SampleData;
import ui.MainMenu;

public class Main {

    public static void main(String[] args) {
        RescueService service = SampleData.createService();
        MainMenu menu = new MainMenu(service);
        menu.start();
    }
}
