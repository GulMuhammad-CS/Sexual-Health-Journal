package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.JournalEntry;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.JournalQueries;

import java.util.List;

public class PreviousIndividualController extends BaseController {
    private JournalEntry journalEntry;
    private int currentIndex;

    @FXML private Label entryBox;
    @FXML private Label titleLabel;
    @FXML private Button nextButton;
    @FXML private Button previousButton;
    @FXML private Button delButton;
    @FXML private Button trueDelete;
    @FXML private Button cancelDelete;
    @FXML private GridPane warningPane;
    @Override
    public void attachEvents() {
        previousButton.setOnAction(event -> goToPrevious());
        nextButton.setOnAction(event -> goToNext());
        delButton.setOnAction(event -> startDeleteEntry());
        trueDelete.setOnAction(event->deleteEntry());
        warningPane.setVisible(false);
        cancelDelete.setOnAction(event->hideWarningPane());
    }private JournalEntry getNextJournalEntry(int index) {
        List<JournalEntry> journals = app.getPreviousJournals();
        if (index >= 0 && index < journals.size() - 1) {
            return journals.get(index + 1); //This function switches to the next journal entry
        }
        return null;
    }
    private void hideWarningPane(){
        warningPane.setVisible(false);
    }
    private JournalEntry getPreviousJournalEntry(int index) {
        List<JournalEntry> journals = app.getPreviousJournals();
        if (index > 0 && index < journals.size()) {
            return journals.get(index - 1);//This function switches to the previous journal entry
        }
        return null;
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

            JournalEntry previous = this.getPreviousJournalEntry(this.currentIndex);
            previousButton.setVisible(previous != null);

            JournalEntry next = this.getNextJournalEntry(this.currentIndex);
            nextButton.setVisible(next != null);
        }
    } //This replaces the generic text and is used when switching here in App

    private void goToPrevious() {
        JournalEntry previous = this.getPreviousJournalEntry(this.currentIndex);
        if (previous != null) {
            app.switchToReadPreviousJournal(this.currentIndex - 1);
        }
    }

    private void goToNext() {
        JournalEntry next = this.getNextJournalEntry(this.currentIndex);
        if (next != null) {
            app.switchToReadPreviousJournal(this.currentIndex + 1);
        }
    }

    private void deleteEntry() {
        JournalQueries jq = new JournalQueries(this.database);
        try {
            System.out.println("Deleting entry with database ID: " + this.journalEntry.getJournalID());
            jq.removeJournalEntry(app.getCurrentUser().getUserID(),this.journalEntry.getDate());
            app.switchToPreviousOverview(); // Switch AFTER deletion
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }private void startDeleteEntry(){
        warningPane.setVisible(true);
    }
}