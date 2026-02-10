package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.JournalEntry;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.JournalQueries;

import java.util.List;
import java.util.Optional;

public class PreviousIndividualController extends BaseController {
    private JournalEntry journalEntry;
    private int currentIndex;

    @FXML private TextArea entryBox;
    @FXML private Label titleLabel;
    @FXML private Button nextButton;
    @FXML private Button previousButton;
    @FXML private Button delButton;
    @Override
    public void attachEvents() {
        previousButton.setOnAction(event -> goToPrevious());
        nextButton.setOnAction(event -> goToNext());
        delButton.setOnAction(event -> onDelete());

    }

    private JournalEntry getNextJournalEntry(int index) {
        List<JournalEntry> journals = app.getPreviousJournals();
        if (index >= 0 && index < journals.size() - 1) {
            return journals.get(index + 1); //This function switches to the next journal entry
        }
        return null;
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
    }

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