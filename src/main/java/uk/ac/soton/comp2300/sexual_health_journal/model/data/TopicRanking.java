package uk.ac.soton.comp2300.sexual_health_journal.model.data;

import java.util.ArrayList;
import java.util.List;

public class TopicRanking {

    private List<String> rankedTopics;
    private List<String> excludedTopics;

    public TopicRanking() {
        this.rankedTopics = new ArrayList<>();
        this.excludedTopics = new ArrayList<>();
    }

    // Stores manual topic rankings or exclusions
    public TopicRanking(List<String> rankedTopics, List<String> excludedTopics) {
        this.rankedTopics = rankedTopics != null ? rankedTopics : new ArrayList<>();
        this.excludedTopics = excludedTopics != null ? excludedTopics : new ArrayList<>();
    }

    public List<String> getRankedTopics() {
        return rankedTopics;
    }

    public void setRankedTopics(List<String> rankedTopics) {
        this.rankedTopics = rankedTopics;
    }

    public List<String> getExcludedTopics() {
        return excludedTopics;
    }

    public void setExcludedTopics(List<String> excludedTopics) {
        this.excludedTopics = excludedTopics;
    }

    @Override
    public String toString() {
        return "TopicRanking{" +
                "rankedTopics=" + rankedTopics +
                ", excludedTopics=" + excludedTopics +
                '}';
    }
}
