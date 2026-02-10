package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.beans.property.BooleanProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.stage.Stage;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.Preferences;

public class TermsController extends BaseController {
    @FXML CheckBox termsCheck;
    @FXML CheckBox processingCheck;
    @FXML CheckBox deleteCheck;

    @FXML Button acceptButton;
    @FXML Button rejectButton;

    private BooleanProperty generalAcceptance;
    private Preferences preferences;

    // Sets up bindings to disable buttons if general terms are not accepted
    public void setGeneralAcceptance(BooleanProperty property) {
        this.generalAcceptance = property;
        if (termsCheck != null) {
            termsCheck.selectedProperty().bindBidirectional(generalAcceptance);
        }
        if (acceptButton != null) {
            acceptButton.disableProperty().bind(termsCheck.selectedProperty().not());
        }
    }

    // Bind checkbox buttons with preference object's boolean properties
    public void setPreferences(Preferences prefs) {
        this.preferences = prefs;
        if (processingCheck != null) {
            processingCheck.selectedProperty().bindBidirectional(prefs.journalProcessingProperty());
        }
        if (deleteCheck != null) {
            deleteCheck.selectedProperty().bindBidirectional(prefs.journalDeletionProperty());
        }
    }

    @Override
    public void attachEvents() {
        acceptButton.setOnAction(event -> onAccept());
        rejectButton.setOnAction(event -> onReject());
    }

    private void onAccept() {
        close();
    }
    private void onReject() {
        if (generalAcceptance != null) {
            generalAcceptance.set(false);
        }
        close();
    }
    private void close() {
        Stage stage = (Stage) acceptButton.getScene().getWindow();
        stage.close();
    }
}
