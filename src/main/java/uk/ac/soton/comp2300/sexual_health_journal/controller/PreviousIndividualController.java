package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.JournalEntry;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.JournalQueries;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.TopicAnalysis;

import java.util.List;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

public class PreviousIndividualController extends BaseController {
    private JournalEntry journalEntry;
    private int currentIndex;

    @FXML private TextArea entryBox;
    @FXML private Label titleLabel;
    @FXML private Button nextButton;
    @FXML private Button previousButton;
    @FXML private Button editButton;
    @FXML private Button delButton;
    @FXML private Slider moodSlider;
    @FXML private Label mainTopicText;

    @Override
    public void attachEvents() {
        // Button event handling
        previousButton.setOnAction(event -> goToPrevious());
        editButton.setOnAction(event -> editJournal());
        nextButton.setOnAction(event -> goToNext());
        delButton.setOnAction(event -> onDelete());
    }

    // Allows the user to edit a journal
    private void editJournal(){
        try {
            app.switchToEditJournal(this.journalEntry.getContent(app.getSecretKey()),this.journalEntry.getMood());
        } catch (Exception e) {
            System.out.println("System Error: Error when trying to edit journals.");
            e.printStackTrace();
        }
    }
    // This function switches to the next journal entry
    private JournalEntry getNextJournalEntry(int index) {
        List<JournalEntry> journals = app.getPreviousJournals();
        if (index >= 0 && index < journals.size() - 1) {
            return journals.get(index + 1);
        }
        return null;
    }

    // This function switches to the previous journal entry
    private JournalEntry getPreviousJournalEntry(int index) {
        List<JournalEntry> journals = app.getPreviousJournals();
        if (index > 0 && index < journals.size()) {
            return journals.get(index - 1);
        }
        return null;
    }

    // Populates the UI with a journal entry's contents
    public void setJournalEntry(JournalEntry journalEntry, int index) {
        this.journalEntry = journalEntry;
        this.currentIndex = index;

        if (journalEntry != null) {
            try {
                entryBox.setText(this.journalEntry.getContent(app.getSecretKey()));
            } catch (Exception e) {
                app.switchToHome();
                System.out.println("Error");
            }

            // Only today's journal is editable
            if (!this.journalEntry.getDate().equals(LocalDate.now().toString())) {
                editButton.setVisible(false);
            }

            // Populates journal information
            titleLabel.setText(this.journalEntry.getDate());
            moodSlider.setValue(this.journalEntry.getMood());
            Map<String, TopicAnalysis> analysisMap = this.journalEntry.getAnalysisMap(app.getSecretKey());

            // Finds main topic discussed in journal (if applicable)
            String mainTopic = analysisMap.entrySet().stream()
                    .filter(entry -> !entry.getKey().equals("General"))
                    .max((entry1, entry2) -> {
                        int freq1 = entry1.getValue().getFrequency();
                        int freq2 = entry2.getValue().getFrequency();

                        // compare by frequency
                        if (freq1 != freq2) {
                            return Integer.compare(freq1, freq2);
                        }

                        // comparing by Average Sentiment
                        // the comparison must be reversed to allow the more negative sentiment topic can be the one displayed
                        double sentiment1 = entry1.getValue().getAverageSentiment();
                        double sentiment2 = entry2.getValue().getAverageSentiment();

                        return Double.compare(sentiment2, sentiment1);
                    })
                    .map(Map.Entry::getKey)
                    .orElse("General");

            // Displays main topic if opted-in
            if(app.getCurrentUser().getPreferences().isJournalProcessing()){
                mainTopicText.setText("Today's Core Theme: " + mainTopic);
            }

            JournalEntry previous = this.getPreviousJournalEntry(this.currentIndex);
            previousButton.setVisible(previous != null);

            JournalEntry next = this.getNextJournalEntry(this.currentIndex);
            nextButton.setVisible(next != null);
        }
    }

    // Navigates to the previous journal entry (chronologically) if possible
    private void goToPrevious() {
        JournalEntry previous = this.getPreviousJournalEntry(this.currentIndex);
        if (previous != null) {
            app.switchToReadPreviousJournal(this.currentIndex - 1);
        }
    }

    // Navigates to the next journal entry (chronologically) if possible
    private void goToNext() {
        JournalEntry next = this.getNextJournalEntry(this.currentIndex);
        if (next != null) {
            app.switchToReadPreviousJournal(this.currentIndex + 1);
        }
    }

    // Attempts to delete the current journal entry
    private void deleteEntry() {
        JournalQueries jq = new JournalQueries(this.database);
        try {
            System.out.println("Deleting entry with database ID: " + this.journalEntry.getJournalID());
            jq.removeJournalEntry(app.getCurrentUser().getUserID(),this.journalEntry.getDate());
            app.switchToPreviousOverview(); // Switch AFTER deletion
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Creates a popup to confirm whether the user actually wants to delete an entry
    private void onDelete() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Deletion");
        alert.setHeaderText("Delete Journal Entry");
        alert.setContentText("Are you sure you want to delete this entry? This action cannot be undone.");

        alert.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.YES) {
            deleteEntry();
        } else {
            System.out.println("Deletion cancelled by user.");
        }
    }
}