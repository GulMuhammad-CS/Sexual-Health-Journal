package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.Resource;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.User;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.ResourceQueries;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.DigestGenerator;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.TopicAnalysis;

import java.util.*;
import java.util.stream.Collectors;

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

    // Tracks why no resources were found, so the UI can display an informative message
    private String emptyStateMessage = null;

    // Default topics shown to users who have opted out of journal processing
    private static final List<String> DEFAULT_TOPICS = List.of(
            "Physical Health",
            "Contraception",
            "Emotional Wellbeing",
            "Relationship Dynamics",
            "Medical Maintenance"
    );

    @Override
    public void attachEvents() {
        prevButton.setOnAction(event -> showPrevious());
        nextButton.setOnAction(event -> showNext());
        viewReadingButton.setOnAction(event -> viewCurrentReading());

        loadResources();
        updateCarousel();
    }

    /**
     * Loads resources based on the user's journal processing preference.
     * Opted-in users: uses DigestGenerator to get topic frequencies from journal entries,
     * then fetches resources ordered by how often each topic appeared.
     * Opted-out users: fetches a base set of resources from default topics.
     */
    private void loadResources() {
        User currentUser = app.getCurrentUser();
        ResourceQueries resourceQueries = new ResourceQueries(database);

        // Ordered list of topic names to fetch resources for
        List<String> orderedTopics;

        if (currentUser.getPreferences().isJournalProcessing()) {
            orderedTopics = getTopicsFromDigest();

            if (orderedTopics == null) {
                return; // emptyStateMessage already set
            }
        } else {
            orderedTopics = new ArrayList<>(DEFAULT_TOPICS);
        }

        // Fetch resources for each topic in frequency order, deduplicating by resource ID
        Set<Integer> seenIds = new LinkedHashSet<>();
        for (String topic : orderedTopics) {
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
            emptyStateMessage = "No resources found for your topics. Try writing more journal entries.";
        }
    }

    /**
     * Uses DigestGenerator to process the user's journal entries from the last month
     * and returns topic names sorted by descending frequency.
     * Returns null and sets emptyStateMessage if no topics could be extracted.
     */
    private List<String> getTopicsFromDigest() {
        try {
            DigestGenerator digestGenerator = new DigestGenerator(app);
            Map<String, TopicAnalysis> digestMap = digestGenerator.generateDigest().getMonthlyAnalysis();

            if (digestMap == null || digestMap.isEmpty()) {
                emptyStateMessage = "No topics found from your recent journal entries. "
                        + "Start journaling to get personalised reading suggestions.";
                return null;
            }

            // Sort topics by frequency (highest first)
            List<String> sortedTopics = digestMap.entrySet().stream()
                    .sorted(Comparator.comparingInt(
                            (Map.Entry<String, TopicAnalysis> e) -> e.getValue().getFrequency()
                    ).reversed())
                    .map(Map.Entry::getKey)
                    .toList();

            if (sortedTopics.isEmpty()) {
                emptyStateMessage = "Your recent journals could not be matched to any topics. "
                        + "Try adding more detail to your entries.";
                return null;
            }

            return sortedTopics;

        } catch (Exception e) {
            System.out.println("Error generating digest: " + e.getMessage());
            emptyStateMessage = "Something went wrong while analysing your journals. Please try again later.";
            return null;
        }
    }

    // ── Carousel Navigation ──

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
     * If no resources are available, displays the appropriate empty state message.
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