package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.Preferences;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.UserQueries;
import uk.ac.soton.comp2300.sexual_health_journal.view.TermsView;

public class RegistrationController extends BaseController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private ChoiceBox<String> sexChoiceBox;

    @FXML private Button submitButton;
    @FXML private Button clearButton;
    @FXML private Button termsButton;
    @FXML private Button backButton;


    // Requirements for a strong password
    private static final String PASSWORD_REQ = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#&()–[{}]:;',?/*~$^+=<>]).{8,20}$";
    // Terms and preference defaults
    private BooleanProperty acceptedTerms = new SimpleBooleanProperty(false);
    private Preferences preferences = new Preferences(-1, false, false, false);

    public RegistrationController() {
    }
    @FXML
    public void initialize() {
        sexChoiceBox.getItems().addAll("Male", "Female", "Others", "Prefer Not to Say");
    }

    @Override
    public void attachEvents() {
        bindResponseLabelVisibility();

        // Button handling
        submitButton.setOnAction(event -> onSubmit());
        submitButton.disableProperty().bind(acceptedTerms.not());

        clearButton.setOnAction(event -> onClear());
        termsButton.setOnAction(event -> showTerms());
        backButton.setOnAction(event -> app.switchToLogin());
    }

    // Validates input before attempting registration
    private void onSubmit() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        String confirmedPassword = confirmPasswordField.getText();
        String sex=sexChoiceBox.getValue();

        if (username.isEmpty() || password.isEmpty() || confirmedPassword.isEmpty() || sex==null) {
            displayError("Please fill in all fields");
        } else if (username.length() < 6 || username.length() > 20) {
            displayError("Username must be between 6 and 20 characters.");
        } else if (!username.matches("^[a-zA-Z0-9]*$")) {
            displayError("Invalid username");
        } else if (!password.equals(confirmedPassword)) {
            displayError("Confirmed password does not match");
        } else if (!validPassword(password)) {
            displayError("Password must be 8-20 characters, include a digit, uppercase, lowercase, and special char.");
        } else {
            attemptRegistration(username, password, sex);
        }
    }

    // Clears fields and response label
    private void onClear() {
        responseLabel.setText("");
        clearStatusStyles();

        usernameField.clear();
        passwordField.clear();
        confirmPasswordField.clear();
        sexChoiceBox.getSelectionModel().clearSelection();
    }

    // Creates and displays terms and conditions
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

    private boolean validPassword(String password) {
        return password.matches(PASSWORD_REQ);
    }

    // Attempts to register user in the database, displaying error if registration fails
    private void attemptRegistration(String username, String password, String sex) {
        UserQueries userQueries = new UserQueries(this.database);
        try {
            this.preferences.generalTermsProperty().set(this.acceptedTerms.get());
            userQueries.registerUser(username, password, sex, this.preferences);
            onClear();
            displaySuccess(String.format("Successfully registered user: %s", username));
            this.preferences = new Preferences(-1, false, false, false);
            this.acceptedTerms.set(false);
        } catch (Exception e) {

            displayError("Failed to register user: "+e.getMessage());
        }
    }
}
