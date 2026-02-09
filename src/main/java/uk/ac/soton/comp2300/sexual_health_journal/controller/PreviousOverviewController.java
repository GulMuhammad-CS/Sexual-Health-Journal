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
        // Remove default selection model styling
        journalTable.setSelectionModel(null);

        // Create custom cell factory for buttons
        dateColumn.setCellFactory(param -> new TableCell<JournalEntry, Void>() {
            private final Button viewButton = new Button();

            {
                viewButton.setMaxWidth(Double.MAX_VALUE);
                viewButton.setPrefHeight(40);
                viewButton.getStyleClass().add("journal-button");

                // Set action handler - ONLY in controller
                viewButton.setOnAction(event -> {
                    JournalEntry journal = getTableView().getItems().get(getIndex());
                    handleJournalClick(journal);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    JournalEntry journal = getTableView().getItems().get(getIndex());
                    viewButton.setText(journal.getDummyDate());
                    setGraphic(viewButton);
                }
            }
        });
    }

    private void loadJournalData() {
        List<JournalEntry> journals = app.getPreviousJournals();
        Collections.reverse(journals);
        ObservableList<JournalEntry> data = FXCollections.observableArrayList(journals);
        journalTable.setItems(data);
    }

    private void handleJournalClick(JournalEntry journal) {
        app.switchToReadPreviousJournal(journal.getJournalID());
    }
}