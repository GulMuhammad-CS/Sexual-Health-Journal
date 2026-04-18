package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;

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
    @FXML private Label currentUserLabel;
    
    // Attaches events for all navigation in the sidebars
    @Override
    public void attachEvents() {
        HomeButton.setOnAction(event -> app.switchToHome());
        InputButton.setOnAction(event -> app.switchToJournalInput());
        DigestButton.setOnAction(event -> app.switchDigest());
        PreviousButton.setOnAction(event -> app.switchToPreviousOverview());
        TutorialButton.setOnAction(event -> app.switchToTutorialView());
        SettingsButton.setOnAction(event -> app.switchToSettingsView());
        LogInButton.setOnAction(event -> onLogOut());
        ReadingSummaryButton.setOnAction(event -> app.switchToReadingSummary());

        if (app != null && app.getCurrentUser() != null) {
            currentUserLabel.setText("Logged in as: " + app.getCurrentUser().getUserName());
        }
    }

    // Double checks user wants to log out before completing log out action.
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
