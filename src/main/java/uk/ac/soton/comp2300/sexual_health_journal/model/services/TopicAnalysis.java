package uk.ac.soton.comp2300.sexual_health_journal.model.services;

public class TopicAnalysis {
    private int frequency = 0;
    private double totalSentiment = 0.0;

    public void update(double sentimentScore) {
        this.frequency += 1;
        this.totalSentiment += sentimentScore;
    }

    public int getFrequency() {
        return frequency;
    }

    public double getAverageSentiment() {
        if (frequency == 0) {return 0;} else return totalSentiment / frequency;
    }

    @Override
    public String toString() {
        return String.format("{count=%d, sentiment=%.2f}", frequency, getAverageSentiment());
    }
}
