package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;


public class TutorialController extends BaseController {
    @FXML private VBox tutorialCard;
    @FXML private ImageView tutorialImage;
    @FXML private Button prevButton;
    @FXML private Button nextButton;

    @Override
    public void attachEvents() {
        prevButton.setOnAction(event -> {});
        nextButton.setOnAction(event -> {});
        loadTutorial();
        setupImageScaling();
        updateUI();
    }

    private void loadTutorial() {

    }

    private void setupImageScaling() {
        // Ensures that images scale well based on window size etc.

        // Use binding of width property
    }

    private void updateUI() {

    }
}
