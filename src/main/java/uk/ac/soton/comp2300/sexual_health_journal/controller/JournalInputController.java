package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class JournalInputController extends BaseController {
    @FXML private TextField titleField;
    @FXML private TextArea contentArea;
    @FXML private Button submitButton;
    @FXML private Button cancelButton;
    @FXML private Label responseLabel;

    public void attachEvents() {
        submitButton.setOnAction(e -> onSubmit());
        submitButton.disableProperty().bind(Bindings.or(titleField.textProperty().isEmpty(), contentArea.textProperty().isEmpty()));
        cancelButton.setOnAction(e -> onCancel());
    }

    private void onSubmit() {
        // Validate Input
        // Create journal object based on journal content
        // Future: process journal to find topics etc.
        // Pass journal and user to journal query to save journal
        if (titleField.getText().isEmpty()) {

        }
    }

    private void onCancel() {
        app.switchToHome();
    }
}
