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

    private static final int TITLE_MIN_LENGTH = 3;
    private static final int TITLE_MAX_LENGTH = 50;
    private static final int CONTENT_MIN_LENGTH = 10;
    private static final int CONTENT_MAX_LENGTH = 5000;

    public void attachEvents() {
        bindResponseLabelVisibility();
        submitButton.setOnAction(e -> onSubmit());
        submitButton.disableProperty().bind(Bindings.or(titleField.textProperty().isEmpty(), contentArea.textProperty().isEmpty()));
        cancelButton.setOnAction(e -> onCancel());
    }

    private void onSubmit() {
        String rawTitle = titleField.getText();
        String rawContent = contentArea.getText();

        // 1. Sanitize (Remove leading/trailing whitespace)
        String title = rawTitle != null ? rawTitle.trim() : "";
        String content = rawContent != null ? rawContent.trim() : "";

        // Validate Input
        // Create journal object based on journal content
        // Future: process journal to find topics etc.
        // Pass journal and user to journal query to save journal

        if (title.length() < TITLE_MIN_LENGTH) {
            displayError("Title is too short. It must be at least " + TITLE_MIN_LENGTH + " characters.");
            return;
        }
        if (title.length() > TITLE_MAX_LENGTH) {
            displayError("Title is too long. Limit is " + TITLE_MAX_LENGTH + " characters.");
            return;
        }

        if (content.length() < CONTENT_MIN_LENGTH) {
            displayError("Journal entry is too short. Please write at least " + CONTENT_MIN_LENGTH + " characters.");
            return;
        }
        if (content.length() > CONTENT_MAX_LENGTH) {
            displayError("Journal entry exceeds the limit of " + CONTENT_MAX_LENGTH + " characters.");
            return;
        }

        // 4. Success Path
        saveJournalEntry(title, content);
    }

    private void saveJournalEntry(String title, String content) {
        try {
            // Create Journal object
            // e.g., app.getDatabase().getJournalQueries().addEntry(new Journal(...));

            System.out.println("Saving Entry: " + title);
            displaySuccess("Journal entry saved successfully!");
            titleField.clear();
            contentArea.clear();

        } catch (Exception e) {
            displayError("Failed to save journal. Please try again.");
            e.printStackTrace();
        }
    }

    private void onCancel() {
        app.switchToHome();
    }
}
