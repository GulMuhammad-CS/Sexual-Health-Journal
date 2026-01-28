package uk.ac.soton.comp2300.sexual_health_journal;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.User;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.Database;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.JournalProcessor;
import uk.ac.soton.comp2300.sexual_health_journal.view.*;

import java.io.IOException;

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
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("view/main-view.fxml"));
                baseLayout = (BorderPane) loader.load();

                scene.setRoot(baseLayout);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }


    public void switchToDetailedReading() {
        loadBaseLayout();
        DetailedReadingView view = new DetailedReadingView(this);
        baseLayout.setCenter(view.getRoot());
    }
    public void switchDigest() {
        loadBaseLayout();
        DigestView view = new DigestView(this);
        baseLayout.setCenter(view.getRoot());
    }

    public void switchToHome() {
        loadBaseLayout();
        HomeView view = new HomeView(this);
        baseLayout.setCenter(view.getRoot());
    }
    public void switchToJournalInput() {
        loadBaseLayout();
        JournalInputView view = new JournalInputView(this);
        baseLayout.setCenter(view.getRoot());
    }
    public void switchToLogin() {
        LoginView loginView = new LoginView(this);
        scene.setRoot(loginView.getRoot());
    }
    public void switchToReadingSummaryView() {
        ReadingsSummaryView readingsSummaryView = new ReadingsSummaryView(this);
        scene.setRoot(readingsSummaryView.getRoot());
    }
    public void switchToRegistration() {
        RegistrationView registrationView = new RegistrationView(this);
        scene.setRoot(registrationView.getRoot());
    }
    public void switchToSettingsView() {
        SettingsView view = new SettingsView(this);
        scene.setRoot(view.getRoot());
    }
    public void switchToTutorialView() {
        TutorialView view = new TutorialView(this);
        scene.setRoot(view.getRoot());
    }
}