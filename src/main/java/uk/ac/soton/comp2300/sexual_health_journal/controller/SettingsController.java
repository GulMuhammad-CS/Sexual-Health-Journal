package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.JournalTopic;

import static uk.ac.soton.comp2300.sexual_health_journal.model.services.Encryption.encrypt;

public class SettingsController extends BaseController {

    @FXML private CheckBox highContrastCheck;
    @FXML private ChoiceBox<String> relationshipStatusBox;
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
        // TODO: based on certain settings, check to confirm saving selection

        // TODO: take items selected in UI
        String status = relationshipStatusBox.getValue();
        try{
            byte[] encStatus=encrypt(app.getSecretKey(), status);
            String statusQuery="UPDATE Users SET RelationshipStatus = ? WHERE UserID = ?";
            database.executeUpdate(statusQuery, encStatus,app.getCurrentUser().getUserID());
        } catch (Exception e) {
            displayError("Failed to save relationship status: " + e.getMessage());
        }


        // TODO: creation of topic ranking object that gets converted to JSON using jackson
        displaySuccess("Settings saved successfully.");
    }

    public void setupCurrentSettings() {
        // Calls to DB etc.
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
