package uk.ac.soton.comp2300.sexual_health_journal.model.services;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import org.jspecify.annotations.NonNull;
import uk.ac.soton.comp2300.sexual_health_journal.App;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.Digest;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.JournalEntry;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.Topic;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.Database;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.JournalQueries;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

public class DigestGenerator {
    private final Database database;
    private final App app;

    public DigestGenerator(App app) {
        this.app = app;
        this.database = app.getDatabase();
    }

    private @NonNull List<Map<String, TopicAnalysis>> getFromDB() {
        LocalDate oneMonthAgo = LocalDate.now().minusDays(30);
        List<JournalEntry> jList = app.getPreviousJournals();

        List<Map<String, TopicAnalysis>> returnList = new ArrayList<>();
        for (JournalEntry entry : jList) {
            LocalDate entryDate = LocalDate.parse(entry.getDate());
            if (entryDate.isAfter(oneMonthAgo)) {
                try {
                    Map<String, TopicAnalysis> map = entry.getAnalysisMap(app.getSecretKey());
                    if (map != null) {
                        returnList.add(map);
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }if(returnList.size()<4){

        }
        return returnList;
    }

    private Map<String, TopicAnalysis> generateDigestForMonth() {
        List<Map<String, TopicAnalysis>> pastMonthList = this.getFromDB();
        Map<String, TopicAnalysis> monthlyMap = new HashMap<>();
        for (Map<String, TopicAnalysis> analysis : pastMonthList) {
            for (Map.Entry<String, TopicAnalysis> entry : analysis.entrySet()) {
                monthlyMap.merge(entry.getKey(), entry.getValue(), (existing, incoming) -> {
                    List<TopicAnalysis> toMerge = List.of(existing, incoming);
                    TopicAnalysis merged = new TopicAnalysis();
                    for (TopicAnalysis ta : toMerge) {
                        for (int i = 0; i < ta.getFrequency(); i++) {
                            merged.update(ta.getAverageSentiment());
                        }
                    }
                    return merged;
                });
            }
        }
        return monthlyMap;
    }
    public XYChart.Series<String, Number> getChart() {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Daily Mood");
        if (app.getCurrentUser() == null) {
            return series;
        }
        try {
            JournalQueries queries = new JournalQueries(database);
            Map<String, Integer> moodPairs = queries.getMoodPairs(app.getCurrentUser().getUserID());

            List<Map.Entry<String, Integer>> entries = new ArrayList<>(moodPairs.entrySet());
            Collections.reverse(entries);

            for (Map.Entry<String, Integer> entry : entries) {
                series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return series;
    }

    public Digest generateDigest() {
        Map<String, TopicAnalysis> monthlyAnalysis = generateDigestForMonth();
        List<List<String>> messages = generateMessages(monthlyAnalysis);
        XYChart.Series<String,Number> moodPairs=this.getChart();
        ObservableList<PieChart.Data> pieData=this.getTopicFrequencyPieData();
        return new Digest(monthlyAnalysis, messages, moodPairs,pieData,app);
    }

    private List<List<String>> generateMessages(Map<String, TopicAnalysis> monthlyPoll) {
        // remove the internal call to generateDigestForMonth() — use the parameter directly
        List<String> returnThemes = new ArrayList<>();
        List<String> returnDoctor = new ArrayList<>();

        List<String> topTwo = monthlyPoll.entrySet().stream()
                .sorted(Comparator.comparingInt((Map.Entry<String, TopicAnalysis> e) ->
                        e.getValue().getFrequency()).reversed())
                .limit(2)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        if (topTwo.size()==0){topTwo.add("We haven't been able to identify anything yet, please write more");}
        if (topTwo.size()==1){topTwo.add("");}
        if (monthlyPoll.containsKey("Pregnancy & Fertility")) { //Always mention pregnancy
            returnDoctor.add("You have mentioned your pregnancy, you should speak to your doctor about the next appropriate steps");
        } if (monthlyPoll.containsKey("Physical Health") && monthlyPoll.get("Physical Health").getAverageSentiment() < -0.3) {
            returnDoctor.add("You have discussed physical symptoms in the journal previously, you should speak to a doctor at your nearest convenience");
        } if (monthlyPoll.containsKey("Contraception") && monthlyPoll.get("Contraception").getAverageSentiment() < -0.3) {
            returnDoctor.add("You have mentioned that you are having troubles with your current contraception, you may want to speak to a doctor about alternatives");
        } if (monthlyPoll.containsKey("Sexual Function") && monthlyPoll.get("Sexual Function").getAverageSentiment() < -0.3) {
            returnDoctor.add("You have mentioned problems with your sexual experiences, if these persist you may want to consult a doctor");
        }if (monthlyPoll.containsKey("Medical Maintenance") && monthlyPoll.get("Medical Maintenance").getAverageSentiment() < -0.4) {
            returnDoctor.add("You have mentioned negative experiences with your healthcare, maybe consider asking for alternatives");
        }if (monthlyPoll.containsKey("Emotional Wellbeing") && monthlyPoll.get("Emotional Wellbeing").getAverageSentiment() < -0.4) {
            returnDoctor.add("While the doctor may not be able to help, you may want to talk to someone about your emotional wellbeing");
        }if (monthlyPoll.containsKey("Relationships") && monthlyPoll.get("Relationships").getAverageSentiment() < -0.4) {
            returnDoctor.add("While the doctor may not be able to help, you may want to talk to someone about your relationship");
        }if (monthlyPoll.containsKey("Body Image") && monthlyPoll.get("Body Image").getAverageSentiment() < -0.4) {
            returnDoctor.add("While the doctor may not be able to help, you may want to talk to someone about how you see yourself");
        }
        if (returnDoctor.size()==0){
            returnDoctor.add("You haven't mentioned any topics about your health negatively, be sure to stay on top things that come up");
        }if(returnDoctor.size()==1){returnDoctor.add("");}

        returnThemes.addAll(topTwo);
        List<List<String>> returnStr = new ArrayList<>();
        returnStr.add(returnThemes.subList(0, Math.min(2, returnThemes.size())));
        returnStr.add(returnDoctor);
        return returnStr;
    }
    private ObservableList<PieChart.Data> getTopicFrequencyPieData() {
        List<JournalEntry> allEntries = app.getPreviousJournals();
        List<JournalEntry> lastTen = allEntries.subList(Math.max(0, allEntries.size() - 10), allEntries.size());

        Map<String, Integer> frequencyMap = new HashMap<>();
        if (app.getCurrentUser() == null) {
            return FXCollections.observableArrayList();
        }
        for (JournalEntry entry : lastTen) {
            try {
                Map<String, TopicAnalysis> analysis = entry.getAnalysisMap(app.getSecretKey());
                if (analysis == null) continue;
                for (Map.Entry<String, TopicAnalysis> e : analysis.entrySet()) {
                    frequencyMap.merge(e.getKey(), e.getValue().getFrequency(), Integer::sum);
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        for (Map.Entry<String, Integer> e : frequencyMap.entrySet()) {
            if (e.getValue() > 0) {
                pieData.add(new PieChart.Data(e.getKey(), e.getValue()));
            }
        }
        return pieData;
    }
}