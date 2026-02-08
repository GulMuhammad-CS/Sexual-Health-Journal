package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.JournalEntry;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.JournalQueries;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class JournalInputController extends BaseController {
    @FXML private Label headerLabel;
    @FXML private Label subheaderLabel;
    @FXML private VBox journalBox;
    @FXML private Label journalPrompt;
    @FXML private TextArea contentArea;
    @FXML private Button submitButton;
    @FXML private Button cancelButton;

    private static final int CONTENT_MIN_LENGTH = 10;
    private static final int CONTENT_MAX_LENGTH = 5000;
    private SimpleBooleanProperty journalWritten = new SimpleBooleanProperty(false);

    public void attachEvents() {
        initialiseFormatting();
        bindResponseLabelVisibility();
        submitButton.setOnAction(e -> onSubmit());
        submitButton.disableProperty().bind(contentArea.textProperty().isEmpty());
        cancelButton.setOnAction(e -> onCancel());
    }

    public void initialiseFormatting() {
        String day = LocalDate.now().getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        headerLabel.setText("Write " + day + "'s journal entry...");
        journalPrompt.setText("My Sexual Health Reflection for " + day);
        journalBox.disableProperty().bind(journalWritten);
        try {
            if (new JournalQueries(database).journalEntryForDate(app.getCurrentUser().getUserID(), LocalDate.now().format(DateTimeFormatter.ISO_DATE))) {
                journalWritten.set(true);
                subheaderLabel.setText("You have already submitted a journal entry for today. Well done!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private void onSubmit() {
        String rawContent = contentArea.getText();
        String content = rawContent != null ? rawContent.trim() : "";

        // Input Validation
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
            // Executes Journal Save Query
            JournalEntry journal = new JournalEntry(app.getCurrentUser().getUserID(), LocalDate.now().format(DateTimeFormatter.ISO_DATE), content, topics, app.getSecretKey());
            new JournalQueries(database).saveEntry(journal);
            // Informs user
            displaySuccess("Journal entry saved successfully!");
            subheaderLabel.setText("Well done on writing today's journal entry!");
            contentArea.clear();
            journalWritten.set(true);
        } catch (Exception e) {
            // Displays error if journal could not save
            displayError("Failed to save journal. Please try again.");
            e.printStackTrace();
        }
    }

    private void onCancel() {
        app.switchToHome();
    }
}
