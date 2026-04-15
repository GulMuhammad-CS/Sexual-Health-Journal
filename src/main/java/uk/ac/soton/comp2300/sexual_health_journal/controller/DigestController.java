package uk.ac.soton.comp2300.sexual_health_journal.controller;

import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.PieChart;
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
import uk.ac.soton.comp2300.sexual_health_journal.model.services.Encryption;

import java.util.List;

public class DigestController extends BaseController {
    @FXML
    private Label titleLabel;
    @FXML
    private TextArea digestBox1;
    @FXML
    private TextArea digestBox2;
    @FXML
    private TextArea digestBox3;
    @FXML
    private Button copyButton;
    @FXML
    private Label MostWrapped;
    @FXML
    private Label SadWrapped;
    @FXML
    private Label LongestWrapped;
    @FXML
    private VBox StatsSection;
    @FXML
    private LineChart<String, Number> lineChart;
    @FXML
    private VBox Graph1;
    @FXML
    private VBox Graph2;
    @FXML
    private VBox doctorSection;
    @FXML
    private VBox partnerSection;
    @FXML private PieChart pieChart;

    @Override
    public void attachEvents() {
        copyButton.setOnAction(event -> onCopy());
        loadDigest();
    }

    private void loadDigest() {
        try {
            User user = app.getCurrentUser();
            List<JournalEntry> entries = app.getPreviousJournals();
            if (user.getPreferences().isJournalProcessing() == false) {
                titleLabel.setText("You have opted out of processing");
                digestBox1.setText("Unfortunately due to your account settings, we are unable to provide key themes from your entries");
                digestBox2.setVisible(false);
                if (digestBox3 != null) digestBox3.setVisible(false);
                copyButton.setDisable(true);
                doctorSection.setVisible(false);
                if (partnerSection != null) {
                    partnerSection.setVisible(false);
                    partnerSection.setManaged(false);
                }
                StatsSection.setVisible(false);
                Graph1.setVisible(false);
                Graph2.setVisible(false);
            } else if (entries == null || entries.isEmpty()) {
                titleLabel.setText("No journal entries yet");
                digestBox1.setText("You haven't written any journal entries yet. Start journaling to see your monthly digest!");
                digestBox2.setVisible(false);
                if (digestBox3 != null) digestBox3.setVisible(false);
                doctorSection.setVisible(false);
                if (partnerSection != null) {
                    partnerSection.setVisible(false);
                    partnerSection.setManaged(false);
                }
                copyButton.setDisable(true);
                StatsSection.setVisible(false);
                Graph1.setVisible(false);
                Graph2.setVisible(false);
            } else {
                DigestGenerator dg = new DigestGenerator(app);
                Digest d = dg.generateDigest();
                List<List<String>> messages = d.getMessages();
                System.out.println(d.getMonthlyAnalysis());
                StatsSection.setVisible(true);
                doctorSection.setVisible(true);

                String relStatus = "";
                if (user.getRelationshipStatus() != null) {
                    relStatus = Encryption.decrypt(app.getSecretKey(), user.getRelationshipStatus());
                }

                if (partnerSection != null && "In a Relationship".equals(relStatus) && messages.size() > 2 && messages.get(2) != null && !messages.get(2).isEmpty()) {
                    partnerSection.setVisible(true);
                    partnerSection.setManaged(true);
                    digestBox3.setVisible(true);
                    String digest3Text = "";
                    for (String item : messages.get(2)) {
                        if (item != null && !item.isBlank()) {
                            digest3Text += "• " + item + "\n";
                        }
                    }
                    digestBox3.setText(digest3Text);
                } else if (partnerSection != null) {
                    partnerSection.setVisible(false);
                    partnerSection.setManaged(false);
                }

                Graph1.setVisible(true);
                Graph2.setVisible(true);
                digestBox2.setVisible(true);
                String digest1Text = "", digest2Text = "";
                for (String item : messages.get(0)) {
                    if (item != null && !item.isBlank()) {
                        digest1Text += "• " + item + "\n";
                    }
                }
                for (String item : messages.get(1)) {
                    if (item != null && !item.isBlank()) {
                        digest2Text += "• " + item + "\n";
                    }
                }
                digestBox1.setText(digest1Text);
                digestBox2.setText(digest2Text);
                lineChart.getData().add(d.getMoodPairs());
                pieChart.setData(d.getPieData());
                MostWrapped.setText("• Your most talked about topic is: " + d.getMostFrequent());
                SadWrapped.setText("• You've spoken most negatively about: " + d.getMostNegative());
                LongestWrapped.setText("• It's been the longest since you've talked about: " + d.getLongestTime(database.getJournalEntriesByUserID(app.getCurrentUser().getUserID()), app.getSecretKey()));

            }
        } catch (Exception e) {
            displayError("Failed to load digest. Please try again.");
            e.printStackTrace();
        }
    }


//      These are currently commented out as I don't think I should include emotional topics in an email to doctor even if it's important
//
// / if (digestBox2.getText().contains("You have mentioned that you are having troubles with your current contraception, you may want to speak to a doctor about alternatives")) {
//            returnDoctor.add("While the doctor may not be able to help, you may want to talk to someone about your emotional wellbeing");
//        }if (digestBox2.getText().contains("You have mentioned that you are having troubles with your current contraception, you may want to speak to a doctor about alternatives")) {
//            returnDoctor.add("While the doctor may not be able to help, you may want to talk to someone about your relationship");
//        }if (monthlyPoll.containsKey("Body Image") && monthlyPoll.get("Body Image").getAverageSentiment() < -0.4) {
//            returnDoctor.add("While the doctor may not be able to help, you may want to talk to someone about how you see yourself");
//        }///

    // Copies doctors points to the clipboard
    private void onCopy() {
        String doctorPoints = this.getDoctorEndDoctorNotes();
        String themes = digestBox1.getText() != null ? digestBox1.getText() : "";
        StringBuilder sb = new StringBuilder();

        if (!doctorPoints.isEmpty()) {
            if (sb.length() > 0) sb.append("\n\n");
            sb.append("To whom it may concern,\n\n");
            sb.append("I have been using a journal processor to analyse roughly where I stand and thought that I should mention what it found.\n");
            sb.append("Over the past month of journalling, it has identified me talking about: \n");
            sb.append(themes);
            sb.append("\n");
            if(doctorPoints!="") {
                sb.append("Beyond this, I thought it important to mention that it has identified I feel very negative about the following topics, potentially indicating a health concern:\n");
                sb.append(doctorPoints);
            }sb.append("I look forward to our next appointment,\n"+app.getCurrentUser().getUserName());
        }

        if (sb.length() > 0) {
            ClipboardContent clipboardContent = new ClipboardContent();
            clipboardContent.putString(sb.toString());
            Clipboard.getSystemClipboard().setContent(clipboardContent);
            displaySuccess("Digest copied to clipboard!");
        }
    }

    private String getDoctorEndDoctorNotes() {
        String returnDoctor="";
        if (digestBox2.getText().contains("You have mentioned your pregnancy, you should speak to your doctor about the next appropriate steps")) {
            returnDoctor += ("The user has mentioned pregnancy and wants to have a discussion about the important next step\n");
        }
        if (digestBox2.getText().contains("You have discussed physical symptoms in the journal previously, you should speak to a doctor at your nearest convenience")) {
            returnDoctor += ("The user has mentioned struggles with their physical health and would like to discuss these symptoms\n");
        }if (digestBox2.getText().contains("You have mentioned that you are having troubles with your current contraception, you may want to speak to a doctor about alternatives")) {
            returnDoctor += ("The user has discussed problems with their current contraception and would hoping to go over some other options\n");
        }
        if (digestBox2.getText().contains("You have mentioned problems with your sexual experiences, if these persist you may want to consult a doctor")) {
            returnDoctor += ("The user has discussed issues concering their sexual experiences and thought it important to discuss\n");
        }
        if (digestBox2.getText().contains("You have mentioned that you are having troubles with your current contraception, you may want to speak to a doctor about alternatives")) {
            returnDoctor += ("The user has discussed concerns around their medical maintenance and was hoping to have a discussion about where they currently stand\n");
        }
        return returnDoctor;
    }
}