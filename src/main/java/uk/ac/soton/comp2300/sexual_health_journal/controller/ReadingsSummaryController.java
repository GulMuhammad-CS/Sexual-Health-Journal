package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.Resource;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.User;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.ResourceQueries;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.TopicQueries;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.DigestGenerator;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.TopicAnalysis;

import java.sql.Array;
import java.util.*;

public class ReadingsSummaryController extends BaseController {

    @FXML private Button prevButton;
    @FXML private Button nextButton;
    @FXML private Button viewReadingButton;
    @FXML private VBox readingCard;
    @FXML private HBox personalisedBadge;
    @FXML private Label subtitleLabel;
    @FXML private Label topicsContextLabel;
    @FXML private Label readingTitleLabel;
    @FXML private Label readingDescriptionLabel;
    @FXML private Label pageIndicatorLabel;

    private List<Resource> resources = new ArrayList<>();
    private int currentIndex = 0;

    record resourceData(Resource resource, double sentiment, int frequency, String topicTitle) {}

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

    private static final Map<String, Integer> TOPIC_IMPORTANCE;
        static {
            Map<String, Integer> map = new HashMap<>();
            map.put("Pregnancy & Fertility", 10);
            map.put("Medical Maintenance", 9);
            map.put("Physical Health", 8);
            map.put("Contraception", 7);
            map.put("Emotional Wellbeing", 2);
            map.put("Relationship Dynamics", 2);
            map.put("Sexual Function", 2);
            map.put("Dating & New Partners", 2);
            map.put("Body Image", 2);
            map.put("Sexual Identity", 2);

            TOPIC_IMPORTANCE = Collections.unmodifiableMap(map);
        }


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
     *
     * Further information / TODO:
     * Limit to a maximum of 5 Resources displayed
     * Use Hard-Coded Topic Priority to order them. THEN use frequency to order...
     * Will need to have a gender attribute for the user so that we can tailer resources.
     * Each Resource will have some type of attribute for its appropriate sentiment.
     * We will then filter for the appropriate resources
     * Some resources will be purposely neutral due to risk of incorrect assumption
     *
     * TOPICS WE ARE PRIORITISING:
     * (see the seed database)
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

            // Show the personalised badge and the topics context label in the banner
            personalisedBadge.setVisible(true);
            personalisedBadge.setManaged(true);

            subtitleLabel.setText("Resources tailored to your journal topics");

            String topicList = String.join(" · ", orderedTopics);
            topicsContextLabel.setText("Topics we think are relevant to you : " + topicList);
            topicsContextLabel.setVisible(true);
            topicsContextLabel.setManaged(true);

        } else {
            orderedTopics = new ArrayList<>(DEFAULT_TOPICS);
            // Badge and context label stay hidden (managed=false, visible=false from FXML)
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



    // I need to loop over the digestMap and create a new list of tuple s.t (Resource, sentiment, frequency, topicTitle)
    private List<String> getTopicsFromDigest() {
        User currentUser = app.getCurrentUser();
        try {
            DigestGenerator digestGenerator = new DigestGenerator(app);
            Map<String, TopicAnalysis> digestMap = digestGenerator.generateDigest().getMonthlyAnalysis();

            if (digestMap == null || digestMap.isEmpty()) {
                emptyStateMessage = "No topics found from your recent journal entries. "
                        + "Start journaling to get personalised reading suggestions.";
                return null;
            }


            List<resourceData> resourceDataList = new ArrayList<>();

            TopicQueries topicQueries = new TopicQueries(database);
            ResourceQueries resourceQueries = new ResourceQueries(database);

            for (Map.Entry<String, TopicAnalysis> entry : digestMap.entrySet()) {
                List<Resource> tempresourcelist = resourceQueries.getResourcesForTopic(entry.getKey());
                double tempSentiment = entry.getValue().getAverageSentiment();
                int tempFrequency = entry.getValue().getFrequency();
                System.out.println(entry.getValue().toString());
                System.out.println("sentiment" + tempSentiment);
                System.out.println(entry.getKey());
                for (Resource r :tempresourcelist ) {
                    if ((r.getRecommendedSex().equals("ALL"))
                            || (r.getRecommendedSex().equals("MALE") && currentUser.getSex().equals("Male"))
                            || ((r.getRecommendedSex().equals("FEMALE")) && currentUser.getSex().equals("Female"))
                            || (((!currentUser.getSex().equals("Male")) && (!currentUser.getSex().equals("Female")))))
                    {
                        if (r.getresourceSentiment().equals("NEGATIVE") && tempSentiment <= -0.4) {
                            resourceDataList.add(new resourceData(r, tempSentiment, tempFrequency, entry.getKey()));
                        }
                        if (r.getresourceSentiment().equals("NEUTRAL")) {
                            resourceDataList.add(new resourceData(r, tempSentiment, tempFrequency, entry.getKey()));
                    }
                        if (r.getresourceSentiment().equals("POSITIVE") && tempSentiment >= 0.4) {
                            resourceDataList.add(new resourceData(r, tempSentiment, tempFrequency, entry.getKey()));
                        }
                    }
                }
            }

            System.out.println(currentUser.getSex());
            System.out.println(resourceDataList);
            for (resourceData r : resourceDataList) {
                System.out.println(r.resource().getresourceTitle());
                System.out.println(computeResourceScore(r));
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


    private double computeResourceScore(resourceData resourceData) {
       String res_sentiment = resourceData.resource.getresourceSentiment();
       int res_importance = TOPIC_IMPORTANCE.get(resourceData.topicTitle);
       int topic_freq = resourceData.frequency;

       double sentiment_score = 0;
       double frequency_score = 0;
       double priority_score = 0;

       if ((res_sentiment.equals("NEGATIVE") && (resourceData.sentiment <= -0.4)) || (res_sentiment.equals("POSITIVE") && (resourceData.sentiment >= 0.4)) || (res_sentiment.equals("NEUTRAL") && (resourceData.sentiment < 0.4 && resourceData.sentiment > -0.4))) {
            sentiment_score += 1;
       }

       frequency_score += topic_freq;

       priority_score += res_importance;

       return (
               2 * sentiment_score +
               0.5 * frequency_score +
               0.5 * priority_score
               );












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