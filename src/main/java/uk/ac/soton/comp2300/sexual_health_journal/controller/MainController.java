package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;

import java.util.Optional;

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
        LogInButton.setOnAction((ActionEvent event) -> onLogOut());
        //DetailedButton.setOnAction((ActionEvent event) -> app.switchToDetailedReading());
        ReadingSummaryButton.setOnAction((ActionEvent event) -> app.switchToReadingSummary());
    }
    private void onLogOut() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Log Out");
        alert.setHeaderText("Log Out of Account");
        alert.setContentText("Are you sure you want to log out of your account?");

        alert.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.YES) {
            logOut();
        } else {
            System.out.println("Log Out cancelled by user.");
        }
    }

    // Secure logout
    private void logOut() {
        app.resetLogins();
        app.switchToLogin();
    }
}
