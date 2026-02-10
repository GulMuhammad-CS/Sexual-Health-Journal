package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.JournalEntry;

import java.util.List;

public class HomeController extends BaseController {
    int currentHighest;
    public void setCurrentHighest(int currentHighest) {
        int size = app.getPreviousJournals().size();
        if (size == 0) {
            this.currentHighest = -1;
            PreviousEntriesButton.setDisable(true);
            MoreEntriesButton.setDisable(true);
            return;
        }
        this.currentHighest = Math.max(0, Math.min(currentHighest, size - 1));
        System.out.println("Current Highest: " + this.currentHighest);
        PreviousEntriesButton.setDisable(this.currentHighest >= size - 1);
        MoreEntriesButton.setDisable(this.currentHighest <= 2);
    }

    private void NewerEntries(){
        List<JournalEntry> arrEntries=app.getPreviousJournals();
        this.setCurrentHighest(this.currentHighest+3);
        UpdateEntries();
    }
    private void OlderEntries(){
        List<JournalEntry> arrEntries=app.getPreviousJournals();
        this.setCurrentHighest(this.currentHighest-3);
        UpdateEntries();
    }
    private void UpdateEntries(){
        List<JournalEntry> arrEntries=app.getPreviousJournals();
        if(this.currentHighest==-1){
            PreviousJournal1.setText("");
            PreviousJournal2.setText("");
            PreviousJournal3.setText("");
            PreviousJournal1.setOnAction(null);
            PreviousJournal2.setOnAction(null);
            PreviousJournal3.setOnAction(null);
            PreviousEntriesButton.setDisable(true);
        }else if(this.currentHighest==0){
            PreviousJournal2.setText("");
            PreviousJournal3.setText("");
            PreviousJournal2.setOnAction(null);
            PreviousJournal3.setOnAction(null);
            PreviousJournal1.setText(arrEntries.get(this.currentHighest).getDate());
            PreviousJournal1.setOnAction((ActionEvent event) -> {
                app.switchToReadPreviousJournal(this.currentHighest);
            });
        }else if(this.currentHighest==1){
            PreviousJournal1.setText(arrEntries.get(this.currentHighest).getDate());
            PreviousJournal2.setText(arrEntries.get(this.currentHighest-1).getDate());
            PreviousJournal3.setText("");
            PreviousJournal3.setOnAction(null);
            PreviousJournal1.setOnAction((ActionEvent event) -> {
                app.switchToReadPreviousJournal(this.currentHighest);
            });
            PreviousJournal2.setOnAction((ActionEvent event) -> {
                app.switchToReadPreviousJournal(this.currentHighest - 1);
            });
        }else {
            PreviousJournal1.setText(arrEntries.get(this.currentHighest).getDate());
            PreviousJournal2.setText(arrEntries.get(this.currentHighest - 1).getDate());
            PreviousJournal3.setText(arrEntries.get(this.currentHighest - 2).getDate());
            PreviousJournal1.setOnAction((ActionEvent event) -> {
                app.switchToReadPreviousJournal(this.currentHighest);
            });
            PreviousJournal2.setOnAction((ActionEvent event) -> {
                app.switchToReadPreviousJournal(this.currentHighest - 1);
            });
            PreviousJournal3.setOnAction((ActionEvent event) -> {
                app.switchToReadPreviousJournal(this.currentHighest - 2);
            });
        }
    }

    @Override
    public void attachEvents() {
        InputButton.setOnAction((ActionEvent event) -> {app.switchToJournalInput();});
        List<JournalEntry> arrEntries=app.getPreviousJournals();
        PreviousEntriesButton.setOnAction((ActionEvent event) -> {this.NewerEntries();});
        MoreEntriesButton.setOnAction((ActionEvent event) -> {this.OlderEntries();});
        this.setCurrentHighest(arrEntries.size()-1);
        this.UpdateEntries();
        titleLabel.setText(app.getMessage());
    }
    @FXML private Button InputButton;
    @FXML private Button PreviousJournal1;
    @FXML private Button PreviousJournal2;
    @FXML private Button PreviousJournal3;
    @FXML private Button MoreEntriesButton;
    @FXML private Button PreviousEntriesButton;
    @FXML private Label titleLabel;
}
