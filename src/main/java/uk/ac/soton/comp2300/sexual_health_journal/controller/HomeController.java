package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;

public class HomeController extends BaseController {
    @Override
    public void attachEvents() {
        InputButton.setOnAction((ActionEvent event) -> {app.switchToJournalInput();});
        PreviousButton.setOnAction((ActionEvent event) -> {app.switchToDetailedReading();});
    }
    @FXML private Button InputButton;
    @FXML private Button PreviousButton;
}
