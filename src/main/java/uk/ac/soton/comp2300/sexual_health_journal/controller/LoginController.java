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
import uk.ac.soton.comp2300.sexual_health_journal.model.data.User;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.Database;
import uk.ac.soton.comp2300.sexual_health_journal.view.TermsView;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.UserQueries;
import javax.crypto.SecretKey;
import java.util.Dictionary;
import java.util.Hashtable;

public class LoginController extends BaseController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label responseLabel;

    @FXML private Button submitButton;
    @FXML private Button clearButton;
    @FXML private Button registerButton;


    public LoginController() {
    }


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
        }
        try{
            UserQueries userQueries=new UserQueries(this.database);
            SecretKey secretKey=userQueries.verifyLogin(username, password);
            User user=this.database.getUser(username);
            this.app.setCurrentUser(user);
            this.app.setSecretKey(secretKey);
            this.app.switchToHome();
        }
        catch(Exception e){
            onClear();
            displayError(e.getMessage());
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
