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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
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
            List<JournalEntry> initialJournals = journalQueries.getAllEntries(user.getUserID());
            boolean hasExistingJournals = (initialJournals != null && !initialJournals.isEmpty());

            // Perform auto-deletion of old journals if they have opted in
            if (user.getPreferences().isJournalDeletion()) {
                try {
                    String cutoffDate = LocalDate.now().minusDays(90).format(DateTimeFormatter.ISO_LOCAL_DATE);
                    journalQueries.deleteOldEntries(user.getUserID(), cutoffDate);
                    System.out.println("Auto-deleted entries older than 90 days during login.");
                } catch (Exception e) {
                    System.err.println("Failed to perform auto-deletion during login: " + e.getMessage());
                }
            }

            // If they didn't have journals when logging in, redirect to tutorial.
            // If they did have journals (even if they just got deleted), go to the home page.
            if (!hasExistingJournals) {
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