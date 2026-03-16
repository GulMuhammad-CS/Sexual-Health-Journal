package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.scene.shape.SVGPath;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.Preferences;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.UserQueries;
import uk.ac.soton.comp2300.sexual_health_journal.view.TermsView;

import static uk.ac.soton.comp2300.sexual_health_journal.model.services.Encryption.encrypt;

public class RegistrationController extends BaseController {
    @FXML private TextField usernameField;
    @FXML private Label passwordLabel;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label sexLabel;
    @FXML private ChoiceBox<String> sexChoiceBox;
    @FXML private ChoiceBox<String> relationshipStatusBox;
    @FXML private ChoiceBox<String> genderChoiceBox;

    @FXML private Button submitButton;
    @FXML private Button clearButton;
    @FXML private Button termsButton;
    @FXML private Button backButton;


    // Requirements for a strong password
    private static final String PASSWORD_REQ = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#&()–[{}]:;',?/*~$^+=<>]).{8,20}$";
    private static final String PASSWORD_STRENGTH_TEXT = "Password must be 8-20 characters, include a digit, uppercase, lowercase, and special character";
    private static final String SEX_HELP_TEXT = "We use this to ensure relevant suggestions from your personalised journal insights.";

    // Terms and preference defaults
    private BooleanProperty acceptedTerms = new SimpleBooleanProperty(false);
    private Preferences preferences = new Preferences(-1, false, false, false, false);

    public RegistrationController() {
    }

    @Override
    public void attachEvents() {
        bindResponseLabelVisibility();
        setupTooltips();
        
        // Populate dropdowns
        sexChoiceBox.getItems().addAll("Male", "Female", "Intersex", "Prefer Not to Say");
        genderChoiceBox.getItems().addAll("Cisgender", "Transgender", "Non-binary", "Prefer Not to Say");
        relationshipStatusBox.getItems().addAll("Single", "In a Relationship", "Prefer Not to Say");

        // Button handling
        submitButton.setOnAction(event -> onSubmit());
        submitButton.disableProperty().bind(acceptedTerms.not());

        clearButton.setOnAction(event -> onClear());
        termsButton.setOnAction(event -> showTerms());
        backButton.setOnAction(event -> app.switchToLogin());
    }

    // Sets up tooltips to provide extra info to users during registration
    private void setupTooltips() {
        Tooltip passwordTooltip = new Tooltip(PASSWORD_STRENGTH_TEXT);
        passwordTooltip.setShowDelay(Duration.millis(200));
        passwordLabel.setTooltip(passwordTooltip);
        passwordLabel.setGraphic(createInfoIcon());
        passwordLabel.setContentDisplay(ContentDisplay.RIGHT);
        passwordLabel.setGraphicTextGap(8.0);

        Tooltip sexTooltip = new Tooltip(SEX_HELP_TEXT);
        sexTooltip.setShowDelay(Duration.millis(200));
        sexLabel.setTooltip(sexTooltip);
        sexLabel.setGraphic(createInfoIcon());
        sexLabel.setContentDisplay(ContentDisplay.RIGHT);
        sexLabel.setGraphicTextGap(8.0);
    }

    // Creates the info icon used for tooltips
    private SVGPath createInfoIcon() {
        SVGPath icon = new SVGPath();
        // Info icon vector path
        icon.setContent("M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-6h2v6zm0-8h-2V7h2v2z");
        icon.setStyle("-fx-fill: -fx-color-accent;");
        icon.setScaleX(0.75);
        icon.setScaleY(0.75);

        return icon;
    }

    // Validates input before attempting registration
    private void onSubmit() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        String confirmedPassword = confirmPasswordField.getText();
        String sex = sexChoiceBox.getValue();
        String gender = genderChoiceBox.getValue();
        String relationshipStatus = relationshipStatusBox.getValue();


        if (username.isEmpty() || password.isEmpty() || confirmedPassword.isEmpty() || sex == null) {
            displayError("Please fill in all required fields");
        } else if (username.length() < 6 || username.length() > 20) {
            displayError("Username must be between 6 and 20 characters.");
        } else if (!username.matches("^[a-zA-Z0-9]*$")) {
            displayError("Invalid username");
        } else if (!password.equals(confirmedPassword)) {
            displayError("Confirmed password does not match");
        } else if (!validPassword(password)) {
            displayError(PASSWORD_STRENGTH_TEXT);
        } else {
            // Note: DB schema might need updating to store relationship status if not already present
            attemptRegistration(username, password, sex, relationshipStatus, gender);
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
        genderChoiceBox.getSelectionModel().clearSelection();
        relationshipStatusBox.getSelectionModel().clearSelection();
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
    private void attemptRegistration(String username, String password, String sex, String  relationshipStatus, String  genderIdentity) {
        UserQueries userQueries = new UserQueries(this.database);
        try {
            this.preferences.generalTermsProperty().set(this.acceptedTerms.get());
            userQueries.registerUser(username, password, sex, relationshipStatus, genderIdentity,this.preferences);
            onClear();
            displaySuccess(String.format("Successfully registered user: %s", username));
            this.preferences = new Preferences(-1, false, false, false, false);
            this.acceptedTerms.set(false);
        } catch (Exception e) {

            displayError("Failed to register user: "+e.getMessage());
        }
    }
}
