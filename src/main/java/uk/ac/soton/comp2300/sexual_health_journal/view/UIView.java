package uk.ac.soton.comp2300.sexual_health_journal.view;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import uk.ac.soton.comp2300.sexual_health_journal.App;
import uk.ac.soton.comp2300.sexual_health_journal.controller.BaseController;

import java.io.IOException;
import java.util.Objects;

public class UIView {
    private Parent root;
    private BaseController controller;

    // Loads the FXML resource for a window, setting the style and attaching events.
    public UIView(App app, String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/" + fxmlPath));
            this.root = loader.load();

            //setStyle();
            Object controller = loader.getController();
            if (controller instanceof BaseController) {
                this.controller = (BaseController) controller;
                this.controller.setApp(app);
                this.controller.attachEvents();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Sets window styling
//    private void setStyle() {
//        String cssPath = Objects.requireNonNull(App.class.getResource("css/styles.css")).toExternalForm();
//        this.root.getStylesheets().add(cssPath);
//    }


    public Parent getRoot() {
        return root;
    }

    public BaseController getController() {
        return controller;
    }
}