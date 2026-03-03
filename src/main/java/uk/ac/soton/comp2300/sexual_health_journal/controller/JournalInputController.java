package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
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

public class JournalInputController extends BaseController {
    @FXML private Label headerLabel;
    @FXML private VBox journalBox;
    @FXML private Label journalPrompt;
    @FXML private TextArea contentArea;
    @FXML private Label subheaderLabel;
    @FXML private Button submitButton;
    @FXML private Button cancelButton;
    @FXML private Slider moodSlider;

    // Constants to validate journal length requirements
    private static final int CONTENT_MIN_LENGTH = 10;
    private static final int CONTENT_MAX_LENGTH = 5000;

    SafetyNet safetyNet=new  SafetyNet();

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
    }private String getRandomTopic() {
        JournalTopic topic = JournalTopic.values()[new Random().nextInt(JournalTopic.values().length)];
        return Arrays.stream(topic.name().split("_"))
                .map(word -> word.charAt(0) + word.substring(1).toLowerCase())
                .collect(Collectors.joining(" "));
    }
    public void initialiseFormatting() { //Done to make the text go over multiple lines
        String day = LocalDate.now().getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        headerLabel.setText("Write " + day + "'s journal entry...");
        journalPrompt.setText("My Sexual Health Reflection for " + day);
        journalBox.disableProperty().bind(journalWritten);
        try {
            if (new JournalQueries(database).journalEntryForDate(app.getCurrentUser().getUserID(), LocalDate.now().format(DateTimeFormatter.ISO_DATE))) {
                journalWritten.set(true);
                headerLabel.setText("You have already journaled today!");
                journalPrompt.setText("Well done! Feel free to check out your previous journal entries.");
            }else if(app.getCurrentUser().getPreferences().isJournalProcessing()){
                journalPrompt.setText(getCustomPrompt());
            }else if(Math.random()<0.2){
                journalPrompt.setText("One important topic regarding sexual health is "+getRandomTopic()+" consider talking about it");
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
        Alert alert  = new Alert(AlertType.INFORMATION);
        alert.setTitle("Help is Always Available");
        alert.setHeaderText("We're here for you");
        VBox vBox = new VBox();
        Text message = new Text();
        String riskType = safetyNet.analyzeRisk(content);
        if ("SELF_HARM".equals(riskType)) {
            String text="It looks like you are going through a really difficult time right now. " +
                    "This burden should not be carried alone, and support is always available.\n\n" +
                    "EMERGENCY:\n" +
                    "• If you are in immediate danger, call 999 or go to the nearest A&E.\n\n" +
                    "CONFIDENTIAL SUPPORT (24/7):\n" +
                    "• Samaritans: Call 116 123 (Free, anytime)\n" +
                    "• Shout: Text 'SHOUT' to 85258 (Free text support)\n" +
                    "• NHS 111: Dial 111 for urgent health advice\n"+
                    "Please note this application is not a substitute for speaking to a trained medical professional, and we high encourage you to do so";
            Text selfHarmMessage = new Text(text);
            selfHarmMessage.setWrappingWidth(400);
            message.setText(text);
            message.setWrappingWidth(400);
            vBox.getChildren().addAll(selfHarmMessage);
            alert.getDialogPane().setContent(vBox);
            alert.showAndWait();
            return;
        }
        if ("ABUSE".equals(riskType)) {
            String abuseMessageBody =
                    "It sounds like you may have experienced something deeply distressing. " +
                            "Please know that whatever happened is not your fault, and you do not have to navigate this alone.\n\n" +
                            "EMERGENCY:\n" +
                            "• If you are in immediate danger, call 999 or go to the nearest A&E.\n\n" +
                            "CONFIDENTIAL SUPPORT:\n" +
                            "• National Domestic Abuse Helpline: Call 0808 2000 247 (Free, 24/7)\n" +
                            "• Rape Crisis: Call 0808 500 2222 (Free, 24/7)\n" +
                            "• Yellow Door (Southampton): Call 023 8063 6313 (Local support for sexual/domestic abuse)\n" +
                            "• The Survivors Trust: Call 08088 010818 (Free helpline)\n"+
                            "If you believe this message to be incorrect, please consider rephrasing your entry\n"+
                            "Please note this application is not a substitute for speaking to a trained medical professional";

            Text abuseMessage = new Text(abuseMessageBody);
            abuseMessage.setWrappingWidth(420);
            vBox.getChildren().addAll(abuseMessage);
            alert.getDialogPane().setContent(vBox);
            alert.showAndWait();
            return;
        }
        if ("MEDICAL".equals(riskType)) {
            String medicalMessageBody =
                    "It sounds like you may have experienced something deeply distressing. " +
                            "For medical emergencies, please immediately reach out to public services .\n\n" +
                            "EMERGENCY:\n" +
                            "• If you are in immediate danger, call 999 or go to the nearest A&E.\n\n" +
                            "NON-EMERGENCY:\n" +
                            "• National Domestic Abuse Helpline: Call 0808 2000 247 (Free, 24/7)\n" +                            "• Rape Crisis: Call 0808 500 2222 (Free, 24/7)\n" +
                            "• Yellow Door (Southampton): Call 023 8063 6313 (Local support for sexual/domestic abuse)\n" +
                            "• NHS 111: Dial 111 for urgent health advice in a non-emergency\n"+
                            "If you believe this message to be incorrect, please consider rephrasing your entry\n"+
                            "Please note this application is not a substitute for speaking to a trained medical professional";

            Text medicalMessage = new Text(medicalMessageBody);
            medicalMessage.setWrappingWidth(420);
            vBox.getChildren().addAll(medicalMessage);
            alert.getDialogPane().setContent(vBox);
            alert.showAndWait();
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