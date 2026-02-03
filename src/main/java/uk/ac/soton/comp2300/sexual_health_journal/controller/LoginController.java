package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.Database;
import uk.ac.soton.comp2300.sexual_health_journal.view.TermsView;

import java.util.Dictionary;
import java.util.Hashtable;

public class LoginController extends BaseController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label responseLabel;

    @FXML private Button submitButton;
    @FXML private Button clearButton;
    @FXML private Button registerButton;

//    private Database database;
//    public LoginController(Database database) {
//        this.database = database;
//    }

    @Override
    public void attachEvents() {
        responseLabel.visibleProperty().bind(responseLabel.textProperty().isNotEmpty());

        submitButton.setOnAction(event -> onSubmit());
        submitButton.disableProperty().bind(Bindings.or(usernameField.textProperty().isEmpty(), passwordField.textProperty().isEmpty()));

        clearButton.setOnAction(event -> onClear());
        registerButton.setOnAction(event -> app.switchToRegistration());
    }

    private void onSubmit() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            displayError("Please fill in all fields");
        } else if (username.equals("username") && password.equals("password")) {
            app.switchToHome();
        } else {
            onClear();
            displayError("Incorrect username or password");
        }
    }

    private void onClear() {
        responseLabel.setText("");
        clearStatusStyles();
        usernameField.clear();
        passwordField.clear();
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
}
