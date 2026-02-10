package uk.ac.soton.comp2300.sexual_health_journal;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import uk.ac.soton.comp2300.sexual_health_journal.controller.LoginController;
import uk.ac.soton.comp2300.sexual_health_journal.controller.PreviousIndividualController;
import uk.ac.soton.comp2300.sexual_health_journal.controller.RegistrationController;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.JournalEntry;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.User;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.Database;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.JournalQueries;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.UserQueries;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.JournalProcessor;
import uk.ac.soton.comp2300.sexual_health_journal.view.*;
import javax.crypto.SecretKey;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class App extends Application {
    // Attributes required across application
    private Stage primaryStage;
    private Scene scene;
    private BorderPane baseLayout;
    private User currentUser;
    private Database database;
    private JournalProcessor journalProcessor;
    private SecretKey secretKey;

    public void setSecretKey(SecretKey secretKey) {
        this.secretKey = secretKey;
    }

    public SecretKey getSecretKey() {
        return this.secretKey;
    }

    // Initialises requirements to start application
    @Override
    public void start(Stage stage) {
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

    // Loads the base layout used for sidebars in most windows
    public void loadBaseLayout() {
        if (baseLayout == null) {
            MainView mainView = new MainView(this);
            baseLayout = (BorderPane) mainView.getRoot();
            scene.setRoot(baseLayout);
        }
    }

    private void clearBaseLayout() {
        baseLayout = null;
    }

    public void switchToLogin() {
        clearBaseLayout();
        LoginView loginView = new LoginView(this);
        scene.setRoot(loginView.getRoot());
    }

    public void switchToHome() {
        loadBaseLayout();
        HomeView view = new HomeView(this);
        ((BorderPane) baseLayout.getCenter()).setCenter(view.getRoot());
    }

    public void switchToDetailedReading() {
        loadBaseLayout();
        DetailedReadingView view = new DetailedReadingView(this);
        ((BorderPane) baseLayout.getCenter()).setCenter(view.getRoot());
    }

    public void switchDigest() {
        loadBaseLayout();
        DigestView view = new DigestView(this);
        ((BorderPane) baseLayout.getCenter()).setCenter(view.getRoot());
    }

    public void switchToJournalInput() {
        loadBaseLayout();
        JournalInputView view = new JournalInputView(this);
        ((BorderPane) baseLayout.getCenter()).setCenter(view.getRoot());
    }

    public void switchToRegistration() {
        clearBaseLayout();
        RegistrationView registrationView = new RegistrationView(this);
        scene.setRoot(registrationView.getRoot());
    }

    public void switchToAccount() {
        loadBaseLayout();
        AccountView view = new AccountView(this);
        scene.setRoot(view.getRoot());
    }

    public void switchToPreviousOverview() {
        loadBaseLayout();
        PreviousOverviewView view = new PreviousOverviewView(this);
        ((BorderPane) baseLayout.getCenter()).setCenter(view.getRoot());
    }

    public void switchToSettingsView() {
        loadBaseLayout();
        SettingsView view = new SettingsView(this);
        ((BorderPane) baseLayout.getCenter()).setCenter(view.getRoot());
    }

    public void switchToReadingSummaryView() {
        loadBaseLayout();
        ReadingsSummaryView view = new ReadingsSummaryView(this);
        ((BorderPane) baseLayout.getCenter()).setCenter(view.getRoot());
    }

    public void switchToTutorialView() {
        loadBaseLayout();
        TutorialView view = new TutorialView(this);
        ((BorderPane) baseLayout.getCenter()).setCenter(view.getRoot());
    }
    public List<JournalEntry> getPreviousJournals() { //This function is used to generate a list of just the journal entries relevant to the user, while this is similar to a function in JournalQueries it is importantly distinct because it handles errors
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
        PreviousIndividualController c = (PreviousIndividualController) view.getController();
        c.setJournalEntry(this.getPreviousJournals().get(index), index); //This one switches to a genereic previous individual view before instantly telling it what Journal Entry it should expect
    }

    public String getMessage(){
        return "Welcome home"; //dummy
    }
}