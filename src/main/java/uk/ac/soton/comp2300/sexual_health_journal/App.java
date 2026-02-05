package uk.ac.soton.comp2300.sexual_health_journal;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import uk.ac.soton.comp2300.sexual_health_journal.controller.LoginController;
import uk.ac.soton.comp2300.sexual_health_journal.controller.RegistrationController;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.User;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.Database;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.JournalProcessor;
import uk.ac.soton.comp2300.sexual_health_journal.view.*;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.sql.SQLException;

public class App extends Application {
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

    @Override
    public void start(Stage stage) throws IOException {
        try{
            this.database=new Database(Database.name);
            this.database.createDatabase();


        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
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

    public Database getDatabase() {
        return database;
    }
    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }
    public User getCurrentUser() {
        return currentUser;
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
    }

}