package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.VBox;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.Digest;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.JournalEntry;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.User;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.JournalQueries;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.DigestGenerator;

import java.util.List;

public class DigestController extends BaseController {
    @FXML private Label titleLabel;
    @FXML private TextArea digestBox1;
    @FXML private TextArea digestBox2;
    @FXML private Button copyButton;
    @FXML private Label MostWrapped;
    @FXML private Label SadWrapped;
    @FXML private Label LongestWrapped;
    @FXML private VBox StatsSection;
    @Override
    public void attachEvents() {
        copyButton.setOnAction(event -> onCopy());
        loadDigest();
    }
    private void loadDigest() {
        try {
            User user=app.getCurrentUser();
            List<JournalEntry> entries = app.getPreviousJournals();
            if (user.getPreferences().isJournalProcessing()==false) {
                titleLabel.setText("You have opted out of processing");
                digestBox1.setText("Unfortunately due to your account settings, we are unable to provide key themes from your entries");
                digestBox2.setText("To change this please go into account settings and save changes to 'Opt Into Journal Processing'");
                copyButton.setDisable(true);
                StatsSection.setVisible(false);
            }else if(entries == null || entries.isEmpty()){
                titleLabel.setText("No journal  entries yet");
                digestBox1.setText("You haven't written any journal entries yet. Start journaling to see your monthly digest!");
                digestBox2.setText("You haven't written any journal entries yet. Start journaling to see your monthly digest!");
                copyButton.setDisable(true);
                StatsSection.setVisible(false);

            }else {
                DigestGenerator dg = new DigestGenerator(app);
                Digest d = dg.generateDigest();
                List<List<String>> messages = d.getMessages();
                System.out.println(d.getMonthlyAnalysis());
                StatsSection.setVisible(true);
                String digest1Text = "", digest2Text="";
                for (String item : messages.get(0)) {
                    if (item != null && !item.isBlank()) {
                        digest1Text += "•" + item + "\n";
                    }
                }
                for (String item : messages.get(1)) {
                    if (item != null && !item.isBlank()) {
                        digest2Text += "•" + item + "\n";
                    }
                }
                digestBox1.setText(digest1Text);
                digestBox2.setText(digest2Text);
                MostWrapped.setText("• Your most talked about topic is: "+d.getMostFrequent());
                SadWrapped.setText("• You've spoken most negatively about: "+d.getMostNegative());
                LongestWrapped.setText("• It's been the longest since you've talked about: "+d.getLongestTime(database.getJournalEntriesByUserID(app.getCurrentUser().getUserID()),app.getSecretKey()));
            }
        } catch (Exception e) {
            displayError("Failed to load digest. Please try again.");
            e.printStackTrace();
        }
    }

    // Copies doctors points to the clipboard
    private void onCopy() {
        String doctorPoints = digestBox2.getText() != null ? digestBox2.getText() : "";
        String themes=digestBox1.getText()!=null?digestBox1.getText():"";
        StringBuilder sb = new StringBuilder();

        if (!doctorPoints.isEmpty()) {
            if (sb.length() > 0) sb.append("\n\n");
            sb.append("What to say to your doctor:\n\n");
            sb.append("''\n");
            sb.append("I have been using a journal processor to analyse roughly where I stand and thought that I should mention what it found.\n");
            sb.append("Over the past month of journalling, it has identified me talking about: \n");
            sb.append(themes);
            sb.append("\n''\n\n");
            sb.append("Beyond this, you may want to mention these health concerns we've found out about:\n");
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