package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.Preferences;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.Database;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.UserQueries;
import uk.ac.soton.comp2300.sexual_health_journal.view.TermsView;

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
    private Preferences preferences = new Preferences(-1, false, false, false);

    public RegistrationController() {
    }


    @Override
    public void attachEvents() {
        responseLabel.visibleProperty().bind(responseLabel.textProperty().isNotEmpty());

        submitButton.setOnAction(event -> onSubmit());
        submitButton.disableProperty().bind(acceptedTerms.not());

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
            attemptRegistration(username, password);
        }
    }

    private void onClear() {
        responseLabel.setText("");
        clearStatusStyles();

        usernameField.clear();
        passwordField.clear();
        confirmPasswordField.clear();
    }

    private void showTerms() {
        TermsView termsView = new TermsView(app);
        if (termsView.getController() instanceof TermsController termsController) {
            termsController.setGeneralAcceptance(this.acceptedTerms);
            termsController.setPreferences(this.preferences);
        }

        Stage termsPopup = new Stage();
        termsPopup.setTitle("Terms and Conditions");
        termsPopup.setScene(new Scene(termsView.getRoot()));

        termsPopup.initModality(Modality.APPLICATION_MODAL);
        termsPopup.showAndWait();
    }

    private void clearStatusStyles() {
        responseLabel.getStyleClass().removeAll("success-label", "error-label");
    }

    private void displayError (String error) {
        playErrorSound();
        clearStatusStyles();
        responseLabel.getStyleClass().add("error-label");
        responseLabel.setText(error);

    }

    private void displaySuccess(String message) {
        playSuccessSound();
        clearStatusStyles();
        responseLabel.getStyleClass().add("success-label");
        responseLabel.setText(message);
    }

    private boolean validPassword(String password) {
        return password.matches(PASSWORD_REQ);
    }

    private void attemptRegistration(String username, String password) {
        UserQueries userQueries=new UserQueries(this.database);
        // Calls to database in attempt to register new user

        // Info to be saved:
        // - username
        // - password
        // - prefs
        onClear();
        try {
            // Format username, password, user preferences
            // e.g. userQueries.saveNewUser(username, password, prefs)pre
            userQueries.registerUser(username, password);

            displaySuccess(String.format("Successfully registered user: %s", username));
            // Reset terms preferences etc.
        } catch (Exception e) {
            // Exception catches for save failure - e.g. database error or non-unique username
            displayError("Failed to register user");
        }
    }
}
