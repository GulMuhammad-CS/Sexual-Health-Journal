package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

public class TutorialController extends BaseController {

    @FXML private VBox tutorialCard;
    @FXML private ImageView featureImageView;
    @FXML private Label featureTitleLabel;
    @FXML private Label featureDescriptionLabel;
    @FXML private Label stepIndicatorLabel;
    @FXML private Button prevButton;
    @FXML private Button nextButton;
    @FXML private Button finishButton;

    private List<TutorialPage> tutorialPages = new ArrayList<>();
    private int currentIndex = 0;

    // Record class for data holding
    private record TutorialPage(String title, String description, String imageName) {}

    @Override
    public void attachEvents() {
        // Initialise tutorial data
        loadTutorialData();

        // Button actions
        prevButton.setOnAction(event -> showPrevious());
        nextButton.setOnAction(event -> showNext());
        if (finishButton != null) {
            finishButton.setOnAction(event -> {
                if (app != null) {
                    app.switchToHome();
                }
            });
        }

        updateUI();
    }

    private void loadTutorialData() {
        tutorialPages.clear();
        tutorialPages.add(new TutorialPage("Welcome to Your Journal", "This application is a safe space to track your sexual health and wellbeing. All your data is stored securely and privately.", "welcome_img"));
        tutorialPages.add(new TutorialPage("Daily Check-ins", "Log your daily experiences, symptoms, and feelings. Consistent tracking helps identify patterns over time.", "checkin_img"));
        tutorialPages.add(new TutorialPage("Personalised Insights", "Based on your journal entries, we provide tailored reading suggestions and insights to help you understand your health better.", "insights_img"));
        tutorialPages.add(new TutorialPage("Privacy First", "Your privacy is paramount. You can control data processing settings and manage your data retention preferences at any time.", "privacy_img"));
        tutorialPages.add(new TutorialPage("Get Started", "You are all set! Click 'Get Started' to begin your journey towards better sexual health awareness.", "start_img"));
    }

    private void showPrevious() {
        if (currentIndex > 0) {
            currentIndex--;
            updateUI();
        }
    }

    private void showNext() {
        if (currentIndex < tutorialPages.size() - 1) {
            currentIndex++;
            updateUI();
        }
    }

    private void updateUI() {
        if (tutorialPages.isEmpty()) return;

        TutorialPage page = tutorialPages.get(currentIndex);

        if (featureTitleLabel != null) featureTitleLabel.setText(page.title());
        if (featureDescriptionLabel != null) featureDescriptionLabel.setText(page.description());
        
        if (stepIndicatorLabel != null) {
            stepIndicatorLabel.setText((currentIndex + 1) + " / " + tutorialPages.size());
        }

        // Image placeholder logic
        // TODO: populate with actual images
        if (featureImageView != null) {
            featureImageView.setImage(null);
            // Ensure fit width is static or constrained by parent, but not bound to prevent loops
            featureImageView.setFitWidth(350);
        }

        // Button state logic
        if (prevButton != null) {
            prevButton.setDisable(currentIndex == 0);
        }

        boolean isLastPage = currentIndex == tutorialPages.size() - 1;

        if (nextButton != null) {
            nextButton.setVisible(!isLastPage);
            nextButton.setManaged(!isLastPage);
        }
        
        if (finishButton != null) {
            finishButton.setVisible(isLastPage);
            finishButton.setManaged(isLastPage);
        }
    }
}
