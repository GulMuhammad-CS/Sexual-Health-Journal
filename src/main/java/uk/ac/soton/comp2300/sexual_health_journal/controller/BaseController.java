package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.fxml.FXML;
import javafx.scene.media.AudioClip;
import javafx.scene.control.Label;
import uk.ac.soton.comp2300.sexual_health_journal.App;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.Database;

import java.util.Objects;

public abstract class BaseController {
    protected App app;
    protected Database database;
    @FXML protected Label responseLabel;

    public void setApp(App app) {

        this.app = app;
        if (app != null){
            this.database = app.getDatabase();
        }
    }

    public void attachEvents() {

    }

    // Response labels are only visible if they have text in them
    protected void bindResponseLabelVisibility() {
        if (responseLabel != null) {
            responseLabel.visibleProperty().bind(responseLabel.textProperty().isNotEmpty());
            responseLabel.managedProperty().bind(responseLabel.visibleProperty());
        }
    }

    protected void clearStatusStyles() {
        if (responseLabel != null) {
            responseLabel.setText("");
            responseLabel.getStyleClass().removeAll("success-label", "error-label");
        }
    }

    // Plays an audio file from audio resources folder
    protected void playSound(String fileName) {
        try {
            String path = Objects.requireNonNull(App.class.getResource("audio/" + fileName)).toExternalForm();
            new AudioClip(path).play();
        } catch (Exception e) {
            System.out.println("Error playing sound: " + e.getMessage());
        }
    }

    protected void playSuccessSound() {
        playSound("success.mp3");
    }

    protected void playErrorSound() {
        playSound("error.mp3");
    }

    // Displays an error message in response label
    protected void displayError(String error) {
        playErrorSound();
        if (responseLabel != null) {
            clearStatusStyles();
            responseLabel.getStyleClass().add("error-label");
            responseLabel.setText(error);
        }
    }

    // Displays a success message in response label
    protected void displaySuccess(String message) {
        playSuccessSound();
        if (responseLabel != null) {
            clearStatusStyles();
            responseLabel.getStyleClass().add("success-label");
            responseLabel.setText(message);
        }
    }
}
