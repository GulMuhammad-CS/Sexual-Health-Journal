package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

public class MainController extends BaseController {
    @FXML private Button HomeButton;
    @FXML private Button InputButton;
    @FXML private Button DigestButton;
    @FXML private Button PreviousButton;
    @FXML private Button TutorialButton;
    @FXML private Button SettingsButton;
    @FXML private Button LogInButton;
    @FXML private Button ReadingSummaryButton;

    // Attaches events for all navigation in the sidebars
    @Override
    public void attachEvents() {
        HomeButton.setOnAction((ActionEvent event) -> app.switchToHome());
        InputButton.setOnAction((ActionEvent event) -> app.switchToJournalInput());
        DigestButton.setOnAction((ActionEvent event) -> app.switchDigest());
        PreviousButton.setOnAction((ActionEvent event) -> app.switchToPreviousOverview());
        TutorialButton.setOnAction((ActionEvent event) -> app.switchToTutorialView());
        SettingsButton.setOnAction((ActionEvent event) -> app.switchToSettingsView());
        LogInButton.setOnAction((ActionEvent event) -> logOut());
        //DetailedButton.setOnAction((ActionEvent event) -> app.switchToDetailedReading());
        ReadingSummaryButton.setOnAction((ActionEvent event) -> app.switchToReadingSummary());
    }

    // Secure logout
    private void logOut() {
        app.resetLogins();
        app.switchToLogin();
    }
}
