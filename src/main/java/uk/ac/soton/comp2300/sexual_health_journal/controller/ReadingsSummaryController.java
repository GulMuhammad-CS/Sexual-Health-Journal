package uk.ac.soton.comp2300.sexual_health_journal.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.Resource;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.TopicRanking;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.User;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.ResourceQueries;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.DigestGenerator;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.Encryption;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.JournalTopic;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.TopicAnalysis;


import java.util.*;
import java.util.stream.Collectors;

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
    @FXML private Label aiDisclaimerLabel;

    @FXML private Button dismissButton;

    private List<Resource> resources = new ArrayList<>();
    private int currentIndex = 0;

    // A utility record to process resources alongside Topic Analysis data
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

    // Hard-coded importance levels for each topic.
    private static final Map<String, Integer> TOPIC_IMPORTANCE;
        static {
            Map<String, Integer> map = new HashMap<>();
            map.put("Pregnancy & Fertility", 10);
            map.put("Physical Health", 8);
            map.put("Contraception", 7);
            map.put("Medical Maintenance", 5);
            map.put("Emotional Wellbeing", 2);
            map.put("Relationship Dynamics", 5);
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
        dismissButton.setOnAction(event -> dismissCurrentReading());

        loadResources();
        updateCarousel();
    }

    /**
     * Loads resources based on the user's journal processing preference and digestMap.
     * Opted-in users: fetches 5 of the most relevant resources to the user
     * Opted-out users: fetches a base set of resources from default topics.
     */

    private void loadResources() {
        User currentUser = app.getCurrentUser();

        ResourceQueries resourceQueries = new ResourceQueries(database);
        List<String> orderedTopics = new ArrayList<>();
        List<Resource> orderedResources = new ArrayList<>();

        // If user opt-in to journal processing
        if (currentUser.getPreferences().isJournalProcessing()) {
            // Gets resources from Digest, ordered in terms of relevancy to the user
            orderedResources = getResourcesFromDigest();
            // Gets Topics from Digest, ordered in terms of relevancy to the user
            orderedTopics = getOrderedTopics();

            if (orderedResources == null) {
                return;
            }

            personalisedBadge.setVisible(true);
            personalisedBadge.setManaged(true);

            subtitleLabel.setText("Resources tailored to your journal topics");

            String topicList = String.join(" · ", orderedTopics);
            topicsContextLabel.setText("Topics we think are relevant to you : " + topicList);
            topicsContextLabel.setVisible(true);
            topicsContextLabel.setManaged(true);

        } else { // for the opt-out users


            List<List<String>> ranking = resolveOptOutRanking();
            List<String> rankedTopics  = ranking.get(0);
            List<String> excludedTopics = ranking.get(1);

            for (String topic : rankedTopics) {
                if (excludedTopics.contains(topic)) continue;
                try {
                    orderedResources.addAll(resourceQueries.getResourcesForTopic(topic));
                } catch (Exception e) {
                    System.out.println("Error fetching resources for topic '" + topic + "': " + e.getMessage());
                }
            }
        }


        // adds to the local list the resources we want to display
        resources.addAll(orderedResources);

        resources.removeIf(r -> app.getDismissedResourceIds().contains(r.getResourceID()));

        // Cap results: 5 for opted-in (digest-ranked), 10 for opted-out (topic-ranked)
        int cap = currentUser.getPreferences().isJournalProcessing() ? 5 : 10;
        resources = new ArrayList<>(resources.subList(0, Math.min(cap, resources.size())));

        if (resources.isEmpty() && emptyStateMessage == null) {
            emptyStateMessage = "No relevant resources found for your topics. Try writing more journal entries.";
        }
    }

    private void dismissCurrentReading() {
        if (resources.isEmpty()) return;
        Resource current = resources.get(currentIndex);
        app.dismissResource(current.getResourceID());
        resources.remove(currentIndex);
        if (currentIndex >= resources.size() && currentIndex > 0) currentIndex--;
        updateCarousel();
    }

    private List<List<String>> resolveOptOutRanking() {
        try {
            byte[] savedRanking = app.getCurrentUser().getPreferences().getTopicRanking();
            if (savedRanking != null && savedRanking.length > 0) {
                String json = Encryption.decrypt(app.getSecretKey(), savedRanking);
                TopicRanking ranking = new ObjectMapper().readValue(json, TopicRanking.class);

                List<String> ranked = new ArrayList<>();
                for (String enumName : ranking.getRankedTopics()) {
                    try { ranked.add(JournalTopic.valueOf(enumName).getTopicName()); }
                    catch (IllegalArgumentException ignored) {}
                }

                List<String> excluded = new ArrayList<>();
                for (String enumName : ranking.getExcludedTopics()) {
                    try { excluded.add(JournalTopic.valueOf(enumName).getTopicName()); }
                    catch (IllegalArgumentException ignored) {}
                }

                return List.of(ranked, excluded);
            }
        } catch (Exception e) {
            System.out.println("Could not load topic ranking, falling back to defaults: " + e.getMessage());
        }
        return List.of(new ArrayList<>(DEFAULT_TOPICS), Collections.emptyList());
    }


    // Returns a List of Ordered Resources in terms of relevancy to the user
    private List<Resource> getResourcesFromDigest() {
        User currentUser = app.getCurrentUser();
        try {
            DigestGenerator digestGenerator = new DigestGenerator(app);
            Map<String, TopicAnalysis> digestMap = digestGenerator.generateDigest().getMonthlyAnalysis();

            if (digestMap == null || digestMap.isEmpty()) {
                emptyStateMessage = "No topics found from your recent journal entries. "
                        + "Try journaling more to get personalised reading suggestions.";
                return null;
            }

            List<resourceData> resourceDataList = new ArrayList<>();

            ResourceQueries resourceQueries = new ResourceQueries(database);

            // Main logic for taking the digestMap and filtering out irrelevant resources
            for (Map.Entry<String, TopicAnalysis> entry : digestMap.entrySet()) {
                List<Resource> tempresourcelist = resourceQueries.getResourcesForTopic(entry.getKey());
                double tempSentiment = entry.getValue().getAverageSentiment();
                int tempFrequency = entry.getValue().getFrequency();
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

            Map<Resource, Double> resourceScores = new HashMap<>();

            // Iterates through our list of resourceData and calculates a score for each record, adding it to a new Map called resourceScores
            for (resourceData r : resourceDataList) {
                resourceScores.put(r.resource, computeResourceScore(r));
            }

            // Sorts the resources and produces a list of them based on their scores from the resourceScores Map
            List<Resource> sortedResources = resourceScores.entrySet().stream()
                    .sorted(Map.Entry.<Resource, Double>comparingByValue().reversed()
                            .thenComparing(e -> e.getKey().getresourceTitle()))
                    .map(Map.Entry::getKey)
                    .distinct()
                    .collect(Collectors.toList());


            if (sortedResources.isEmpty()) {
                emptyStateMessage = "We couldnt find any relevant resources for your journal entries "
                        + "Try adding more detail to your entries.";
                return null;
            }

            return sortedResources;

        } catch (Exception e) {
            System.out.println("Error generating digest: " + e.getMessage());
            emptyStateMessage = "Something went wrong while analysing your journals. Please try again later.";
            return null;
        }
    }

    // Produces a list of topics ordered by frequency
    private List<String> getOrderedTopics() {

        DigestGenerator digestGenerator = new DigestGenerator(app);
        Map<String, TopicAnalysis> digestMap = digestGenerator.generateDigest().getMonthlyAnalysis();

         // Sort topics by frequency (highest first)
            List<String> sortedTopics = digestMap.entrySet().stream()
                    .sorted(Comparator.comparingInt(
                            (Map.Entry<String, TopicAnalysis> e) -> e.getValue().getFrequency()
                    ).reversed())
                    .map(Map.Entry::getKey)
                    .toList();

            return sortedTopics;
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
        User currentUser = app.getCurrentUser();
        boolean showDisclaimer = currentUser.getPreferences().isJournalProcessing() && !resources.isEmpty();
        aiDisclaimerLabel.setVisible(showDisclaimer);
        aiDisclaimerLabel.setManaged(showDisclaimer);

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

    // Function that takes a resourceData record and evaluates its relevance to the user giving a double score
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

       // Tweak these to change what is recommended first.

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
            Resource current = resources.get(currentIndex);

            String topic = null;
            if (app.getCurrentUser().getPreferences().isJournalProcessing()) {
                List<String> topics = getOrderedTopics();
                if (!topics.isEmpty()) topic = topics.get(0);
            }

            DetailedReadingController ctrl = app.switchToDetailedReading();
            ctrl.setResource(current, topic); // resource set BEFORE attachEvents
            ctrl.attachEvents();              // now populate() sees it
        }
    }


}