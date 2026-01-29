package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;

public class LoginController extends BaseController {
    @Override
    public void attachEvents() {
        HomeButton.setOnAction((ActionEvent event) -> {app.switchToHome();});
        RegisterButton.setOnAction((ActionEvent event) -> {app.switchToRegistration();});
        }
    @FXML private Button HomeButton;
    @FXML private Button RegisterButton;
}
