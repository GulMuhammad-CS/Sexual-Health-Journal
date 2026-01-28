package uk.ac.soton.comp2300.sexual_health_journal.view;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import uk.ac.soton.comp2300.sexual_health_journal.App;
import uk.ac.soton.comp2300.sexual_health_journal.controller.BaseController;

import java.io.IOException;
import java.net.URL;
import java.util.Objects;

/**
 * Base class for all UI Views.
 * Handles FXML loading, Controller setup, and CSS styling.
 */
public class UIView {
    private Parent root;

    public UIView(App app, String fxmlPath) {
        try {
            // 1. Construct the path and validate the resource exists
            String fullPath = "/uk/ac/soton/comp2300/sexual_health_journal/view/" + fxmlPath;
            URL xmlLocation = App.class.getResource(fullPath);

            if (xmlLocation == null) {
                throw new IOException("Critical Error: FXML file not found at " + fullPath +
                        ". Please check the filename and folder structure.");
            }

            FXMLLoader loader = new FXMLLoader(xmlLocation);

            // 2. Controller Factory: This allows controllers to be instantiated
            // even if they have custom constructors, avoiding NoSuchMethodException.
            loader.setControllerFactory(controllerClass -> {
                try {
                    // Try to see if the controller has a constructor that accepts 'App'
                    return controllerClass.getConstructor(App.class).newInstance(app);
                } catch (Exception e) {
                    try {
                        // Fallback to the default no-argument constructor
                        return controllerClass.getDeclaredConstructor().newInstance();
                    } catch (Exception ex) {
                        throw new RuntimeException("Failed to create controller: " + controllerClass.getName(), ex);
                    }
                }
            });

            // 3. Load the FXML hierarchy
            this.root = loader.load();

            // 4. Global CSS styling
            setStyle();

            // 5. Post-load initialization for BaseController types
            Object controller = loader.getController();
            if (controller instanceof BaseController baseController) {
                baseController.setApp(app);
                baseController.attachEvents();
            }

        } catch (IOException e) {
            System.err.println("Error loading FXML: " + fxmlPath);
            e.printStackTrace();
        }
    }

    private void setStyle() {
        try {
            URL cssResource = App.class.getResource("css/styles.css");
            if (cssResource != null) {
                String cssPath = cssResource.toExternalForm();
                this.root.getStylesheets().add(cssPath);
            }
        } catch (Exception e) {
            System.err.println("Could not load CSS: " + e.getMessage());
        }
    }

    public Parent getRoot() {
        return root;
    }
}