package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.scene.media.AudioClip;
import uk.ac.soton.comp2300.sexual_health_journal.App;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.Database;

import java.util.Objects;

public abstract class BaseController {
    protected App app;
    protected Database database;
    public void setApp(App app) {

        this.app = app;
        if (app != null){
            this.database = app.getDatabase();
        };
    }

    public void attachEvents() {

    }

    protected void playSound(String fileName) {
        try {
            String path = Objects.requireNonNull(App.class.getResource("audio/" + fileName)).toExternalForm();
            new AudioClip(path).play();
        } catch (Exception e) {
            System.out.println("Error playing sound: " + e.getMessage());
        }
    }

    protected void playSuccessSound() {
        playSound("success.mp3");
    }

    protected void playErrorSound() {
        playSound("error.mp3");
    }
}
