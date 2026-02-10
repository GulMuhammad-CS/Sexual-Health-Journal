package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.BorderPane;
import uk.ac.soton.comp2300.sexual_health_journal.App;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.JournalEntry;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class HomeController extends BaseController {

    @FXML private Button InputButton;
    @FXML private Label titleLabel;
    @FXML private Label subtitleLabel;
    @FXML private PreviousOverviewController previousOverviewController;

    @Override
    public void setApp(App app) {
        super.setApp(app);

        if (previousOverviewController != null) {
            previousOverviewController.setApp(app);
            previousOverviewController.attachEvents();
            updateMessaging();
        }
    }

    @Override
    public void attachEvents() {
        InputButton.setOnAction(event -> {app.switchToJournalInput();});
    }

    public void updateMessaging() {
        String today = LocalDate.now().format(DateTimeFormatter.ISO_DATE);
        List<JournalEntry> items = previousOverviewController.getJournalTable().getItems();
        if (items.size() > 0) {
            if (previousOverviewController.getJournalTable().getItems().get(0).getDate().equals(today)) {
                titleLabel.setText("Home Overview");
                subtitleLabel.setText("Well done for writing today's journal!");
            }
        }
    }
}
