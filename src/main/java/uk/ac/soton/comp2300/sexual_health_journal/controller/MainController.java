package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.layout.BorderPane;

public class MainController extends BaseController {
    @Override
    public void attachEvents() {
        System.out.println("Test");
    }
    @FXML
    private BorderPane contentArea;

    public BorderPane getContentArea() {
        return contentArea;
    }
}
