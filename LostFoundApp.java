import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Campus Lost and Found Management System
 * JavaFX desktop application with local file-based persistence.
 */
public class LostFoundApp extends Application {
    private static final Path DATA_FILE = Paths.get("lost_found_items.txt");
    private final ObservableList<Item> items = FXCollections.observableArrayList();
    private TableView<Item> table;
    private Label summaryLabel;

    @Override
    public void start(Stage stage) {
        loadItems();

        Label heading = new Label("CAMPUS LOST & FOUND");
        heading.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #24345B;");
        Label subheading = new Label("Report, find and reunite campus belongings");
        subheading.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px;");

        TextField nameField = new TextField();
        nameField.setPromptText("Item name (e.g., Blue water bottle)");
        ComboBox<String> categoryBox = new ComboBox<>(FXCollections.observableArrayList(
                "Electronics", "Books & Notes", "ID Card", "Accessories", "Bags", "Other"));
        categoryBox.setPromptText("Category");
        ComboBox<String> typeBox = new ComboBox<>(FXCollections.observableArrayList("Lost", "Found"));
        typeBox.setValue("Lost");
        TextField descriptionField = new TextField();
        descriptionField.setPromptText("Description / identifying details");
        TextField locationField = new TextField();
        locationField.setPromptText("Campus location");
        TextField contactField = new TextField();
        contactField.setPromptText("Contact details");

        DatePicker datePicker = new DatePicker(LocalDate.now());

        Button reportButton = new Button("＋  Submit Report");
        reportButton.setStyle("-fx-background-color: #5B5BD6; -fx-text-fill: white; -fx-font-weight: bold;");

        GridPane form = new GridPane();
        form.setHgap(10); form.setVgap(10); form.setPadding(new Insets(15));
        form.add(new Label("Item name"), 0, 0); form.add(nameField, 1, 0);
        form.add(new Label("Category"), 2, 0); form.add(categoryBox, 3, 0);
        form.add(new Label("Report type"), 0, 1); form.add(typeBox, 1, 1);
        form.add(new Label("Description"), 2, 1); form.add(descriptionField, 3, 1);
        form.add(new Label("Location"), 0, 2); form.add(locationField, 1, 2);
        form.add(new Label("Contact"), 2, 2); form.add(contactField, 3, 2);
        form.add(new Label("Date"), 0, 3); form.add(datePicker, 1, 3);
        form.add(reportButton, 3, 3);
        for (int c = 0; c < 4; c++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(25);
            form.getColumnConstraints().add(cc);
        }

        table = new TableView<>();
        TableColumn<Item, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("itemId"));
        TableColumn<Item, String> nameCol = new TableColumn<>("Item");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        TableColumn<Item, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));
        TableColumn<Item, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        TableColumn<Item, String> locationCol = new TableColumn<>("Location");
        locationCol.setCellValueFactory(new PropertyValueFactory<>("location"));
        TableColumn<Item, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        TableColumn<Item, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        table.getColumns().addAll(idCol, nameCol, categoryCol, typeCol, locationCol, dateCol, statusCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        FilteredList<Item> filtered = new FilteredList<>(items, p -> true);
        table.setItems(filtered);

        TextField searchField = new TextField();
        searchField.setPromptText("Search by item, category or location...");
        ComboBox<String> typeFilter = new ComboBox<>(FXCollections.observableArrayList("All", "Lost", "Found"));
        typeFilter.setValue("All");
        ComboBox<String> statusFilter = new ComboBox<>(FXCollections.observableArrayList("All", "Open", "Claimed", "Returned"));
        statusFilter.setValue("All");

        Runnable applyFilters = () -> {
            String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
            String selectedType = typeFilter.getValue();
            String selectedStatus = statusFilter.getValue();
            filtered.setPredicate(item ->
                (query.isEmpty() || item.getItemName().toLowerCase().contains(query)
                    || item.getCategory().toLowerCase().contains(query)
                    || item.getLocation().toLowerCase().contains(query))
                && ("All".equals(selectedType) || item.getType().equals(selectedType))
                && ("All".equals(selectedStatus) || item.getStatus().equals(selectedStatus))
            );
        };
        searchField.textProperty().addListener((obs, oldV, newV) -> applyFilters.run());
        typeFilter.setOnAction(e -> applyFilters.run());
        statusFilter.setOnAction(e -> applyFilters.run());

        reportButton.setOnAction(e -> {
            if (nameField.getText().isBlank() || categoryBox.getValue() == null
                    || descriptionField.getText().isBlank() || locationField.getText().isBlank()
                    || contactField.getText().isBlank() || datePicker.getValue() == null) {
                showMessage(Alert.AlertType.WARNING, "Missing details", "Please complete all report fields.");
                return;
            }
            String id = "LF-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
            Item item = new Item(id, nameField.getText().trim(), categoryBox.getValue(),
                    descriptionField.getText().trim(), locationField.getText().trim(),
                    contactField.getText().trim(), typeBox.getValue(), "Open", datePicker.getValue().toString());
            items.add(item);
            appendItem(item);
            nameField.clear(); descriptionField.clear(); locationField.clear(); contactField.clear();
            categoryBox.setValue(null); typeBox.setValue("Lost"); datePicker.setValue(LocalDate.now());
            updateSummary();
            showMessage(Alert.AlertType.INFORMATION, "Report submitted", "Your report ID is " + id);
        });

        Button markClaimed = new Button("Mark Claimed");
        Button markReturned = new Button("Mark Returned");
        Button deleteButton = new Button("Delete Record");
        markClaimed.setOnAction(e -> updateSelectedStatus("Claimed"));
        markReturned.setOnAction(e -> updateSelectedStatus("Returned"));
        deleteButton.setOnAction(e -> deleteSelected());

        HBox filters = new HBox(10, new Label("Search:"), searchField,
                new Label("Type:"), typeFilter, new Label("Status:"), statusFilter);
        filters.setPadding(new Insets(10, 0, 10, 0));
        HBox actions = new HBox(10, markClaimed, markReturned, deleteButton);
        actions.setPadding(new Insets(10, 0, 0, 0));

        summaryLabel = new Label();
        summaryLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #24345B;");
        updateSummary();

        VBox root = new VBox(12, heading, subheading, form, new Separator(),
                new Label("Reported Items"), filters, table, actions, summaryLabel);
        root.setPadding(new Insets(22));
        root.setStyle("-fx-background-color: #F5F7FC;");
        stage.setTitle("Campus Lost and Found Management System");
        stage.setScene(new Scene(root, 1120, 700));
        stage.show();
    }

    private void loadItems() {
        if (!Files.exists(DATA_FILE)) return;
        try (BufferedReader reader = Files.newBufferedReader(DATA_FILE)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) {
                    try { items.add(Item.fromFileLine(line)); }
                    catch (RuntimeException ex) { System.err.println("Skipped invalid record: " + line); }
                }
            }
        } catch (IOException ex) {
            showMessage(Alert.AlertType.ERROR, "File error", "Could not read saved records: " + ex.getMessage());
        }
    }

    private void appendItem(Item item) {
        try (BufferedWriter writer = Files.newBufferedWriter(DATA_FILE,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            writer.write(item.toFileLine());
            writer.newLine();
        } catch (IOException ex) {
            showMessage(Alert.AlertType.ERROR, "File error", "Could not save report: " + ex.getMessage());
        }
    }

    private void saveAllItems() {
        try (BufferedWriter writer = Files.newBufferedWriter(DATA_FILE,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            for (Item item : items) {
                writer.write(item.toFileLine());
                writer.newLine();
            }
        } catch (IOException ex) {
            showMessage(Alert.AlertType.ERROR, "File error", "Could not update records: " + ex.getMessage());
        }
    }

    private void updateSelectedStatus(String status) {
        Item selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage(Alert.AlertType.WARNING, "Select a record", "Choose an item from the table first.");
            return;
        }
        int index = items.indexOf(selected);
        if (index >= 0) {
            Item updated = new Item(selected.getItemId(), selected.getItemName(), selected.getCategory(),
                    selected.getDescription(), selected.getLocation(), selected.getContact(),
                    selected.getType(), status, selected.getDate());
            items.set(index, updated);
            saveAllItems();
            updateSummary();
        }
    }

    private void deleteSelected() {
        Item selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage(Alert.AlertType.WARNING, "Select a record", "Choose an item to delete.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete report " + selected.getItemId() + "?", ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText("Confirm deletion");
        if (confirm.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            items.remove(selected);
            saveAllItems();
            updateSummary();
        }
    }

    private void updateSummary() {
        long lost = items.stream().filter(i -> i.getType().equals("Lost")).count();
        long found = items.stream().filter(i -> i.getType().equals("Found")).count();
        long returned = items.stream().filter(i -> i.getStatus().equals("Returned")).count();
        if (summaryLabel != null) {
            summaryLabel.setText("Total reports: " + items.size() + "     Lost: " + lost
                    + "     Found: " + found + "     Returned: " + returned);
        }
    }

    private void showMessage(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
