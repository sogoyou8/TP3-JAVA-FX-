package com.example.tp3;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.time.LocalDate;

public class TicketEditorController {

    @FXML
    private TextField titleField;
    @FXML
    private TextField customerField;
    @FXML
    private ComboBox<String> priorityBox;
    @FXML
    private DatePicker datePicker;
    @FXML
    private TextArea descriptionArea;
    @FXML
    private CheckBox urgentCheck;
    @FXML
    private ComboBox<String> statusBox;
    @FXML
    private Label statusLabel;

    private final TicketPersistenceService service = new TicketPersistenceService();

    @FXML
    public void initialize() {
        DatabaseManager.initializeDatabase();
        priorityBox.getItems().addAll("Faible", "Moyenne", "Haute", "Critique");
        statusBox.getItems().addAll("Nouveau", "En cours", "Resolu");
        datePicker.setValue(LocalDate.now());
        priorityBox.setValue("Moyenne");
        statusBox.setValue("Nouveau");
    }

    @FXML
    public void handleSave() {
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
            service.createTicket(ticket);
            statusLabel.setText("Ticket enregistre.");
            handleReset();
        } catch (Exception e) {
            statusLabel.setText("Erreur: " + e.getMessage());
        }
    }

    @FXML
    public void handleReset() {
        titleField.clear();
        customerField.clear();
        priorityBox.setValue("Moyenne");
        datePicker.setValue(LocalDate.now());
        descriptionArea.clear();
        urgentCheck.setSelected(false);
        statusBox.setValue("Nouveau");
    }
}