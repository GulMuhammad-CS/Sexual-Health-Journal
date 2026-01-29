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

}
