package uk.ac.soton.comp2300.sexual_health_journal.view;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import uk.ac.soton.comp2300.sexual_health_journal.App;
import uk.ac.soton.comp2300.sexual_health_journal.controller.BaseController;

import java.io.IOException;
import java.util.Objects;

public class UIView {
    private Parent root;

    public UIView(App app, String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/" + fxmlPath));
            this.root = loader.load();

            setStyle();
            Object controller = loader.getController();
            if (controller instanceof BaseController) {
                BaseController baseController = (BaseController) controller;
                baseController.setApp(app);
                baseController.attachEvents();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void setStyle() {
        String cssPath = Objects.requireNonNull(App.class.getResource("css/styles.css")).toExternalForm();
        this.root.getStylesheets().add(cssPath);
    }

    public Parent getRoot() {
        return root;
    }
}
