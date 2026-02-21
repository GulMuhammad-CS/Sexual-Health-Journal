package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.JournalEntry;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.Resource;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.User;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.ResourceQueries;

import javax.crypto.SecretKey;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class ReadingsSummaryController extends BaseController {

    @FXML private Button prevButton;
    @FXML private Button nextButton;
    @FXML private Button viewReadingButton;
    @FXML private VBox readingCard;
    @FXML private Label readingTitleLabel;
    @FXML private Label readingDescriptionLabel;
    @FXML private Label pageIndicatorLabel;

    private List<Resource> resources = new ArrayList<>();
    private int currentIndex = 0;

    // Default topics shown to users who have opted out of journal processing
    private static final List<String> DEFAULT_TOPICS = List.of(
            "Sexual Health",
            "Contraception",
            "STIs",
            "Mental Health",
            "Relationships"
    );

    @Override
    public void attachEvents() {
        prevButton.setOnAction(event -> showPrevious());
        nextButton.setOnAction(event -> showNext());
        viewReadingButton.setOnAction(event -> viewCurrentReading());

        loadResources();
        updateCarousel();
    }

    // Tracks why no resources were found, so the UI can display an informative message
    private String emptyStateMessage = null;

    /**
     * Loads resources based on the user's journal processing preference.
     * Opted-in users get resources matched to topics from their recent journals.
     * Opted-out users get a base set of resources from default topics.
     */


    // needs to use patricks logic.
    private void loadResources() {
        User currentUser = app.getCurrentUser();
        ResourceQueries resourceQueries = new ResourceQueries(database);

        Set<String> topicNames;

        if (currentUser.isJournalProcessing()) {
            topicNames = extractTopicsFromRecentJournals();

            // If no topics could be extracted, don't silently fall back — inform the user
            if (topicNames.isEmpty()) {
                return; // emptyStateMessage already set by extractTopicsFromRecentJournals
            }
        } else {
            topicNames = new LinkedHashSet<>(DEFAULT_TOPICS);
        }

        // Fetch resources for each topic, using a set to avoid duplicates by resource ID
        Set<Integer> seenIds = new LinkedHashSet<>();
        for (String topic : topicNames) {
            try {
                List<Resource> topicResources = resourceQueries.getResourcesForTopic(topic);
                for (Resource r : topicResources) {
                    if (seenIds.add(r.getResourceID())) {
                        resources.add(r);
                    }
                }
            } catch (Exception e) {
                System.out.println("Error fetching resources for topic '" + topic + "': " + e.getMessage());
            }
        }

        if (resources.isEmpty() && emptyStateMessage == null) {
            emptyStateMessage = "No resources found for your topics.";
        }
    }

    /**
     * Retrieves all journal entries from the last 30 days, decrypts their topic tags,
     * and returns a deduplicated set of topic names.
     * Sets emptyStateMessage if no topics could be extracted, rather than silently falling back.
     */

    // needs to use Patricks digest logic
    private Set<String> extractTopicsFromRecentJournals() {
        Set<String> topicNames = new LinkedHashSet<>();
        SecretKey key = app.getSecretKey();
        LocalDate cutoff = LocalDate.now().minusDays(30);

        List<JournalEntry> allJournals = app.getPreviousJournals();

        if (allJournals.isEmpty()) {
            emptyStateMessage = "You have no journal entries yet. Start journaling to get personalised reading suggestions.";
            return topicNames;
        }

        int recentCount = 0;
        for (JournalEntry entry : allJournals) {
            try {
                LocalDate entryDate = LocalDate.parse(entry.getDate(), DateTimeFormatter.ISO_LOCAL_DATE);
                if (entryDate.isBefore(cutoff)) {
                    continue;
                }
                recentCount++;

                String decryptedTopics = entry.getTopics(key);
                if (decryptedTopics != null && !decryptedTopics.isBlank()) {
                    String[] topics = decryptedTopics.split(",");
                    for (String t : topics) {
                        String trimmed = t.trim();
                        if (!trimmed.isEmpty()) {
                            topicNames.add(trimmed);
                        }
                    }
                }
            } catch (Exception e) {
                System.out.println("Error processing journal " + entry.getJournalID() + ": " + e.getMessage());
            }
        }

        if (recentCount == 0) {
            emptyStateMessage = "No journal entries from the last 30 days. Write a new entry to get fresh reading suggestions.";
        } else if (topicNames.isEmpty()) {
            emptyStateMessage = "Your recent journal entries don't have any topics tagged.";
        }

        return topicNames;
    }

    // Carousel Navigation

    private void showPrevious() {
        if (!resources.isEmpty()) {
            currentIndex = (currentIndex - 1 + resources.size()) % resources.size();
            updateCarousel();
        }
    }

    private void showNext() {
        if (!resources.isEmpty()) {
            currentIndex = (currentIndex + 1) % resources.size();
            updateCarousel();
        }
    }

    /**
     * Updates all carousel UI elements to reflect the current resource.
     * If no resources are available, displays an appropriate empty state.
     */
    private void updateCarousel() {
        if (resources.isEmpty()) {
            readingTitleLabel.setText("No Readings Available");
            readingDescriptionLabel.setText(
                    emptyStateMessage != null ? emptyStateMessage : "There are no suggested readings at this time."
            );
            pageIndicatorLabel.setText("0 / 0");
            viewReadingButton.setDisable(true);
            prevButton.setDisable(true);
            nextButton.setDisable(true);
            return;
        }

        Resource current = resources.get(currentIndex);
        readingTitleLabel.setText(current.getresourceTitle());
        readingDescriptionLabel.setText(current.getSummary());
        pageIndicatorLabel.setText((currentIndex + 1) + " / " + resources.size());

        viewReadingButton.setDisable(false);
        prevButton.setDisable(false);
        nextButton.setDisable(false);
    }

    /**
     * Navigates to the detailed reading view for the currently displayed resource.
     */
    private void viewCurrentReading() {
        if (!resources.isEmpty()) {
            // TODO: Pass the current resource to the detailed reading view
            app.switchToDetailedReading();
        }
    }
}