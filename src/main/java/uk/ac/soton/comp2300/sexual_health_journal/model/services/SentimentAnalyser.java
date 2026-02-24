package uk.ac.soton.comp2300.sexual_health_journal.model.services;

import ai.djl.inference.Predictor;
import ai.djl.modality.Classifications;
import ai.djl.repository.zoo.Criteria;
import ai.djl.repository.zoo.ZooModel;
import ai.djl.training.util.ProgressBar;

public class SentimentAnalyser implements AutoCloseable {
    private final ZooModel<String, Classifications> model;
    private final ThreadLocal<Predictor<String, Classifications>> predictorThreadLocal;
    private static final String MODEL_URL = "djl://ai.djl.huggingface.pytorch/cardiffnlp/twitter-roberta-base-sentiment-latest";

    public SentimentAnalyser() {
        try {
            Criteria<String, Classifications> criteria = Criteria.builder()
                    .setTypes(String.class, Classifications.class)
                    .optModelUrls(MODEL_URL)
                    .optEngine("PyTorch")
                    .optProgress(new ProgressBar())
                    .build();

            model = criteria.loadModel();
            predictorThreadLocal = ThreadLocal.withInitial(model::newPredictor);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load sentiment model", e);
        }
    }

    // TODO: improve sentiment range? - very negative sentiment could mean urgent
    public double getSentimentScore(String sentence, String topic) {
        try {
            Predictor<String, Classifications> predictor = predictorThreadLocal.get();
            Classifications result = predictor.predict(sentence);

            System.out.println("Model Labels: " + result.getClassNames());
            double positiveProb = 0.0;
            double negativeProb = 0.0;
            positiveProb = result.get("Positive").getProbability();
            negativeProb = result.get("Negative").getProbability();

            double normalisedScore = positiveProb - negativeProb;
            System.out.println("Sentiment: " + normalisedScore + " " + sentence);
            // Apply context to sentiment score based on medical topics
            return applyContext(normalisedScore, sentence, topic);

        } catch (Exception e) {
            System.err.println("Sentiment analysis failure: " + e.getMessage());
            return 0.0;
        }
    }

    // Sentiment fallbacks - will need tweaks
    private double applyContext(double currentScore, String text, String topic) {
        String lower = text.toLowerCase().trim();

        if (topic.equals("Medical Maintenance") || topic.equals("Physical Health")) {
            boolean isProcedure = lower.contains("test") || lower.contains("check") ||
                    lower.contains("appointment") || lower.contains("clinic") ||
                    lower.contains("doctor") || lower.contains("screen");

            // Detects actual explicit emotion that we should respect
            boolean hasEmotion = lower.contains("scared") || lower.contains("nervous") ||
                    lower.contains("terrified") || lower.contains("pain") ||
                    lower.contains("hurt") || lower.contains("worried");

            // If it's just a procedure with no explicit fear/pain, force it to be Neutral/Proactive
            if (isProcedure && !hasEmotion) {
                return 0.1;
            }

            boolean containsResultPhrase = lower.contains("result") || lower.contains("test") || lower.contains("it was");
            if (lower.contains("negative") && containsResultPhrase) {
                return 0.9;
            }
            if (lower.contains("positive") && containsResultPhrase) {
                return -0.9;
            }
        }

        if (topic.equals("Contraception")) {
            if (lower.contains("forgot") || lower.contains("missed") || lower.contains("broke") || lower.contains("slip")) {
                return -0.9;
            }

        }

        if (topic.equals("Pregnancy & Fertility")) {
            if (lower.contains("positive") && (lower.contains("test") || lower.contains("it was"))) {
                return currentScore * 1.5;
            }

            if (lower.contains("scared") || lower.contains("worried") || lower.contains("terrified")) {
                return -0.8;
            }

            if (lower.contains("hope") || lower.contains("trying") || lower.contains("excited")) {
                return 0.8;
            }
        }

        return currentScore;
    }

    @Override
    public void close() {
        Predictor<String, Classifications> predictor = predictorThreadLocal.get();
        if (predictor != null) {
            predictor.close();
            predictorThreadLocal.remove();
        }
        if (model != null) {
            model.close();
        }
    }
}
