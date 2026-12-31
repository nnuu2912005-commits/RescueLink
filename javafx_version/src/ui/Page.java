package ui;

import java.util.function.Supplier;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import services.RescueService;

/**
 * Base class of all pages. It contains the parts that every page needs:
 * building forms and tables, and running an operation with a clear message.
 */
public abstract class Page extends VBox {

    protected final RescueService service;
    private final MainWindow window;

    protected Page(MainWindow window, RescueService service, String title, String subtitle) {
        this.window = window;
        this.service = service;
        setSpacing(14);
        getStyleClass().add("page");
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("page-title");
        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.getStyleClass().add("page-subtitle");
        getChildren().add(new VBox(2, titleLabel, subtitleLabel));
    }

    /** Reads the data structures again and shows their current content. */
    protected abstract void refresh();

    /** Runs an operation, shows the success or error message, and returns true on success. */
    protected boolean run(Supplier<String> operation) {
        try {
            String message = operation.get();
            window.showMessage(message, true);
            refresh();
            return true;
        } catch (IllegalArgumentException | IllegalStateException e) {
            window.showMessage(e.getMessage(), false);
            return false;
        }
    }

    protected int readNumber(TextField field, String name) {
        try {
            return Integer.parseInt(field.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(name + " must be a whole number.");
        }
    }

    // ------------------------------------------------------------ Building the interface

    protected Button button(String text, Runnable action) {
        Button button = new Button(text);
        button.setOnAction(e -> action.run());
        return button;
    }

    protected Button secondaryButton(String text, Runnable action) {
        Button button = button(text, action);
        button.getStyleClass().add("secondary");
        return button;
    }

    protected TextField textField(double width) {
        TextField field = new TextField();
        field.setPrefWidth(width);
        return field;
    }

    /** A control with its label above it. */
    protected VBox field(String label, Node control) {
        Label text = new Label(label);
        text.getStyleClass().add("field-label");
        text.setLabelFor(control);
        return new VBox(4, text, control);
    }

    protected HBox row(Node... nodes) {
        HBox row = new HBox(10, nodes);
        row.setAlignment(Pos.BOTTOM_LEFT);
        return row;
    }

    /** A white box with a heading. */
    protected VBox card(String heading, Node... content) {
        Label label = new Label(heading);
        label.getStyleClass().add("card-title");
        VBox card = new VBox(10, label);
        card.getChildren().addAll(content);
        card.getStyleClass().add("card");
        return card;
    }

    /** Cards in one row with equal widths. */
    protected GridPane sideBySide(VBox... cards) {
        GridPane grid = new GridPane();
        grid.setHgap(14);
        for (int i = 0; i < cards.length; i++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(100.0 / cards.length);
            grid.getColumnConstraints().add(column);
            grid.add(cards[i], i, 0);
        }
        return grid;
    }

    protected Label wrappedLabel() {
        Label label = new Label();
        label.setWrapText(true);
        label.setMinHeight(USE_PREF_SIZE);
        return label;
    }

    /** A table whose rows are arrays of text, one text for each column. */
    protected TableView<String[]> table(String emptyText, double height, String... headers) {
        TableView<String[]> table = new TableView<>();
        for (int i = 0; i < headers.length; i++) {
            int column = i;
            TableColumn<String[], String> tableColumn = new TableColumn<>(headers[i]);
            tableColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue()[column]));
            tableColumn.setSortable(false); // the order comes from the data structure
            tableColumn.setReorderable(false);
            table.getColumns().add(tableColumn);
        }
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPlaceholder(new Label(emptyText));
        table.setPrefHeight(height);
        table.setMinHeight(height);
        return table;
    }
}
