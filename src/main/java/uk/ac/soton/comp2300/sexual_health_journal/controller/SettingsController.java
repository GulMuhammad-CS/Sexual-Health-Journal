package uk.ac.soton.comp2300.sexual_health_journal.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.TopicRanking;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.JournalQueries;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.Encryption;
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

        // Populate lists within UI - likely to occur within setupCurrentSettings once setup
        populateTopics();
        populateRelationshipStatus();
        populateGender(); // Changed method name
        setupCurrentSettings();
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
        // TODO: implement functionality to delete journals older than 90 days (if selected)
        try {
            boolean isHighContrast = highContrastCheck.isSelected();
            boolean isProcessing = processingCheck.isSelected();
            boolean isDeletion = deleteCheck.isSelected();

            boolean wasProcessing = app.getCurrentUser().getPreferences().isJournalProcessing();
            boolean wasDeletion = app.getCurrentUser().getPreferences().isJournalDeletion();

            if (!isProcessing && wasProcessing) {
                boolean confirmed = confirmSaveAction(
                        "Disable AI Processing?",
                        "Are you sure you want to disable AI processing? This will permanently delete your journal analysis data."
                );
                if (!confirmed) return; // Abort the save entirely if the user cancels

                try {
                    JournalQueries journalQueries = new JournalQueries(database);
                    journalQueries. deleteProcessingHistory(app.getCurrentUser().getUserID());
                } catch (Exception e) {
                    System.err.println("Minor error. Failed to purge processing history: " + e.getMessage());
                }
            }

            String jsonString = null;
            byte[] encTopicRanking = null;
            // Only serialize manual topic rankings if the user has opted out of AI processing
            if (!isProcessing) {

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
                encTopicRanking = Encryption.encrypt(app.getSecretKey(), jsonString);
                System.out.println("Serialized Topic Ranking (Enum Names): " + jsonString);
            }

            if (isDeletion) {
                if (!wasDeletion) {
                    boolean confirmed = confirmSaveAction(
                            "Enable Automatic Deletion?",
                            "Any journal entries older than 90 days will be permanently deleted right now, and automatically in the future."
                    );
                    if (!confirmed) return;
                }

                try {
                    // Calculate exactly 90 days ago
                    String cutoffDate = LocalDate.now().minusDays(90).format(DateTimeFormatter.ISO_LOCAL_DATE);
                    JournalQueries journalQueries = new JournalQueries(database);
                    journalQueries.deleteOldEntries(app.getCurrentUser().getUserID(), cutoffDate);
                    System.out.println("Cleaned up journals older than 90 days.");
                } catch (Exception e) {
                    System.err.println("Minor error. Failed to delete old journals: " + e.getMessage());
                }
            }

            String status = relationshipStatusBox.getValue();
            String gender = genderChoiceBox.getValue();

            try {
                byte[] encStatus = (status != null) ? Encryption.encrypt(app.getSecretKey(), status) : null;
                byte[] encGender = (gender != null) ? Encryption.encrypt(app.getSecretKey(), gender) : null;

                String userQuery = "UPDATE Users SET RelationshipStatus = ?, GenderIdentity = ? WHERE UserID = ?";
                database.executeUpdate(userQuery, encStatus, encGender, app.getCurrentUser().getUserID());


                String prefQuery = "UPDATE Preferences SET JournalProcessing = ?, JournalDeletion = ?, HighContrastColour = ?, TopicRanking = ? WHERE UserID = ?";
                database.executeUpdate(prefQuery, isProcessing, isDeletion, isHighContrast, encTopicRanking, app.getCurrentUser().getUserID());


                app.getCurrentUser().setRelationshipStatus(encStatus);
                app.getCurrentUser().setGenderIdentity(encGender);

                app.getCurrentUser().getPreferences().setJournalProcessing(isProcessing);
                app.getCurrentUser().getPreferences().setJournalDeletion(isDeletion);
                app.getCurrentUser().getPreferences().setHighContrastColour(isHighContrast);
                app.getCurrentUser().getPreferences().setTopicRanking(encTopicRanking);

            } catch (Exception e) {
                displayError("Failed to save relationship status: " + e.getMessage());
            }

            displaySuccess("Settings saved successfully");

        } catch (JsonProcessingException e) {
            displayError("Failed to save settings: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            displayError("Failed to save settings: " + e.getMessage());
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
        try {
            byte[] savedRelStatus = app.getCurrentUser().getRelationshipStatus();
            if (savedRelStatus != null && savedRelStatus.length > 0) {
                relationshipStatusBox.setValue(Encryption.decrypt(app.getSecretKey(), savedRelStatus));
            }


            byte[] savedGender = app.getCurrentUser().getGenderIdentity();
            if (savedGender != null && savedGender.length > 0) {
                genderChoiceBox.setValue(Encryption.decrypt(app.getSecretKey(), savedGender));
            }
            processingCheck.setSelected(app.getCurrentUser().getPreferences().isJournalProcessing());
            deleteCheck.setSelected(app.getCurrentUser().getPreferences().isJournalDeletion());
            highContrastCheck.setSelected(app.getCurrentUser().getPreferences().isHighContrastColour());

            byte[] savedRanking = app.getCurrentUser().getPreferences().getTopicRanking();

            if (savedRanking != null && savedRanking.length > 0 && !processingCheck.isSelected()) {
                // Decrypt and Deserialise
                String decryptedJson = Encryption.decrypt(app.getSecretKey(), savedRanking);
                ObjectMapper mapper = new ObjectMapper();
                TopicRanking ranking = mapper.readValue(decryptedJson, TopicRanking.class);

                // Clear default population and load saved state
                rankedTopicsList.getItems().clear();
                excludedTopicsList.getItems().clear();

                for (String topicEnum : ranking.getRankedTopics()) {
                    JournalTopic topic = JournalTopic.valueOf(topicEnum);
                    rankedTopicsList.getItems().add(topic.getTopicName());
                }
                for (String topicEnum : ranking.getExcludedTopics()) {
                    JournalTopic topic = JournalTopic.valueOf(topicEnum);
                    excludedTopicsList.getItems().add(topic.getTopicName());
                }

            } else {
                // Fallback to default full list if no valid saved ranking exists
                populateTopics();
            }
        } catch(Exception e) {
            displayError("Failed to load settings: " + e.getMessage());
            e.printStackTrace(); // Good for debugging in the console
        }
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

    private boolean confirmSaveAction(String header, String content) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Action");
        alert.setHeaderText(header);
        alert.setContentText(content);
        return alert.showAndWait().filter(response -> response == ButtonType.OK).isPresent();
    }
}
