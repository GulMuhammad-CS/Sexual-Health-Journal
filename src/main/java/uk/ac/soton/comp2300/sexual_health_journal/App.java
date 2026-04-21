package uk.ac.soton.comp2300.sexual_health_journal;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import uk.ac.soton.comp2300.sexual_health_journal.controller.DetailedReadingController;
import uk.ac.soton.comp2300.sexual_health_journal.controller.JournalInputController;
import uk.ac.soton.comp2300.sexual_health_journal.controller.PreviousIndividualController;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.JournalEntry;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.User;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.Database;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.JournalQueries;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.JournalProcessor;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.seedDatabase;
import uk.ac.soton.comp2300.sexual_health_journal.view.*;
import javax.crypto.SecretKey;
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
    public void start(Stage stage) throws SQLException {
        journalProcessor = new JournalProcessor();
        try {
            // Creates database
            this.database=new Database(Database.name);
            this.database.createDatabase();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        // Sets initial scene
        seedDatabase sd = new seedDatabase(database);
        seedDatabase.makingDatabase();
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

            javafx.application.Platform.runLater(() -> {
                scene.getStylesheets().clear();
                String cssFile = isHighContrast ? "highContrastStyles.css" : "styles.css";
                var resource = getClass().getResource("css/" + cssFile);

                if (resource != null) {
                    scene.getStylesheets().add(resource.toExternalForm());
                }
            });
        }
    }
    private void showFullScreen(UIView view) {
        clearBaseLayout();
        scene.setRoot(view.getRoot());
        applyCurrentTheme();
    }
    private void showInBaseLayout(UIView view) {
        loadBaseLayout();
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

        showFullScreen(new TutorialView(this));
    }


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

    public void switchToReadPreviousJournal(int index) {
        loadBaseLayout();
        PreviousIndividualView view = new PreviousIndividualView(this);
        ((BorderPane) baseLayout.getCenter()).setCenter(view.getRoot());
        applyCurrentTheme();
        PreviousIndividualController c = (PreviousIndividualController) view.getController();
        if (c != null) {
            c.setJournalEntry(this.getPreviousJournals().get(index), index);
        }
        c.setJournalEntry(this.getPreviousJournals().get(index), index);
    }
    public void switchToEditJournal(String journal, int mood){
        loadBaseLayout();
        JournalInputView view= new JournalInputView(this);
        ((BorderPane) baseLayout.getCenter()).setCenter(view.getRoot());
        JournalInputController c = (JournalInputController) view.getController();
        c.importEditJournal(journal, mood);
    }

    public void resetLogins() {
        this.currentUser = null;
        this.secretKey = null;
        this.dismissedResourceIds.clear();
    }
}