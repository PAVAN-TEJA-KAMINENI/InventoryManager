import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Paths;

/** Main window of the Inventory / Stock Manager. */
public class InventoryApp extends Application {

    private static final String FILE_NAME = "inventory.csv";
    private static final String RUPEE = "₹";
    private static final String[] CATEGORIES =
            {"Electronics", "Stationery", "Groceries", "Clothing", "Other"};

    private final ObservableList<Item> items = FXCollections.observableArrayList();
    private final FileHandler fileHandler = new FileHandler(Paths.get(FILE_NAME));
    private final InventoryService service = new InventoryService(items, fileHandler);

    private final TextField idField = new TextField();
    private final TextField nameField = new TextField();
    private final ComboBox<String> categoryBox =
            new ComboBox<>(FXCollections.observableArrayList(CATEGORIES));
    private final TextField quantityField = new TextField();
    private final TextField priceField = new TextField();
    private final TableView<Item> table = new TableView<>();
    private final Label summaryLabel = new Label();

    @Override
    public void start(Stage stage) {
        if (!loadItems()) {
            Platform.exit(); // never overwrite a file that could not be read
            return;
        }

        // --- Input form ---
        idField.setPromptText("Item ID");
        nameField.setPromptText("Item name");
        quantityField.setPromptText("Quantity");
        priceField.setPromptText("Price (" + RUPEE + ")");
        categoryBox.setValue(CATEGORIES[0]);
        idField.setPrefWidth(90);
        quantityField.setPrefWidth(90);
        priceField.setPrefWidth(100);
        HBox.setHgrow(nameField, Priority.ALWAYS);
        HBox form = new HBox(10, idField, nameField, categoryBox, quantityField, priceField);

        // --- Buttons ---
        Button addButton = new Button("Add Item");
        Button updateButton = new Button("Update Selected");
        Button deleteButton = new Button("Delete Selected");
        Button clearButton = new Button("Clear");
        addButton.setOnAction(e -> addItem());
        updateButton.setOnAction(e -> updateItem());
        deleteButton.setOnAction(e -> deleteItem());
        clearButton.setOnAction(e -> clearForm());
        HBox buttons = new HBox(10, addButton, updateButton, deleteButton, clearButton);

        // --- Search and filter ---
        TextField searchField = new TextField();
        searchField.setPromptText("Search by name or category");
        searchField.setPrefWidth(250);
        ComboBox<String> filterBox = new ComboBox<>();
        filterBox.getItems().add(ReportService.ALL);
        filterBox.getItems().addAll(CATEGORIES);
        filterBox.setValue(ReportService.ALL);

        FilteredList<Item> filtered = new FilteredList<>(items, item -> true);
        searchField.textProperty().addListener((obs, oldText, newText) ->
                filtered.setPredicate(item ->
                        ReportService.matches(item, newText, filterBox.getValue())));
        filterBox.setOnAction(e ->
                filtered.setPredicate(item ->
                        ReportService.matches(item, searchField.getText(), filterBox.getValue())));
        HBox searchBar = new HBox(10, new Label("Search:"), searchField,
                new Label("Category:"), filterBox);

        // --- Table ---
        buildTable(filtered);
        VBox.setVgrow(table, Priority.ALWAYS);

        items.addListener((javafx.collections.ListChangeListener<Item>) change -> updateSummary());
        updateSummary();

        VBox root = new VBox(10, form, buttons, searchBar, table, summaryLabel);
        root.setPadding(new Insets(15));

        stage.setTitle("Inventory / Stock Manager");
        stage.setScene(new Scene(root, 780, 500));
        stage.show();

        if (fileHandler.getSkippedLines() > 0) {
            showAlert(Alert.AlertType.WARNING, fileHandler.getSkippedLines()
                    + " damaged line(s) were skipped. A copy of the original file was saved as "
                    + FILE_NAME + ".bak");
        }
    }

    private void buildTable(FilteredList<Item> filtered) {
        addColumn("Item ID", "id", 90);
        addColumn("Name", "name", 220);
        addColumn("Category", "category", 150);
        addColumn("Quantity", "quantity", 100);

        TableColumn<Item, Double> priceColumn = new TableColumn<>("Price (" + RUPEE + ")");
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceColumn.setPrefWidth(130);
        priceColumn.setCellFactory(column -> new TableCell<Item, Double>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                setText(empty || price == null ? null : String.format("%.2f", price));
            }
        });
        table.getColumns().add(priceColumn);

        // SortedList lets the user sort by clicking a column heading
        SortedList<Item> sorted = new SortedList<>(filtered);
        sorted.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sorted);
        table.setPlaceholder(new Label("No items to show"));

        // Low-stock rows are shown in red (except while selected)
        table.setRowFactory(view -> {
            TableRow<Item> row = new TableRow<Item>() {
                @Override
                protected void updateItem(Item item, boolean empty) {
                    super.updateItem(item, empty);
                    highlight(this);
                }
            };
            row.selectedProperty().addListener((obs, was, is) -> highlight(row));
            return row;
        });

        // Selecting a row copies its values into the form
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldItem, item) -> {
            if (item != null) {
                idField.setText(item.getId());
                idField.setDisable(true); // the ID of a saved item cannot change
                nameField.setText(item.getName());
                categoryBox.setValue(item.getCategory());
                quantityField.setText(String.valueOf(item.getQuantity()));
                priceField.setText(String.valueOf(item.getPrice()));
            } else {
                idField.setDisable(false);
            }
        });
    }

    private <T> void addColumn(String title, String property, double width) {
        TableColumn<Item, T> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        column.setPrefWidth(width);
        table.getColumns().add(column);
    }

    private void highlight(TableRow<Item> row) {
        Item item = row.getItem();
        boolean low = !row.isEmpty() && item != null && ReportService.isLowStock(item);
        row.setStyle(low && !row.isSelected() ? "-fx-background-color: #ffcccc;" : "");
    }

    private boolean loadItems() {
        try {
            items.setAll(fileHandler.load());
            return true;
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Could not read " + FILE_NAME + ": " + e.getMessage());
            return false;
        }
    }

    private void addItem() {
        if (idField.isDisabled()) {
            showAlert(Alert.AlertType.INFORMATION, "Click Clear before adding a new item.");
            return;
        }
        try {
            service.add(readForm());
            clearForm();
        } catch (IllegalArgumentException e) {
            showAlert(Alert.AlertType.ERROR, e.getMessage());
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Could not save: " + e.getMessage());
        }
    }

    private void updateItem() {
        if (table.getSelectionModel().getSelectedItem() == null) {
            showAlert(Alert.AlertType.INFORMATION, "Select an item to update.");
            return;
        }
        try {
            service.update(readForm());
            clearForm();
        } catch (IllegalArgumentException e) {
            showAlert(Alert.AlertType.ERROR, e.getMessage());
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Could not save: " + e.getMessage());
        }
    }

    private void deleteItem() {
        Item selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.INFORMATION, "Select an item to delete.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete '" + selected.getName() + "'?");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        try {
            service.delete(selected.getId());
            clearForm();
        } catch (IllegalArgumentException e) {
            showAlert(Alert.AlertType.ERROR, e.getMessage());
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Could not save: " + e.getMessage());
        }
    }

    private Item readForm() {
        return service.createItem(idField.getText(), nameField.getText(),
                categoryBox.getValue(), quantityField.getText(), priceField.getText());
    }

    private void clearForm() {
        table.getSelectionModel().clearSelection();
        idField.setDisable(false);
        idField.clear();
        nameField.clear();
        categoryBox.setValue(CATEGORIES[0]);
        quantityField.clear();
        priceField.clear();
    }

    private void updateSummary() {
        long low = ReportService.lowStockCount(items);
        summaryLabel.setText(String.format(
                "Items: %d     Total stock value: %s%.2f     Low stock (below %d): %d",
                items.size(), RUPEE, ReportService.totalValue(items),
                ReportService.LOW_STOCK_LIMIT, low));
        summaryLabel.setStyle(low > 0
                ? "-fx-text-fill: red; -fx-font-weight: bold;"
                : "-fx-text-fill: green; -fx-font-weight: bold;");
    }

    private void showAlert(Alert.AlertType type, String message) {
        new Alert(type, message).showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
