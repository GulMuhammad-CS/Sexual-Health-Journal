package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.JournalEntry;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.User;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.JournalQueries;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.UserQueries;
import javax.crypto.SecretKey;
import java.util.List;

public class LoginController extends BaseController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;

    @FXML private Button submitButton;
    @FXML private Button clearButton;
    @FXML private Button registerButton;


    public LoginController() {
    }

    @Override
    public void attachEvents() {
        bindResponseLabelVisibility();
        // Button Handling
        submitButton.setOnAction(event -> onSubmit());
        submitButton.disableProperty().bind(Bindings.or(usernameField.textProperty().isEmpty(), passwordField.textProperty().isEmpty()));

        clearButton.setOnAction(event -> onClear());
        registerButton.setOnAction(event -> app.switchToRegistration());
    }

    // Validates and verifies login details, switching to home on successful login
    private void onSubmit() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            displayError("Please fill in all fields");
            return;
        }
        try {
            UserQueries userQueries = new UserQueries(this.database);
            SecretKey secretKey = userQueries.verifyLogin(username, password);
            User user = this.database.getUser(username);
            this.app.setCurrentUser(user);
            this.app.setSecretKey(secretKey);

            boolean isHighContrast = user.getPreferences().isHighContrastColour();
            this.app.updateTheme(isHighContrast);


            JournalQueries journalQueries = new JournalQueries(this.database);
            List<JournalEntry> userJournals = journalQueries.getAllEntries(user.getUserID());

            if (userJournals == null || userJournals.isEmpty()) {
                this.app.switchToTutorialView();
            } else {
                this.app.switchToHome();
            }

        } catch (Exception e) {
            onClear();
            displayError(e.getMessage());
        }
    }

    // Clears fields and response label
    private void onClear() {
        responseLabel.setText("");
        clearStatusStyles();
        usernameField.clear();
        passwordField.clear();
    }
}