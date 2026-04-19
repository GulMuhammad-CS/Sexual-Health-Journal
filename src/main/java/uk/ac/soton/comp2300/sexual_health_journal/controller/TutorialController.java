package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

public class TutorialController extends BaseController {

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
                    // Make sure the base layout is restored when leaving the tutorial
                    app.loadBaseLayout();
                    app.switchToHome();
                }
            });
        }

        updateUI();
    }

    // Loads in actual tutorial content - subject to change based on final menus
    private void loadTutorialData() {
        tutorialPages.clear();
        tutorialPages.add(new TutorialPage(
            "Welcome to Your Journal", 
            "This is a private and personalised journaling app for tracking your sexual health, relationships, and emotional wellbeing. All your data is stored securely on your device.",
            "tutorial_welcome.png"
        ));
        
        tutorialPages.add(new TutorialPage(
            "Daily Journaling", 
            "Use the 'New Entry' page to reflect on your daily experiences. You can write about physical symptoms, feelings or relationships, for example - try to keep it within the bounds of sexual wellbeing! Use the slider to track your overall mood for the day.",
            "tutorial_journal.png"
        ));
        
        tutorialPages.add(new TutorialPage(
            "AI Processing Insights (Optional)",
            "If you opt-in to AI processing, your journal entries are analysed locally on your device to identify key topics. This helps us provide you with the most relevant resources and advice without your data ever leaving your computer. Please bear in mind our processing can make mistakes, especially if you venture outside the domain of sexual health.",
            "tutorial_ai.png"
        ));

        tutorialPages.add(new TutorialPage(
            "Suggested Readings", 
            "Based on what you write about, we curate tailored resources for you. If you write about physical health, you might see resources on STI symptoms. If you opt-out of AI, you can manually select which topics you want to read about in your Settings.",
            "tutorial_readings.png"
        ));

        tutorialPages.add(new TutorialPage(
                "Detailed Reading Info",
                "When you click on a reading, you can read a summary of a verified and reliable source that has been curated for you. To read more, you can click on the link provided for the resource as you scroll down.",
                "tutorial_detailed_reading.png"
        ));
        
        tutorialPages.add(new TutorialPage(
            "Your Monthly Digest", 
            "Review your monthly trends on the 'Digest' page. For example, we provide a summary of your mood, frequently mentioned topics, and pointers to bring up with your healthcare professional.",
            "tutorial_digest.png"
        ));
        
        tutorialPages.add(new TutorialPage(
            "Review Past Entries", 
            "Visit the 'Previous Entries' tab to look back at your history. You can view all past journals, edit today's journal so far as the day progresses, see the core topic discussed on those days, and delete any entries you no longer wish to keep.",
            "tutorial_history.png"
        ));

        tutorialPages.add(new TutorialPage(
            "Privacy & Settings", 
            "You have control over your experience. Visit 'Settings' to toggle AI processing, manage manual topic rankings, update accessibility preferences, and configure auto-deletion of old journals.",
            "tutorial_settings.png"
        ));

        tutorialPages.add(new TutorialPage(
            "Ready to Begin", 
            "You are ready to start writing! Click 'Get Started' to go to your dashboard and write your first journal entry.",
            "tutorial_start.png"
        ));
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

    // Updates the UI to display the current tutorial card that the user has navigated to
    private void updateUI() {
        if (tutorialPages.isEmpty()) return;

        TutorialPage page = tutorialPages.get(currentIndex);

        if (featureTitleLabel != null) featureTitleLabel.setText(page.title());
        if (featureDescriptionLabel != null) featureDescriptionLabel.setText(page.description());
        
        if (stepIndicatorLabel != null) {
            stepIndicatorLabel.setText((currentIndex + 1) + " / " + tutorialPages.size());
        }

        // Image loading
        if (featureImageView != null) {
            try {
                String imagePath = "/uk/ac/soton/comp2300/sexual_health_journal/images/" + page.imageName();
                Image image = new Image(getClass().getResourceAsStream(imagePath));
                if (image.isError()) {
                    System.err.println("Error loading image: " + page.imageName());
                    featureImageView.setImage(null);
                } else {
                    featureImageView.setImage(image);

                    // Use bindings to dynamically scale the image to fill the available space in its container
                    if (featureImageView.getParent() instanceof VBox parent) {
                        featureImageView.fitWidthProperty().bind(parent.widthProperty());
                        featureImageView.fitHeightProperty().bind(parent.heightProperty());
                    }
                }
            } catch (Exception e) {
                // Fallback if image doesn't exist
                System.err.println("Exception while loading image " + page.imageName() + ": " + e.getMessage());
                featureImageView.setImage(null);
            }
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
