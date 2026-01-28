package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.event.ActionEvent;
import uk.ac.soton.comp2300.sexual_health_journal.App;

import javax.swing.*;

public abstract class BaseController {
    protected App app;

    public void setApp(App app) {
        this.app = app;
    }

    public void attachEvents() {

    }


    //These are all the "switch events" so that all subcontrollers can derive, not all need access to but they are often shared (all but home should  have a home button)
    public void toHome(ActionEvent actionEvent) {
        System.out.println("Moves to home");
        app.switchToHome();
    }
    public void toRegistration(ActionEvent actionEvent) {
        System.out.println("Moves to Reg");
        app.switchToRegistration();
    }
    public void toInputPage(ActionEvent actionEvent) {
        System.out.println("Moves to input");
        app.switchToJournalInput();
    }
    public void toLogIn(ActionEvent actionEvent) {
        System.out.println("Moves to login");
        app.switchToLogin();
    }
    public void toDigest(ActionEvent actionEvent) {
        System.out.println("Moves to digest");
        app.switchDigest();
    }
    public void toPreviousEntries(ActionEvent actionEvent) {
        System.out.println("Moves to reading");
        app.switchToDetailedReading();
    }public void toSummary(ActionEvent actionEvent) {
        System.out.println("Moves to summary");
        app.switchToReadingSummaryView();
    }public void toSettings(ActionEvent actionEvent) {
        System.out.println("Moves to settings");
        app.switchToSettingsView();
    }public void toTutorial(ActionEvent actionEvent) {
        System.out.println("Moves to tutorial");
        app.switchToTutorialView();
    }
}
