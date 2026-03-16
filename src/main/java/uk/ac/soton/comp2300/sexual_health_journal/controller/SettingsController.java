package uk.ac.soton.comp2300.sexual_health_journal.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.TopicRanking;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.JournalTopic;

import static uk.ac.soton.comp2300.sexual_health_journal.model.services.Encryption.encrypt;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class SettingsController extends BaseController {

    @FXML private CheckBox highContrastCheck;
    @FXML private ChoiceBox<String> relationshipStatusBox;
    @FXML private ChoiceBox<String> genderChoiceBox; // Changed from sexChoiceBox
    @FXML private CheckBox processingCheck;
    @FXML private CheckBox deleteCheck;
    @FXML private VBox manualTopicSection;
    @FXML private ListView<String> rankedTopicsList;
    @FXML private ListView<String> excludedTopicsList;
    @FXML private Button moveUpButton;
    @FXML private Button moveDownButton;
    @FXML private Button excludeButton;
    @FXML private Button includeButton;
    @FXML private Button cancelButton;
    @FXML private Button saveButton;

    @Override
    public void attachEvents() {
        bindResponseLabelVisibility();

        // TODO: populate settings page based on *current* user preferences (from the DB).
        setupCurrentSettings();
        // Populate lists within UI - likely to occur within setupCurrentSettings once setup
        populateTopics();
        populateRelationshipStatus();
        populateGender(); // Changed method name

        // Bind visibility of manual topic selection to AI processing opt-out
        manualTopicSection.visibleProperty().bind(processingCheck.selectedProperty().not());
        manualTopicSection.managedProperty().bind(manualTopicSection.visibleProperty());

        // Event handlers for moving topics
        moveUpButton.setOnAction(e -> moveTopicUp());
        moveDownButton.setOnAction(e -> moveTopicDown());
        excludeButton.setOnAction(e -> excludeTopic());
        includeButton.setOnAction(e -> includeTopic());
        
        // Initial state for buttons based on selection
        moveUpButton.disableProperty().bind(rankedTopicsList.getSelectionModel().selectedItemProperty().isNull());
        moveDownButton.disableProperty().bind(rankedTopicsList.getSelectionModel().selectedItemProperty().isNull());
        excludeButton.disableProperty().bind(rankedTopicsList.getSelectionModel().selectedItemProperty().isNull());
        includeButton.disableProperty().bind(excludedTopicsList.getSelectionModel().selectedItemProperty().isNull());
        
        cancelButton.setOnAction(e -> onCancel());
        saveButton.setOnAction(e -> onSave());
    }
    
    private void onCancel() {
        if (app != null) {
            app.switchToHome();
        }
    }
    
    private void onSave() {
        try {
            String jsonString = null;

            // Only serialize manual topic rankings if the user has opted out of AI processing
            if (!processingCheck.isSelected()) {
                // Convert UI strings back to ENUM names for storage
                List<String> rankedEnums = rankedTopicsList.getItems().stream()
                        .map(this::toEnumName)
                        .collect(Collectors.toList());

                List<String> excludedEnums = excludedTopicsList.getItems().stream()
                        .map(this::toEnumName)
                        .collect(Collectors.toList());

                TopicRanking topicRanking = new TopicRanking(rankedEnums, excludedEnums);

                // Serialize to JSON
                ObjectMapper objectMapper = new ObjectMapper();
                jsonString = objectMapper.writeValueAsString(topicRanking);

                System.out.println("Serialized Topic Ranking (Enum Names): " + jsonString);
            } else {
                System.out.println("AI Processing enabled - skipping manual topic ranking serialization.");
            }
        // TODO: take items selected in UI
        String status = relationshipStatusBox.getValue();
        try{
            byte[] encStatus=encrypt(app.getSecretKey(), status);
            String statusQuery="UPDATE Users SET RelationshipStatus = ? WHERE UserID = ?";
            database.executeUpdate(statusQuery, encStatus,app.getCurrentUser().getUserID());
        } catch (Exception e) {
            displayError("Failed to save relationship status: " + e.getMessage());
        }


            // TODO: Save all settings (including jsonString) to DB preferences
            // TODO: create/reuse a method in USER.java that refreshes their preferences from the DB or just update manually here

            displaySuccess("Settings saved successfully");

        } catch (JsonProcessingException e) {
            displayError("Failed to save settings: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Helper to convert UI String back to Enum name
    private String toEnumName(String displayName) {
        for (JournalTopic topic : JournalTopic.values()) {
            if (topic.getTopicName().equals(displayName)) {
                return topic.name();
            }
        }
        return displayName;
    }

    public void setupCurrentSettings() {
        // TODO:Populate current settings layout based on *current* user object
    }

    private void populateTopics() {
        rankedTopicsList.getItems().clear();
        excludedTopicsList.getItems().clear();
        for (JournalTopic topic : JournalTopic.values()) {
            rankedTopicsList.getItems().add(topic.getTopicName());
        }
    }

    private void populateRelationshipStatus() {
        relationshipStatusBox.getItems().clear();
        relationshipStatusBox.getItems().addAll(
                "Single",
                "In a Relationship",
                "Prefer Not to Say"
        );
    }

    private void populateGender() {
        genderChoiceBox.getItems().clear();
        genderChoiceBox.getItems().addAll(
                "Cisgender",
                "Transgender",
                "Non-binary",
                "Prefer Not to Say"
        );
    }

    private void moveTopicUp() {
        int index = rankedTopicsList.getSelectionModel().getSelectedIndex();
        if (index > 0) {
            String item = rankedTopicsList.getItems().remove(index);
            rankedTopicsList.getItems().add(index - 1, item);
            rankedTopicsList.getSelectionModel().select(index - 1);
        }
    }

    private void moveTopicDown() {
        int index = rankedTopicsList.getSelectionModel().getSelectedIndex();
        if (index >= 0 && index < rankedTopicsList.getItems().size() - 1) {
            String item = rankedTopicsList.getItems().remove(index);
            rankedTopicsList.getItems().add(index + 1, item);
            rankedTopicsList.getSelectionModel().select(index + 1);
        }
    }

    private void excludeTopic() {
        String selected = rankedTopicsList.getSelectionModel().getSelectedItem();
        if (selected != null) {
            rankedTopicsList.getItems().remove(selected);
            excludedTopicsList.getItems().add(selected);
        }
    }

    private void includeTopic() {
        String selected = excludedTopicsList.getSelectionModel().getSelectedItem();
        if (selected != null) {
            excludedTopicsList.getItems().remove(selected);
            rankedTopicsList.getItems().add(selected);
        }
    }
}
