package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.JournalEntry;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.JournalQueries;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class JournalInputController extends BaseController {
    @FXML private TextArea contentArea;
    @FXML private Button submitButton;
    @FXML private Button cancelButton;

    private static final int TITLE_MAX_LENGTH = 50;
    private static final int CONTENT_MIN_LENGTH = 10;
    private static final int CONTENT_MAX_LENGTH = 5000;

    public void attachEvents() {
        bindResponseLabelVisibility();
        submitButton.setOnAction(e -> onSubmit());
        submitButton.disableProperty().bind(contentArea.textProperty().isEmpty());
        cancelButton.setOnAction(e -> onCancel());
    }

    private void onSubmit() {
        String rawContent = contentArea.getText();
        String content = rawContent != null ? rawContent.trim() : "";

        // Validate Input
        // Create journal object based on journal content
        // Future: process journal to find topics etc.
        // Pass journal and user to journal query to save journal

        if (content.length() < CONTENT_MIN_LENGTH) {
            displayError("Journal entry is too short. Please write at least " + CONTENT_MIN_LENGTH + " characters.");
            return;
        }
        if (content.length() > CONTENT_MAX_LENGTH) {
            displayError("Journal entry exceeds the limit of " + CONTENT_MAX_LENGTH + " characters.");
            return;
        }

        saveJournalEntry(content);
    }

    private void saveJournalEntry(String content) {
        try {
            // TODO: Process journal entry with ML.
            List<String> topics = new ArrayList<>();
            JournalEntry journal = new JournalEntry(app.getCurrentUser().getUserID(), LocalDate.now().format(DateTimeFormatter.ISO_DATE), content, topics, app.getSecretKey());
            System.out.println("Saving Entry");
            new JournalQueries(database).saveEntry(journal);
            displaySuccess("Journal entry saved successfully!");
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
