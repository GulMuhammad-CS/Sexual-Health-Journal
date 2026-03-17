package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.Resource;

import java.awt.Desktop;
import java.net.URI;

public class DetailedReadingController extends BaseController {

    @FXML private Button backButton;
    @FXML private Button openUrlButton;

    @FXML private Label titleLabel;
    @FXML private Label summaryLabel;
    @FXML private Label adviceLabel;
    @FXML private Label urlLabel;
    @FXML private Label noUrlLabel;

    @FXML private HBox urlBox;
    @FXML private HBox disclaimerBox;

    @FXML private VBox imageContainer;
    @FXML private ImageView resourceImage;

    @FXML private Button dismissButton;



    private Resource resource;

    /**
     * Inject the resource before attachEvents() is called.
     * topic param kept for call-site compatibility but no longer displayed.
     */
    public void setResource(Resource resource, String topic) {
        this.resource = resource;
    }

    @Override
    public void attachEvents() {
        backButton.setOnAction(event -> app.switchToReadingSummary());

        if (resource == null) {
            app.switchToReadingSummary();
            return;
        }

        populate();
    }

    // ── Populates all UI fields from the injected Resource ──────────────────

    private void populate() {
        // Title
        titleLabel.setText(resource.getresourceTitle());

        dismissButton.setOnAction(event -> {
            app.dismissResource(resource.getResourceID());
            app.switchToReadingSummary();
        });

        // Summary (used as subtitle/tagline in the card header)
        String summary = resource.getSummary();
        if (isPresent(summary)) {
            summaryLabel.setText(summary);
        } else {
            summaryLabel.setVisible(false);
            summaryLabel.setManaged(false);
        }

        // Advice body text
        String advice = resource.getAdviceInfo();
        adviceLabel.setText(isPresent(advice)
                ? advice
                : "No additional advice is available for this resource.");

        // URL row
        String url = resource.geturl();
        if (isPresent(url)) {
            urlLabel.setText(url);
            openUrlButton.setOnAction(event -> openUrl(url));
            urlBox.setOnMouseClicked(event -> openUrl(url));
        } else {
            urlBox.setVisible(false);
            urlBox.setManaged(false);
            noUrlLabel.setVisible(true);
            noUrlLabel.setManaged(true);
        }

        // AI disclaimer — show only when this view was reached via personalised digest
        boolean isPersonalised = app.getCurrentUser().getPreferences().isJournalProcessing();
        disclaimerBox.setVisible(isPersonalised);
        disclaimerBox.setManaged(isPersonalised);

        // Hero image
        String imagePath = resource.getimage();
        if (isPresent(imagePath)) {
            tryLoadImage("/"+imagePath);
        }
    }

    /**
     * Attempts to load the image as a site logo from a URL or classpath path.
     * If loading fails the imageContainer stays hidden — layout is unaffected.
     */
    private void tryLoadImage(String imagePath) {
        try {
            Image image;
            var stream = getClass().getResourceAsStream(imagePath);
            if (stream == null) return;
            image = new Image(stream);
            image.errorProperty().addListener((obs, wasError, isError) -> {
                if (isError) hideImageContainer();
            });

            if (!image.isError()) {
                resourceImage.setImage(image);
                imageContainer.setVisible(true);
                imageContainer.setManaged(true);
            }

        } catch (Exception e) {
            System.out.println("Could not load resource image: " + e.getMessage());
        }
    }

    private void hideImageContainer() {
        imageContainer.setVisible(false);
        imageContainer.setManaged(false);
    }

    /**
     * Opens the given URL in the system default browser.
     */
    private void openUrl(String url) {
        try {
            if (Desktop.isDesktopSupported()
                    && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(url));
            }
        } catch (Exception e) {
            System.out.println("Failed to open URL: " + e.getMessage());
        }
    }

    /** Null-safe non-blank check. */
    private boolean isPresent(String s) {
        return s != null && !s.isBlank();
    }
}