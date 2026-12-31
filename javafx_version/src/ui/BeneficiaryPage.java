package ui;

import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import models.Beneficiary;
import services.RescueService;
import structures.BinarySearchTree;

/** Register, search and display beneficiaries (Binary Search Tree). */
public class BeneficiaryPage extends Page {

    private final TextField id = textField(90);
    private final TextField name = textField(170);
    private final TextField area = textField(130);
    private final TextField phone = textField(130);
    private final TextField familySize = textField(80);
    private final TextField searchId = textField(110);
    private final Label searchResult = wrappedLabel();
    private final ComboBox<String> traversal = new ComboBox<>();
    private final Label traversalResult = wrappedLabel();
    private final TableView<String[]> table
            = table("No beneficiaries yet", 270, "ID", "Name", "Area", "Phone", "Family size", "Tree node");

    public BeneficiaryPage(MainWindow window, RescueService service) {
        super(window, service, "Beneficiary Management", "Binary Search Tree, key = beneficiary ID");
        traversal.getItems().addAll("Inorder", "Preorder", "Postorder");
        traversal.setValue("Inorder");
        traversal.setOnAction(e -> refresh());
        searchResult.setText("Enter an ID to search the tree.");

        getChildren().addAll(
                card("Register a beneficiary", row(field("ID", id), field("Name", name), field("Area", area),
                        field("Phone", phone), field("Family size", familySize), button("Register", this::register))),
                sideBySide(
                        card("Search by ID", row(field("Beneficiary ID", searchId), button("Search", this::search)),
                                searchResult),
                        card("Tree traversal", field("Order", traversal), traversalResult)),
                card("All beneficiaries (sorted by an inorder traversal)", table));
    }

    private void register() {
        boolean success = run(() -> service.registerBeneficiary(readNumber(id, "ID"), name.getText(), area.getText(),
                phone.getText(), readNumber(familySize, "Family size")));
        if (success) {
            id.clear();
            name.clear();
            area.clear();
            phone.clear();
            familySize.clear();
            id.requestFocus();
        }
    }

    private void search() {
        searchResult.setText("");
        run(() -> {
            Beneficiary beneficiary = service.findBeneficiary(readNumber(searchId, "Beneficiary ID"));
            searchResult.setText(beneficiary.toString());
            return "Beneficiary " + beneficiary.getId() + " was found.";
        });
    }

    @Override
    protected void refresh() {
        BinarySearchTree<Beneficiary> tree = service.getBeneficiaries();
        traversalResult.setText(switch (traversal.getValue()) {
            case "Preorder" -> tree.preorder();
            case "Postorder" -> tree.postorder();
            default -> tree.inorder();
        });
        table.getItems().clear();
        for (Object item : tree.toArray()) {
            Beneficiary b = (Beneficiary) item;
            table.getItems().add(new String[]{"" + b.getId(), b.getName(), b.getArea(), b.getPhone(),
                "" + b.getFamilySize(), tree.getNodeType(b.getId())});
        }
    }
}
