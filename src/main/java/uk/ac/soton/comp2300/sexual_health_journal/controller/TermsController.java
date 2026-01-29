package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.beans.property.BooleanProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.stage.Stage;

import java.util.Dictionary;

public class TermsController extends BaseController {
    // Accepting General Terms
    // Opt-in to ...
    @FXML CheckBox termsCheck;
    @FXML CheckBox processingCheck;
    @FXML CheckBox deleteCheck;

    @FXML Button acceptButton;
    @FXML Button rejectButton;

    private BooleanProperty generalAcceptance;
    private Dictionary<String, Boolean> preferences;

    public void setGeneralAcceptance(BooleanProperty property) {
        this.generalAcceptance = property;
        if (termsCheck != null) {
            termsCheck.selectedProperty().bindBidirectional(generalAcceptance);
        }
        if (acceptButton != null) {
            acceptButton.disableProperty().bind(termsCheck.selectedProperty().not());
        }
    }

    public void setPreferences(Dictionary<String, Boolean> prefs) {
        this.preferences = prefs;
        if (preferences.get("optInProcessing") != null) {
            processingCheck.setSelected(preferences.get("optInProcessing"));
        }
        if (preferences.get("optInDelete") != null) {
            deleteCheck.setSelected(preferences.get("optInDelete"));
        }
    }

    @Override
    public void attachEvents() {
        acceptButton.setOnAction(event -> onAccept());
        rejectButton.setOnAction(event -> onReject());
    }

    private void onAccept() {
        if (preferences != null) {
            preferences.put("optInProcessing", processingCheck.isSelected());
            preferences.put("optInDelete", deleteCheck.isSelected());
        }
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
