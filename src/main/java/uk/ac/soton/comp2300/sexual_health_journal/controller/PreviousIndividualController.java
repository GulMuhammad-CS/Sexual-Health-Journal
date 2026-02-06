package uk.ac.soton.comp2300.sexual_health_journal.controller;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.JournalEntry;

public class PreviousIndividualController extends BaseController {
    private JournalEntry journalEntry;
    @FXML private Label entryBox;
    @FXML private Label titleLabel;
    @FXML private Button nextButton;
    @FXML private Button previousButton;
    @FXML private Button delButton;

    @Override
    public void attachEvents() {
        // Add button click handlers here
        previousButton.setOnAction(event -> goToPrevious());
        nextButton.setOnAction(event -> goToNext());
        delButton.setOnAction(event -> deleteEntry());
    }
    public void setJournalEntry(JournalEntry journalEntry) {
        this.journalEntry = journalEntry;
        if (journalEntry != null) {
            entryBox.setText(this.journalEntry.getDummyContent());
            titleLabel.setText(this.journalEntry.getDummyDate());

            // Update button visibility
            JournalEntry previous = app.getPreviousJournalEntry(this.journalEntry);
            previousButton.setVisible(previous != null);

            JournalEntry next = app.getNextJournalEntry(this.journalEntry);
            nextButton.setVisible(next != null);
        }
    }
    private void goToPrevious() {
        JournalEntry previous = app.getPreviousJournalEntry(this.journalEntry);
        if (previous != null) {
            app.switchToReadPreviousJournal(previous.getDummyID());
        }
    }
    private void goToNext() {
        JournalEntry next = app.getNextJournalEntry(this.journalEntry);
        if (next != null) {
            app.switchToReadPreviousJournal(next.getDummyID());
        }
    }
    private void deleteEntry() {
        //Need to actually do lol but want to discuss more on
    }
}