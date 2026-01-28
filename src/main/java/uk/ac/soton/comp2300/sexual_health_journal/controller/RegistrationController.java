package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.util.Dictionary;
import java.util.Hashtable;

public class RegistrationController extends BaseController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label responseLabel;

    @FXML private Button submitButton;
    @FXML private Button clearButton;
    @FXML private Button termsButton;
    @FXML private Button backButton;

    private static final String PASSWORD_REQ = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#&()–[{}]:;',?/*~$^+=<>]).{8,20}$";
    private BooleanProperty acceptedTerms = new SimpleBooleanProperty(false);
    private Dictionary<String, Boolean> settingsAccepted = new Hashtable<String, Boolean>();

    @Override
    public void attachEvents() {
        responseLabel.visibleProperty().bind(responseLabel.textProperty().isNotEmpty());

        submitButton.setOnAction(event -> onSubmit());
        clearButton.setOnAction(event -> onClear());
        termsButton.setOnAction(event -> showTerms());
        backButton.setOnAction(event -> app.switchToLogin());
    }

    private void onSubmit() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        String confirmedPassword = confirmPasswordField.getText();

        if (username.isEmpty() || password.isEmpty() || confirmedPassword.isEmpty()) {
            displayError("Please fill in all fields");
        } else if (!username.matches("^[a-zA-Z0-9]*$")) {
            displayError("Invalid username");
        } else if (!password.equals(confirmedPassword)) {
            displayError("Confirmed password does not match");
        } else if (!validPassword(password)) {
            displayError("Password must be 8-20 characters, include a digit, uppercase, lowercase, and special char.");
        } else {
            attemptRegistration();
        }
    }

    private void onClear() {
        responseLabel.setText("");
        usernameField.clear();
        passwordField.clear();
        confirmPasswordField.clear();
    }

    private void showTerms() {
        // Future code will show a terms in a new window
        acceptedTerms.set(true);
    }

    private void displayError (String error) {
        responseLabel.getStyleClass().remove("success-label");
        responseLabel.getStyleClass().add("error-label");
        responseLabel.setText(error);
    }

    private void displaySuccess(String message) {
        responseLabel.getStyleClass().remove("error-label");
        responseLabel.getStyleClass().add("success-label");
        responseLabel.setText(message);
    }

    private boolean validPassword(String password) {
        return password.matches(PASSWORD_REQ);
    }

    private void attemptRegistration() {
        displaySuccess("Attempting to register a new user");
    }
}
