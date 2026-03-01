package uk.ac.soton.comp2300.sexual_health_journal.model.data;

import uk.ac.soton.comp2300.sexual_health_journal.App;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.DigestGenerator;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.TopicAnalysis;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class Digest {
    private final Map<String, TopicAnalysis> monthlyAnalysis;
    private final List<String> messages;
    private App app;
    public Digest(Map<String, TopicAnalysis> monthlyAnalysis, List<String> messages, App app) {
        this.monthlyAnalysis = monthlyAnalysis;
        this.messages = messages;
        this.app = app;
    }
    public Map<String, TopicAnalysis> getMonthlyAnalysis() {
        System.out.println(this.monthlyAnalysis);
        return this.monthlyAnalysis;
    }
    public List<String> getMessages() { return messages; }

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
    }
}