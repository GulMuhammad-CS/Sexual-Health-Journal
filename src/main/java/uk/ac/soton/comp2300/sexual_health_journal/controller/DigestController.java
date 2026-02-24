package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.Digest;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.JournalEntry;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.JournalQueries;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.DigestGenerator;

import java.util.List;

public class DigestController extends BaseController {
    @FXML private Label titleLabel;
    @FXML private TextArea digestBox1;
    @FXML private TextArea digestBox2;
    @FXML private Button copyButton;

    @Override
    public void attachEvents() {
        copyButton.setOnAction(event -> onCopy());
        loadDigest();
    }

    // Loads the digest content into the two text areas
    // WARNING AI GENERATED - not sure if this is correct / might need to be changed later
    private void loadDigest() {
        try {
            List<JournalEntry> entries = app.getPreviousJournals();
            if (entries == null || entries.isEmpty()) {
                titleLabel.setText("No journal entries yet");
                digestBox1.setText("You haven't written any journal entries yet. Start journaling to see your monthly digest!");
                digestBox2.setText("You haven't written any journal entries yet. Start journaling to see your monthly digest!");
                copyButton.setDisable(true);
                return;
            }
            DigestGenerator dg = new DigestGenerator();
            Digest d = dg.generateDigest();
            List<String> messages = d.getMessages();

            digestBox1.setText(("-"+messages.get(0) + "\n-" + messages.get(1)));
            digestBox2.setText(("-"+messages.get(2) + "\n-" + messages.get(3)));
        } catch (Exception e) {
            displayError("Failed to load digest. Please try again.");
            e.printStackTrace();
        }
    }

    // Copies doctors points to the clipboard
    private void onCopy() {
        String doctorPoints = digestBox2.getText() != null ? digestBox2.getText() : "";

        StringBuilder sb = new StringBuilder();

        if (!doctorPoints.isEmpty()) {
            if (sb.length() > 0) sb.append("\n\n");
            sb.append("Some things identified from my Journal:\n");
            sb.append(doctorPoints);
        }

        if (sb.length() > 0) {
            ClipboardContent clipboardContent = new ClipboardContent();
            clipboardContent.putString(sb.toString());
            Clipboard.getSystemClipboard().setContent(clipboardContent);
            displaySuccess("Digest copied to clipboard!");
        }
    }
}