package uk.ac.soton.comp2300.sexual_health_journal;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import uk.ac.soton.comp2300.sexual_health_journal.controller.DetailedReadingController;
import uk.ac.soton.comp2300.sexual_health_journal.controller.PreviousIndividualController;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.JournalEntry;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.User;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.Database;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.JournalQueries;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.JournalProcessor;
import uk.ac.soton.comp2300.sexual_health_journal.view.*;
import javax.crypto.SecretKey;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class App extends Application {
    // Attributes required across application
    private Stage primaryStage;
    private Scene scene;
    private boolean isHighContrast=false;
    private BorderPane baseLayout;
    private User currentUser;
    private Database database;
    private JournalProcessor journalProcessor;
    private SecretKey secretKey;

    private final Set<Integer> dismissedResourceIds = new HashSet<>();

    public Set<Integer> getDismissedResourceIds() { return dismissedResourceIds; }

    public void dismissResource(int resourceId) { dismissedResourceIds.add(resourceId); }


    public void setSecretKey(SecretKey secretKey) {
        this.secretKey = secretKey;
    }

    public SecretKey getSecretKey() {
        return this.secretKey;
    }

    // Initialises requirements to start application
    @Override
    public void start(Stage stage) {
        journalProcessor = new JournalProcessor();
        try {
            // Creates database
            this.database=new Database(Database.name);
            this.database.createDatabase();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        // Sets initial scene
        this.primaryStage = stage;
        this.scene = new Scene(new BorderPane(), 800, 600);
        primaryStage.setTitle("Sexual Health Journal");
        primaryStage.setScene(scene);


        // Switches to log in to start and displays window
        switchToLogin();
        primaryStage.show();
    }
    public void showView(UIView view) {
        if (scene == null) {
            scene = new Scene(view.getRoot());
            primaryStage.setScene(scene);
        } else {
            scene.setRoot(view.getRoot());
        }
        // Ensure the current theme is applied to the scene
        applyCurrentTheme();
    }



    public void updateTheme(boolean isHighContrast) {
        this.isHighContrast = isHighContrast;
        applyCurrentTheme();
    }

    private void applyCurrentTheme() {
        if (scene != null) {
            // This clears the Global Rulebook
            scene.getStylesheets().clear();

            // Ensure this path matches your folder structure exactly!
            String cssFile = isHighContrast ? "highContrastStyles.css" : "styles.css";
            var resource = getClass().getResource("css/" + cssFile);

            if (resource != null) {
                scene.getStylesheets().add(resource.toExternalForm());
            } else {
                System.err.println("CSS Resource not found: " + cssFile);
            }
        }
    }
    private void showFullScreen(UIView view) {
        clearBaseLayout(); // Reset the sidebar layout reference
        scene.setRoot(view.getRoot());
        applyCurrentTheme();
    }
    private void showInBaseLayout(UIView view) {
        loadBaseLayout(); // Ensures the BorderPane and Sidebars are present
        // Assuming your MainView (BaseLayout) center is another BorderPane or Pane
        ((BorderPane) baseLayout.getCenter()).setCenter(view.getRoot());
        applyCurrentTheme();
    }

    public static void main(String[] args) {
        launch();
    }

    public Database getDatabase() {
        return database;
    }
    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }
    public User getCurrentUser() {
        return currentUser;
    }
    public JournalProcessor getJournalProcessor() { return  journalProcessor; }

    // Loads the base layout used for sidebars in most windows
    public void loadBaseLayout() {
        if (baseLayout == null) {
            MainView mainView = new MainView(this);
            baseLayout = (BorderPane) mainView.getRoot();
            scene.setRoot(baseLayout);
            applyCurrentTheme();
        }
    }

    private void clearBaseLayout() {
        baseLayout = null;
    }
    public void switchToLogin() {
        showFullScreen(new LoginView(this));
    }

    public void switchToHome() {
        showInBaseLayout(new HomeView(this));
    }

    public DetailedReadingController switchToDetailedReading() {
        try {
            loadBaseLayout();
            DetailedReadingView view = new DetailedReadingView(this);
            ((BorderPane) baseLayout.getCenter()).setCenter(view.getRoot());
            applyCurrentTheme();
            return (DetailedReadingController) view.getController();
        } catch (Exception e) {
            System.err.println("Failed to load detailed reading view: " + e.getMessage());
            return null;
        }
    }

    public void switchDigest() {
        showInBaseLayout(new DigestView(this));
    }

    public void switchToJournalInput() {
        showInBaseLayout(new JournalInputView(this));
    }

    public void switchToRegistration() {
        showFullScreen(new RegistrationView(this));
    }

    public void switchToPreviousOverview() {
        showInBaseLayout(new PreviousOverviewView(this));
    }

    public void switchToSettingsView() {
        showInBaseLayout( new SettingsView(this));
    }

    public void switchToReadingSummary() {
        showInBaseLayout( new ReadingsSummaryView(this));
    }

    public void switchToTutorialView() {
        // Clear the base layout so the tutorial takes up the full screen
        showFullScreen(new TutorialView(this));
    }

    // This function is used to generate a list of just the journal entries relevant to the user,
    // while this is similar to a function in JournalQueries it is importantly distinct because it handles errors
    public List<JournalEntry> getPreviousJournals() {
        List<JournalEntry> list = new ArrayList<>();
        try {
            JournalQueries jq = new JournalQueries(this.database);
            List<JournalEntry> dbEntries = jq.getAllEntries(this.getCurrentUser().getUserID());
            for (int i = dbEntries.size() - 1; i >= 0; i--) {
                list.add(dbEntries.get(i));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // This function switches to a generic, previous individual view before instantly telling it what Journal Entry it should expect
    public void switchToReadPreviousJournal(int index) {
        loadBaseLayout();
        PreviousIndividualView view = new PreviousIndividualView(this);
        ((BorderPane) baseLayout.getCenter()).setCenter(view.getRoot());
        applyCurrentTheme();
        PreviousIndividualController c = (PreviousIndividualController) view.getController();
        if (c != null) {
            c.setJournalEntry(this.getPreviousJournals().get(index), index);
        }
    }

    public void resetLogins() {
        this.currentUser = null;
        this.secretKey = null;
        this.dismissedResourceIds.clear();

    }
}