package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.JournalEntry;

import java.util.Collections;
import java.util.List;

public class PreviousOverviewController extends BaseController {

    @FXML
    private TableView<JournalEntry> journalTable;

    @FXML
    private TableColumn<JournalEntry, Void> dateColumn;

    @Override
    public void attachEvents() {
        setupTable();
        loadJournalData();
    }

    private void setupTable() {
        journalTable.setSelectionModel(null);
        dateColumn.setCellFactory(param -> new TableCell<JournalEntry, Void>() {
            private final Button viewButton = new Button();
            {
                viewButton.setMaxWidth(Double.MAX_VALUE);
                viewButton.setPrefHeight(40);
                viewButton.getStyleClass().add("journal-button");
                viewButton.setOnAction(event -> {
                    int displayIndex = getIndex();
                    JournalEntry journal = getTableView().getItems().get(displayIndex);
                    handleJournalClick(journal, displayIndex);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    JournalEntry journal = getTableView().getItems().get(getIndex());
                    viewButton.setText(journal.getDate());
                    setGraphic(viewButton);
                }
            }
        }); // This establishes the table holding that holds all buttons corresponding to existing entries
    }

    // TODO: moving journal query inside this function, with proper error handling
    private void loadJournalData() {
        List<JournalEntry> journals = app.getPreviousJournals();
        Collections.reverse(journals);
        ObservableList<JournalEntry> data = FXCollections.observableArrayList(journals);
        journalTable.setItems(data); // This populates the table
    }

    // This procedurally sets the functions or the buttons made to be switchToReadPreviousJournal
    private void handleJournalClick(JournalEntry journal, int displayIndex) {
        List<JournalEntry> journals = app.getPreviousJournals();
        int actualIndex = journals.size() - 1 - displayIndex;
        app.switchToReadPreviousJournal(actualIndex);
    }

    public TableView<JournalEntry> getJournalTable() {
        return journalTable;
    }
}