package com.example.tp3;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;

public class TicketPersistenceApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        DatabaseManager.initializeDatabase();
        TicketPersistenceService service = new TicketPersistenceService();

        Label titleLabel = new Label("TP 03 - Ticket Persistence");
        titleLabel.getStyleClass().add("page-title");

        TextField titleField = new TextField();
        TextField customerField = new TextField();
        TextField searchField = new TextField();
        ComboBox<String> priorityBox = new ComboBox<>();
        ComboBox<String> statusBox = new ComboBox<>();
        DatePicker datePicker = new DatePicker(LocalDate.now());
        TextArea descriptionArea = new TextArea();
        CheckBox urgentCheck = new CheckBox("Urgent");
        Label statusLabel = new Label("Pret.");
        statusLabel.getStyleClass().add("status-label");

        priorityBox.getItems().addAll("Faible", "Moyenne", "Haute", "Critique");
        priorityBox.setValue("Moyenne");
        statusBox.getItems().addAll("Nouveau", "En cours", "Resolu");
        statusBox.setValue("Nouveau");

        titleField.setPromptText("Titre");
        customerField.setPromptText("Client");
        searchField.setPromptText("Recherche titre/client");
        descriptionArea.setPromptText("Description");
        descriptionArea.setPrefRowCount(5);

        TableView<SupportTicket> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        TableColumn<SupportTicket, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<SupportTicket, String> titleCol = new TableColumn<>("Titre");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));

        TableColumn<SupportTicket, String> customerCol = new TableColumn<>("Client");
        customerCol.setCellValueFactory(new PropertyValueFactory<>("customerName"));

        TableColumn<SupportTicket, String> priorityCol = new TableColumn<>("Priorite");
        priorityCol.setCellValueFactory(new PropertyValueFactory<>("priority"));

        TableColumn<SupportTicket, LocalDate> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("createdAt"));

        TableColumn<SupportTicket, Boolean> urgentCol = new TableColumn<>("Urgent");
        urgentCol.setCellValueFactory(new PropertyValueFactory<>("urgent"));

        TableColumn<SupportTicket, String> statusCol = new TableColumn<>("Statut");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        table.getColumns().addAll(idCol, titleCol, customerCol, priorityCol, dateCol, urgentCol, statusCol);
        table.setItems(service.getTickets());

        Button addButton = new Button("Ajouter");
        Button updateButton = new Button("Mettre a jour");
        Button deleteButton = new Button("Supprimer");
        Button resetButton = new Button("Reinitialiser");
        Button reloadButton = new Button("Recharger");
        Button exportButton = new Button("Exporter CSV");

        updateButton.getStyleClass().add("button-secondary");
        resetButton.getStyleClass().add("button-secondary");
        reloadButton.getStyleClass().add("button-secondary");
        deleteButton.getStyleClass().add("button-danger");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        ColumnConstraints labelColumn = new ColumnConstraints();
        labelColumn.setMinWidth(90);
        labelColumn.setPrefWidth(100);
        ColumnConstraints fieldColumn = new ColumnConstraints();
        fieldColumn.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(labelColumn, fieldColumn);
        form.add(new Label("Titre"), 0, 0);
        form.add(titleField, 1, 0);
        form.add(new Label("Client"), 0, 1);
        form.add(customerField, 1, 1);
        form.add(new Label("Priorite"), 0, 2);
        form.add(priorityBox, 1, 2);
        form.add(new Label("Date"), 0, 3);
        form.add(datePicker, 1, 3);
        form.add(new Label("Description"), 0, 4);
        form.add(descriptionArea, 1, 4);
        form.add(new Label("Statut"), 0, 5);
        form.add(statusBox, 1, 5);
        form.add(urgentCheck, 1, 6);

        HBox row1 = new HBox(10, addButton, updateButton, deleteButton);
        row1.setAlignment(Pos.CENTER_LEFT);
        HBox row2 = new HBox(10, resetButton, reloadButton, exportButton);
        row2.setAlignment(Pos.CENTER_LEFT);
        VBox actions = new VBox(10, row1, row2);

        HBox searchBox = new HBox(10, new Label("Recherche"), searchField);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        VBox left = new VBox(12, titleLabel, form, actions, searchBox, statusLabel);
        left.setPadding(new Insets(16));
        left.setPrefWidth(560);
        left.getStyleClass().add("panel-card");

        VBox right = new VBox(table);
        right.setPadding(new Insets(16));
        VBox.setVgrow(table, Priority.ALWAYS);
        right.getStyleClass().add("table-card");

        BorderPane root = new BorderPane();
        root.setLeft(left);
        root.setCenter(right);

        Runnable clearForm = () -> {
            titleField.clear();
            customerField.clear();
            priorityBox.setValue("Moyenne");
            datePicker.setValue(LocalDate.now());
            descriptionArea.clear();
            urgentCheck.setSelected(false);
            statusBox.setValue("Nouveau");
            table.getSelectionModel().clearSelection();
        };

        addButton.setOnAction(event -> {
            try {
                SupportTicket ticket = new SupportTicket(
                    titleField.getText().trim(),
                    customerField.getText().trim(),
                    priorityBox.getValue(),
                    datePicker.getValue(),
                    descriptionArea.getText().trim(),
                    urgentCheck.isSelected(),
                    statusBox.getValue()
                );
                SupportTicket created = service.createTicket(ticket);
                table.setItems(service.getTickets());
                clearForm.run();
                statusLabel.setText("Ticket cree (id=" + created.getId() + ").");
            } catch (Exception e) {
                statusLabel.setText("Erreur ajout: " + e.getMessage());
            }
        });

        updateButton.setOnAction(event -> {
            SupportTicket selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                statusLabel.setText("Selectionnez un ticket a modifier.");
                return;
            }
            try {
                SupportTicket updated = new SupportTicket(
                    selected.getId(),
                    titleField.getText().trim(),
                    customerField.getText().trim(),
                    priorityBox.getValue(),
                    datePicker.getValue(),
                    descriptionArea.getText().trim(),
                    urgentCheck.isSelected(),
                    statusBox.getValue()
                );
                service.updateTicket(updated);
                table.setItems(service.getTickets());
                clearForm.run();
                statusLabel.setText("Ticket mis a jour.");
            } catch (Exception e) {
                statusLabel.setText("Erreur update: " + e.getMessage());
            }
        });

        deleteButton.setOnAction(event -> {
            SupportTicket selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                statusLabel.setText("Selectionnez un ticket a supprimer.");
                return;
            }
            service.deleteTicket(selected.getId());
            table.setItems(service.getTickets());
            clearForm.run();
            statusLabel.setText("Ticket supprime.");
        });

        resetButton.setOnAction(event -> {
            clearForm.run();
            table.setItems(service.getTickets());
            statusLabel.setText("Formulaire reinitialise.");
        });

        reloadButton.setOnAction(event -> {
            service.refresh();
            table.setItems(service.getTickets());
            statusLabel.setText("Donnees rechargees depuis SQLite.");
        });

        exportButton.setOnAction(event -> {
            try {
                TicketExporter.exportToCsv(service.getTickets(), "exports/tickets_export.csv");
                statusLabel.setText("Export CSV termine: exports/tickets_export.csv");
            } catch (IOException e) {
                statusLabel.setText("Erreur export CSV: " + e.getMessage());
            }
        });

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> {
            if (selected == null) {
                return;
            }
            titleField.setText(selected.getTitle());
            customerField.setText(selected.getCustomerName());
            priorityBox.setValue(selected.getPriority());
            datePicker.setValue(selected.getCreatedAt());
            descriptionArea.setText(selected.getDescription());
            urgentCheck.setSelected(selected.isUrgent());
            statusBox.setValue(selected.getStatus());
        });

        searchField.textProperty().addListener((obs, oldValue, keyword) -> {
            if (keyword == null || keyword.trim().isEmpty()) {
                table.setItems(service.getTickets());
            } else {
                table.setItems(FXCollections.observableArrayList(service.search(keyword)));
            }
        });

        Scene scene = new Scene(root, 1280, 700);
        scene.getStylesheets().add(
            getClass().getResource("/com/example/tp3/ticket-persistence.css").toExternalForm()
        );

        primaryStage.setTitle("TP 03 - JavaFX CRUD SQLite");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}