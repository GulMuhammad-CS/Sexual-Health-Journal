package uk.ac.soton.comp2300.sexual_health_journal.model.services;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class TopicAnalysis {
    private int frequency = 0;

    private int sentimentCount = 0;
    private double totalSentiment = 0.0;

    private double minSentiment = 1.0;
    private double maxSentiment = -1.0;
    private static final double NOISE_THRESHOLD = 0.05;
    private static final double HIGH_NEG_THRESHOLD = -0.75;
    private static final double HIGH_POS_THRESHOLD = 0.8;

    //constructor for JSON deserialization
    public TopicAnalysis() {}

    //updating the values for topic analysis
    public void update(double sentimentScore) {
        this.frequency += 1;
        if (sentimentScore < minSentiment) {
            this.minSentiment = sentimentScore;
        }

        if (sentimentScore > maxSentiment) {
            this.maxSentiment = sentimentScore;
        }
        // Only update sentiment if it's more significant than noise threshold
        if (Math.abs(sentimentScore) > NOISE_THRESHOLD) {
            this.totalSentiment += sentimentScore;
            this.sentimentCount += 1;
        }
    }

    public int getFrequency() {
        return frequency;
    }

    public void setFrequency(int frequency) {
        this.frequency = frequency;
    }

    public int getSentimentCount() {
        return sentimentCount;
    }

    public void setSentimentCount(int sentimentCount) {
        this.sentimentCount = sentimentCount;
    }

    public double getTotalSentiment() {
        return totalSentiment;
    }

    public void setTotalSentiment(double totalSentiment) {
        this.totalSentiment = totalSentiment;
    }

    public double getMinSentiment() {
        return minSentiment;
    }

    public void setMinSentiment(double minSentiment) {
        this.minSentiment = minSentiment;
    }

    public double getMaxSentiment() {
        return maxSentiment;
    }

    public void setMaxSentiment(double maxSentiment) {
        this.maxSentiment = maxSentiment;
    }

    // keeping the calculated getter for the UI
    @JsonIgnore
    public double getAverageSentiment() {
        if (sentimentCount == 0) return 0.0;

        double stdAverage = totalSentiment / sentimentCount;

        // Weights high negative sentiment greater in average
        if (minSentiment <= HIGH_NEG_THRESHOLD) {
            if (maxSentiment >= HIGH_POS_THRESHOLD) {
                return stdAverage;
            }
            return (stdAverage + minSentiment) / 2.0;
        }

        // Weights high positive sentiment greater if no extreme negatives.
        if (maxSentiment >= HIGH_POS_THRESHOLD) {
            // Bias towards the peak positive
            return (stdAverage + maxSentiment) / 2.0;
        }

        return stdAverage;
    }

    @JsonIgnore
    public double getPeakSeverity() {
        return minSentiment;
    }

    @Override
    public String toString() {
        return String.format("{count=%d, sentiment=%.2f, severity=%.2f}}", frequency, getAverageSentiment(), minSentiment);
    }
}
