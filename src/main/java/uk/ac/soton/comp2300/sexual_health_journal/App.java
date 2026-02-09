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
import uk.ac.soton.comp2300.sexual_health_journal.model.services.JournalProcessor;
import uk.ac.soton.comp2300.sexual_health_journal.view.*;
import javax.crypto.SecretKey;
import java.sql.SQLException;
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
        scene.setRoot(view.getRoot());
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

    public List<JournalEntry> getPreviousJournals(){  //Dummy function
        JournalEntry j1 = new JournalEntry(1, 0, "01/01/2026", new byte[]{84, 104, 105, 115, 32, 105, 115, 32, 109, 121, 32, 102, 105, 114, 115, 116, 32, 106, 111, 117, 114, 110, 97, 108, 32, 101, 110, 116, 114, 121}, new byte[]{86, 111, 105, 100});
        JournalEntry j2 = new JournalEntry(2, 0, "02/01/2026", new byte[]{84, 104, 105, 115, 32, 105, 115, 32, 109, 121, 32, 115, 101, 99, 111, 110, 100, 32, 106, 111, 117, 114, 110, 97, 108, 32, 101, 110, 116, 114, 121}, new byte[]{86, 111, 105, 100});

        JournalEntry j3 = new JournalEntry(3, 0, "03/01/2026", new byte[]{84, 104, 105, 115, 32, 105, 115, 32, 109, 121, 32, 116, 104, 105, 114, 100, 32, 106, 111, 117, 114, 110, 97, 108, 32, 101, 110, 116, 114, 121}, new byte[]{86, 111, 105, 100});

        JournalEntry j4 = new JournalEntry(4, 0, "04/01/2026", new byte[]{84, 104, 105, 115, 32, 105, 115, 32, 109, 121, 32, 102, 111, 117, 114, 116, 104, 32, 106, 111, 117, 114, 110, 97, 108, 32, 101, 110, 116, 114, 121}, new byte[]{86, 111, 105, 100});

        JournalEntry j5 = new JournalEntry(5, 0, "05/01/2026", new byte[]{84, 104, 105, 115, 32, 105, 115, 32, 109, 121, 32, 102, 105, 102, 116, 104, 32, 106, 111, 117, 114, 110, 97, 108, 32, 101, 110, 116, 114, 121}, new byte[]{86, 111, 105, 100});

        JournalEntry j6 = new JournalEntry(6, 0, "06/01/2026", new byte[]{84, 104, 105, 115, 32, 105, 115, 32, 109, 121, 32, 115, 105, 120, 116, 104, 32, 106, 111, 117, 114, 110, 97, 108, 32, 101, 110, 116, 114, 121}, new byte[]{86, 111, 105, 100});
        List<JournalEntry> list=List.of(j1,j2,j3,j4,j5,j6);

        return list;
    }public JournalEntry getNextJournalEntry(JournalEntry je) { //Fix these at some point
        List<JournalEntry> journals = getPreviousJournals();
        int currentIndex = je.getJournalID() + 1;
        if (currentIndex >= 0 && currentIndex < journals.size() + 1) {
            return journals.get(currentIndex + 1);
        }
        return null;
    }
    public JournalEntry getPreviousJournalEntry(JournalEntry je) {
        List<JournalEntry> journals = getPreviousJournals();
        int currentIndex = je.getJournalID() - 1;
        if (currentIndex > 0) {
            return journals.get(currentIndex - 1);
        }
        return null;
    }public void switchToReadPreviousJournal(int i) {
        loadBaseLayout();
        PreviousIndividualView view = new PreviousIndividualView(this);
        ((BorderPane) baseLayout.getCenter()).setCenter(view.getRoot());
        PreviousIndividualController c = (PreviousIndividualController) view.getController();
        c.setJournalEntry(this.getPreviousJournals().get(i));
    }

    public String getMessage(){
        return "Welcome home"; //dummy
    }
}