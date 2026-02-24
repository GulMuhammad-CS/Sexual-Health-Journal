package uk.ac.soton.comp2300.sexual_health_journal.model.data;

import uk.ac.soton.comp2300.sexual_health_journal.model.services.DigestGenerator;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.TopicAnalysis;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class Digest {
    private final Map<String, TopicAnalysis> monthlyAnalysis;
    private final List<String> messages;

    // Used by DigestGenerator only
    public Digest(Map<String, TopicAnalysis> monthlyAnalysis, List<String> messages) {
        this.monthlyAnalysis = Collections.unmodifiableMap(monthlyAnalysis);
        this.messages = Collections.unmodifiableList(messages);
    }

    public Map<String, TopicAnalysis> getMonthlyAnalysis() { return monthlyAnalysis; }
    public List<String> getMessages() { return messages; }
}