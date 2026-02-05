package uk.ac.soton.comp2300.sexual_health_journal;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import uk.ac.soton.comp2300.sexual_health_journal.controller.PreviousIndividualController;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.User;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.JournalEntry;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.Database;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.JournalProcessor;
import uk.ac.soton.comp2300.sexual_health_journal.view.*;

import java.io.IOException;
import java.util.List;

public class App extends Application {
    private Stage primaryStage;
    private Scene scene;
    private BorderPane baseLayout;

    private User currentUser;
    private Database database;
    private JournalProcessor journalProcessor;

    @Override
    public void start(Stage stage) throws IOException {
        this.primaryStage = stage;
        this.scene = new Scene(new BorderPane(), 800, 600);

        primaryStage.setTitle("Sexual Health Journal");
        primaryStage.setScene(scene);

        switchToLogin();
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch();
    }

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
    }public void switchToPreviousOverview() {
        loadBaseLayout();
        PreviousOverviewView view = new PreviousOverviewView(this);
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
    }public void switchToAccount() {
        loadBaseLayout();
        AccountView view = new AccountView(this);
        ((BorderPane) baseLayout.getCenter()).setCenter(view.getRoot());
    }
    public List<JournalEntry> getPreviousJournals(){
            JournalEntry Journal1=new JournalEntry(0,"01/01/2026","This is my first journal entry");   //Oldest journal entry is lowest ID
        JournalEntry Journal2=new JournalEntry(1,"15/01/2026","This is my second journal entry");
        JournalEntry Journal3=new JournalEntry(2,"01/02/2026","This is my third journal entry");
        JournalEntry Journal4=new JournalEntry(3,"15/02/2026","This is my fourth journal entry");
        JournalEntry Journal5=new JournalEntry(4,"01/03/2026","This is my fifth journal entry");
        JournalEntry Journal6=new JournalEntry(5,"15/03/2026","This is my sixth journal entry");
        return List.of(Journal1,Journal2,Journal3,Journal4,Journal5);
    }public void switchToReadPreviousJournal(int i){
        JournalEntry currentJournal=this.getPreviousJournals().get((i));
        loadBaseLayout();
        PreviousIndividualView view = new PreviousIndividualView(this);
        PreviousIndividualController controller = (PreviousIndividualController) view.getController();
        controller.setJournalEntry(currentJournal);
        ((BorderPane) baseLayout.getCenter()).setCenter(view.getRoot());
    }
    public JournalEntry getNextJournalEntry(JournalEntry current) {
        if(current.getId()<this.getPreviousJournals().size()-1){
            return this.getPreviousJournals().get(current.getId()+1);
        }
        return null;
    }
    public JournalEntry getPreviousJournalEntry(JournalEntry current) {
        if(current.getId()>0){
            return this.getPreviousJournals().get(current.getId()-1);
        }
        return null;
    }
    public String getMessage(){
        return "Hello, Welcome Home Page";
    }
}