package uk.ac.soton.comp2300.sexual_health_journal.model.data;

import javafx.collections.ObservableList;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import uk.ac.soton.comp2300.sexual_health_journal.App;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.DigestGenerator;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.TopicAnalysis;

import javax.crypto.SecretKey;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Digest {
    private final Map<String, TopicAnalysis> monthlyAnalysis;
    private final List<List<String>> messages;
    private XYChart.Series<String,Number> moodPairs;
    private ObservableList<PieChart.Data> pieData;
    private App app;
    public Digest(Map<String, TopicAnalysis> monthlyAnalysis, List<List<String>> messages, XYChart.Series<String,Number> mp, ObservableList<PieChart.Data> pieData, App app) {
        this.monthlyAnalysis = monthlyAnalysis;
        this.messages = messages;
        this.app = app;
        this.moodPairs = mp;
        this.pieData=pieData;
    }
    public Map<String, TopicAnalysis> getMonthlyAnalysis() {
        System.out.println(this.monthlyAnalysis);
        return this.monthlyAnalysis;
    }
    public List<List<String>> getMessages() { return messages; }
    public String getMostFrequent() {
        Map.Entry<String, TopicAnalysis> most = null;
        for (Map.Entry<String, TopicAnalysis> entry : monthlyAnalysis.entrySet()) {
            if (entry.getValue().getFrequency() > 0) {
                if (most == null || entry.getValue().getFrequency() > most.getValue().getFrequency()) {
                    most = entry;
                }
            }
        }
        return most != null ? most.getKey() : null;
    }

    public String getMostNegative() {
        Map.Entry<String, TopicAnalysis> mostNegative = null;
        for (Map.Entry<String, TopicAnalysis> entry : monthlyAnalysis.entrySet()) {
            if (entry.getValue().getFrequency() > 0) {
                if (mostNegative == null || entry.getValue().getAverageSentiment() < mostNegative.getValue().getAverageSentiment()) {
                    mostNegative = entry;
                }
            }
        }
        return mostNegative != null ? mostNegative.getKey() : null;
    }

    public String getLongestTime(List<JournalEntry> entries, SecretKey key) {
        Map<String, LocalDate> firstSeen = new HashMap<>();
        for (JournalEntry entry : entries) {
            LocalDate date = LocalDate.parse(entry.getDate());
            Map<String, TopicAnalysis> analysis = entry.getAnalysisMap(key);
            if (analysis == null) continue;
            for (String topic : analysis.keySet()) {
                firstSeen.merge(topic, date, (existing, incoming) -> incoming.isBefore(existing) ? incoming : existing);
            }
        }
        return firstSeen.entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }
    public String getLeastFrequent() {
        Map.Entry<String, TopicAnalysis> least = null;
        for (Map.Entry<String, TopicAnalysis> entry : monthlyAnalysis.entrySet()) {
            if (entry.getValue().getFrequency() > 0) {
                if (least == null || entry.getValue().getFrequency() < least.getValue().getFrequency()) {
                    least = entry;
                }
            }
        }
        return least != null ? least.getKey() : null;
    } public XYChart.Series<String,Number> getMoodPairs(){
        return this.moodPairs;
    }public ObservableList<PieChart.Data> getPieData(){
        return this.pieData;
    }

}