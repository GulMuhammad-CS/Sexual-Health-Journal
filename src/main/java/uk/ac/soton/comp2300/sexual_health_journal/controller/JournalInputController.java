package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.Digest;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.JournalEntry;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.JournalQueries;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.DigestGenerator;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.JournalTopic;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.SafetyNet;


import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class JournalInputController extends BaseController {
    @FXML private Label headerLabel;
    @FXML private VBox journalBox;
    @FXML private Label journalPrompt;
    @FXML private TextArea contentArea;
    @FXML private Label subheaderLabel;
    @FXML private Button submitButton;
    @FXML private Button cancelButton;
    @FXML private Slider moodSlider;
    private boolean EditOverride=false;
    // Constants to validate journal length requirements
    private static final int CONTENT_MIN_LENGTH = 10;
    private static final int CONTENT_MAX_LENGTH = 5000;

    SafetyNet safetyNet = new SafetyNet();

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
        }if(this.EditOverride){
            return ("Edit your journal to try and talk about what's happend since writing.");
        }
        return "Capture your thoughts, feelings, and experiences.";
    }

    private String getRandomTopic() {
        JournalTopic topic = JournalTopic.values()[new Random().nextInt(JournalTopic.values().length)];
        return Arrays.stream(topic.name().split("_"))
                .map(word -> word.charAt(0) + word.substring(1).toLowerCase())
                .collect(Collectors.joining(" "));
    }

    public void importEditJournal(String journal, int existingMood) {
        this.attachEvents();
        this.EditOverride = true;
        journalBox.disableProperty().unbind();
        journalBox.setDisable(false);
        contentArea.setDisable(false);
        this.contentArea.setText(journal);
        this.mood = existingMood;
        moodSlider.setValue(existingMood);
        moodSlider.setDisable(false);
        headerLabel.setText("Feel like there's something you missed?");
        journalPrompt.setText(getCustomPrompt());

    }

    public void initialiseFormatting() { // Done to make the text go over multiple lines
        String day = LocalDate.now().getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        headerLabel.setText("Write " + day + "'s journal entry...");
        journalPrompt.setText("My Sexual Health Reflection for " + day);
        journalBox.disableProperty().bind(journalWritten);
        try {
            if (new JournalQueries(database).journalEntryForDate(app.getCurrentUser().getUserID(), LocalDate.now().format(DateTimeFormatter.ISO_DATE))&& (!this.EditOverride)) {
                journalWritten.set(true);
                headerLabel.setText("You have already journaled today!");
                journalPrompt.setText("Well done! Feel free to check out your previous journal entries.");
            } else if (app.getCurrentUser().getPreferences().isJournalProcessing()) {
                journalPrompt.setText(getCustomPrompt());
            } else if (Math.random()<0.2) {
                journalPrompt.setText("One topic we think is important to sexual health is " + getRandomTopic() + ". Try talking about it if you think it applies to you.");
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
        String riskType = safetyNet.analyzeRisk(content);
        if ("SELF_HARM".equals(riskType) || "ABUSE".equals(riskType) || "MEDICAL".equals(riskType)) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Help is Always Available");
            alert.setHeaderText("We're here for you");
            alert.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);

            VBox vBox = new VBox();
            Text message = new Text();
            message.setWrappingWidth(420);

            if ("SELF_HARM".equals(riskType)) {
                message.setText("It looks like you are going through a really difficult time right now. " +
                        "This burden should not be carried alone, and support is always available.\n\n" +
                        "EMERGENCY:\n" +
                        "• If you are in immediate danger, call 999 or go to the nearest A&E.\n\n" +
                        "CONFIDENTIAL SUPPORT (24/7):\n" +
                        "• Samaritans: Call 116 123 (Free, anytime)\n" +
                        "• Shout: Text 'SHOUT' to 85258 (Free text support)\n" +
                        "• NHS 111: Dial 111 for urgent health advice\n\n" +
                        "Please note this application is not a substitute for speaking to a trained medical professional, and we highly encourage you to do so. Do you still want to save this entry?");
            } else if ("ABUSE".equals(riskType)) {
                message.setText("It sounds like you may have experienced something deeply distressing. " +
                        "Please know that whatever happened is not your fault, and you do not have to navigate this alone.\n\n" +
                        "EMERGENCY:\n" +
                        "• If you are in immediate danger, call 999 or go to the nearest A&E.\n\n" +
                        "CONFIDENTIAL SUPPORT:\n" +
                        "• National Domestic Abuse Helpline: Call 0808 2000 247 (Free, 24/7)\n" +
                        "• Rape Crisis: Call 0808 500 2222 (Free, 24/7)\n" +
                        "• Yellow Door (Southampton): Call 023 8063 6313 (Local support)\n" +
                        "• The Survivors Trust: Call 08088 010818 (Free helpline)\n\n" +
                        "If you believe this message to be incorrect, please consider rephrasing your entry. Do you still want to save this entry?");
            } else if ("MEDICAL".equals(riskType)) {
                message.setText("It sounds like you may have experienced something deeply distressing. " +
                        "For medical emergencies, please immediately reach out to public services.\n\n" +
                        "EMERGENCY:\n" +
                        "• If you are in immediate danger, call 999 or go to the nearest A&E.\n\n" +
                        "NON-EMERGENCY:\n" +
                        "• NHS 111: Dial 111 for urgent health advice in a non-emergency\n\n" +
                        "If you believe this message to be incorrect, please consider rephrasing your entry. Do you still want to save this entry?");
            }

            vBox.getChildren().add(message);
            alert.getDialogPane().setContent(vBox);
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.YES) {
                saveJournalEntry(content);
            }
            return;
        }

        saveJournalEntry(content);
    }

    // Attempts to save a journal entry in the database
    private void saveJournalEntry(String content) {
        try {
            List<String> topics = new ArrayList<>();
            // Executes Journal Save Query
            if(this.EditOverride){
                this.EditOverride=false;
                JournalQueries jq=new JournalQueries(database);
                jq.removeJournalEntry(app.getCurrentUser().getUserID(),LocalDate.now().format(DateTimeFormatter.ISO_DATE));
            }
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