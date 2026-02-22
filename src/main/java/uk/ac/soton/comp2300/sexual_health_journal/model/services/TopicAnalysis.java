package uk.ac.soton.comp2300.sexual_health_journal.model.services;

public class TopicAnalysis {
    private int frequency = 0;

    private int sentimentCount = 0;
    private double totalSentiment = 0.0;
    private static final double NOISE_THRESHOLD = 0.05;

    //constructor for JSON deserialization
    public TopicAnalysis() {}

    //updating the values for topic analysis
    public void update(double sentimentScore) {
        this.frequency += 1;
        // Only update sentiment if it's more significant than noise threshold
        if (Math.abs(sentimentScore) > NOISE_THRESHOLD) {
            this.totalSentiment += sentimentScore;
            this.sentimentCount += 1;
        }
    }

    public int getFrequency() {
        return frequency;
    }

    //keeping the calculated getter for the UI
    @com.fasterxml.jackson.annotation.JsonIgnore
    public double getAverageSentiment() {
        return sentimentCount==0 ? 0.0 : totalSentiment/sentimentCount;
    }

    @Override
    public String toString() {
        return String.format("{count=%d, sentiment=%.2f}", frequency, getAverageSentiment());
    }
}
