package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.Digest;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.JournalEntry;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.JournalQueries;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.DigestGenerator;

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
    @FXML private Slider moodSlider;

    // Constants to validate journal length requirements
    private static final int CONTENT_MIN_LENGTH = 10;
    private static final int CONTENT_MAX_LENGTH = 5000;

    private final SimpleBooleanProperty journalWritten = new SimpleBooleanProperty(false);

    private int mood;

    public void attachEvents() {
        initialiseFormatting();
        bindResponseLabelVisibility();

        // disabling the content area initially
        contentArea.setDisable(true);

        // check if mood slider has been used
        moodSlider.valueProperty().addListener((observable, oldValue, newValue) -> {
            // setting value for mood var
            mood = newValue.intValue();
            // enable journal writing
            contentArea.setDisable(false);
        });

        // Button handling
        submitButton.setOnAction(e -> onSubmit());
        submitButton.disableProperty().bind(contentArea.textProperty().isEmpty());
        cancelButton.setOnAction(e -> onCancel());
    }
    private String getCustomPrompt(){
        DigestGenerator dg=new DigestGenerator(app);
        Digest d=dg.generateDigest();
        if(Math.random()<0.4&&d.getLeastFrequent()!=null){
            return ("It appears you've not talked about "+d.getLeastFrequent()+" in a while, why not expand on it?");
        }
        return "Capture your thoughts, feelings, and experiences.";
    }
    // Formats the window for the current date
    // If journal exists for current day, user cannot create another entry.
    public void initialiseFormatting() {
        String day = LocalDate.now().getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        headerLabel.setText("Write " + day + "'s journal entry...");
        journalPrompt.setText("My Sexual Health Reflection for " + day);
        journalBox.disableProperty().bind(journalWritten);
        try {
            if (new JournalQueries(database).journalEntryForDate(app.getCurrentUser().getUserID(), LocalDate.now().format(DateTimeFormatter.ISO_DATE))) {
                journalWritten.set(true);
                headerLabel.setText("You have already journaled today!");
                subheaderLabel.setText("Well done! Feel free to check out your previous journal entries.");
            }else if(app.getCurrentUser().getPreferences().isJournalProcessing()){
                subheaderLabel.setText(getCustomPrompt());
            }
        } catch (Exception e) {
            displayError("Internal error. Try reloading this page.");
            e.printStackTrace();
        }

    }

    private void onSubmit() {
        String rawContent = contentArea.getText();
        // Trims whitespace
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

    // Attempts to save a journal entry in the database
    private void saveJournalEntry(String content) {
        try {
            // TODO: Process journal entry with ML.
            List<String> topics = new ArrayList<>();
            // Executes Journal Save Query
            JournalEntry journal = new JournalEntry(app.getCurrentUser().getUserID(), LocalDate.now().format(DateTimeFormatter.ISO_DATE), content, topics, app.getSecretKey(), mood);

            if (app.getCurrentUser().getPreferences().isJournalProcessing()){
                app.getJournalProcessor().processJournalEntry(journal, app.getSecretKey());
            }
            new JournalQueries(database).saveEntry(journal);
            // Informs user
            displaySuccess("Journal entry saved successfully!");
            headerLabel.setText("Well done on writing today's journal entry!");
            subheaderLabel.setText("Feel free to check your previous entries or read a digest.");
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