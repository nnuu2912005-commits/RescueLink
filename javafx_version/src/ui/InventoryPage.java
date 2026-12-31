package ui;

import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import models.SupplyItem;
import services.Inventory;
import services.RescueService;

/** Supply quantities (1D and 2D arrays) and aid categories (Bag). */
public class InventoryPage extends Page {

    private final ComboBox<SupplyItem> item = new ComboBox<>();
    private final TextField quantity = textField(90);
    private final TextField category = textField(150);
    private final Label categories = wrappedLabel();
    private final TableView<String[]> table;

    public InventoryPage(MainWindow window, RescueService service) {
        super(window, service, "Inventory Management",
                "Warehouse = one-dimensional array, centers = two-dimensional array [center][item]");
        item.getItems().addAll(service.getInventory().getItems());
        table = createTable();
        getChildren().addAll(
                card("Quantities", table),
                sideBySide(
                        card("Add supplies to the warehouse",
                                row(field("Item", item), field("Quantity", quantity), button("Add", this::addSupplies))),
                        card("Aid categories (Bag)", categories,
                                row(field("Category", category),
                                        button("Add", () -> run(() -> service.addCategory(category.getText()))),
                                        secondaryButton("Search", this::searchCategory),
                                        secondaryButton("Remove",
                                                () -> run(() -> service.removeCategory(category.getText())))))));
    }

    /** One column for each center, so the table looks like the arrays. */
    private TableView<String[]> createTable() {
        int centers = service.getInventory().getCenters().length;
        String[] headers = new String[centers + 5];
        headers[0] = "ID";
        headers[1] = "Item";
        headers[2] = "Category";
        headers[3] = "Warehouse";
        for (int i = 0; i < centers; i++) {
            headers[4 + i] = service.getInventory().getCenters()[i].getName();
        }
        headers[centers + 4] = "Total";
        return table("No supplies", 150, headers);
    }

    private void addSupplies() {
        boolean success = run(() -> service.addSupplies(item.getSelectionModel().getSelectedIndex(),
                readNumber(quantity, "Quantity")));
        if (success) {
            quantity.clear();
        }
    }

    private void searchCategory() {
        run(() -> {
            if (!service.hasCategory(category.getText())) {
                throw new IllegalArgumentException("Category " + category.getText().trim() + " is not in the bag.");
            }
            return "Category " + category.getText().trim() + " is in the bag.";
        });
    }

    @Override
    protected void refresh() {
        categories.setText(service.getCategories().display());
        Inventory inventory = service.getInventory();
        int centers = inventory.getCenters().length;
        table.getItems().clear();
        for (int i = 0; i < inventory.getItems().length; i++) {
            SupplyItem supply = inventory.getItems()[i];
            String[] cells = new String[centers + 5];
            cells[0] = supply.getId();
            cells[1] = supply.getName();
            cells[2] = supply.getCategory();
            cells[3] = "" + inventory.getWarehouseQuantity(i);
            for (int c = 0; c < centers; c++) {
                cells[4 + c] = "" + inventory.getCenterQuantity(c, i);
            }
            cells[centers + 4] = "" + inventory.getItemTotal(i);
            table.getItems().add(cells);
        }
    }
}
