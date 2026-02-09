package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.JournalEntry;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.JournalQueries;

public class PreviousIndividualController extends BaseController {
    private JournalEntry journalEntry;
    private int currentIndex;

    @FXML private Label entryBox;
    @FXML private Label titleLabel;
    @FXML private Button nextButton;
    @FXML private Button previousButton;
    @FXML private Button delButton;

    @Override
    public void attachEvents() {
        previousButton.setOnAction(event -> goToPrevious());
        nextButton.setOnAction(event -> goToNext());
        delButton.setOnAction(event -> deleteEntry());
    }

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
            titleLabel.setText(this.journalEntry.getDate());

            JournalEntry previous = app.getPreviousJournalEntry(this.currentIndex);
            previousButton.setVisible(previous != null);

            JournalEntry next = app.getNextJournalEntry(this.currentIndex);
            nextButton.setVisible(next != null);
        }
    }

    private void goToPrevious() {
        JournalEntry previous = app.getPreviousJournalEntry(this.currentIndex);
        if (previous != null) {
            app.switchToReadPreviousJournal(this.currentIndex - 1);
        }
    }

    private void goToNext() {
        JournalEntry next = app.getNextJournalEntry(this.currentIndex);
        if (next != null) {
            app.switchToReadPreviousJournal(this.currentIndex + 1);
        }
    }

    private void deleteEntry() {
        JournalQueries jq = new JournalQueries(this.database);
        try {
            // Use the actual database ID from the journal entry
            System.out.println("Deleting entry with database ID: " + this.journalEntry.getJournalID());
            jq.deleteEntry(this.journalEntry.getJournalID());
            app.switchToPreviousOverview(); // Switch AFTER deletion
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}