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
            
            double positiveProb = result.get("Positive").getProbability();
            double negativeProb = result.get("Negative").getProbability();

            double normalisedScore = positiveProb - negativeProb;
            //System.out.println("Raw Sentiment Score: " + normalisedScore);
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
        switch (topic) {
            case "General":
                return handleGeneralContext(currentScore, lower);

            case "Medical Maintenance":
            case "Physical Health":
                return handleMedicalContext(currentScore, lower);

            case "Contraception":
                if (containsAny(lower, "forgot", "missed", "broke", "slip", "late", "fail")) {
                    // Force negative regardless of tone ("I missed my pill" is bad even if said calmly)
                    return Math.min(currentScore, -0.6);
                }


            case "Pregnancy & Fertility":
                return handlePregnancyContext(currentScore, lower);

            case "Body Image":
                if (currentScore < -0.5) return currentScore * 0.8;
                break;
        }

        return currentScore;

    }

    private double handleMedicalContext(double currentScore, String lower) {
        boolean isMedicalPositive = lower.contains("positive")
                && !lower.contains("body positive")
                && !lower.contains("feeling")
                && !lower.contains("staying")
                && !lower.contains("keeping");

        if (isMedicalPositive) {
            return -0.8; // Infection confirmed
        }

        boolean isMedicalNegative = (lower.contains("negative") || lower.contains("clear"))
                && !lower.contains("feeling")
                && !lower.contains("thought")
                && !lower.contains("mindset");

        if (isMedicalNegative) {
            return 0.9; // Infection cleared or relief
        }

        // Routine procedures are positive
        boolean isProcedure = containsAny(lower, "appointment", "clinic", "doctor", "check up", "screen", "test", "result");
        boolean hasPainOrFear = containsAny(lower, "scared", "nervous", "terrified", "pain", "hurt", "worried", "stinging");

        if (isProcedure && !hasPainOrFear && Math.abs(currentScore) < 0.3) {
            return 0.1;
        }

        return currentScore;
    }

    private double handlePregnancyContext(double currentScore, String lower) {
        boolean hasResultKeywords = containsAny(lower, "result", "test", "came back", "lines");
        boolean isShortResult = lower.length() < 25 && (lower.contains("negative") || lower.contains("positive"));

        boolean isResult = hasResultKeywords || isShortResult;

        if (isResult) {
            // "It was negative" -> Positive Sentiment (Relief)
            if (lower.contains("negative") || lower.contains("one line") || lower.contains("not pregnant")) {
                // If they were "trying", this is bad. But usually "negative" is good in a scare context.
                // We default to relief unless we see "sad", "trying", "hoped".
                if (containsAny(lower, "sad", "upset", "crying", "hoped", "trying")) {
                    return -0.8;
                }
                return 0.9; // Relief
            }

            // "It was positive" -> Depends on context keywords
            if (lower.contains("positive") || lower.contains("two lines") || lower.contains("pregnant")) {
                if (containsAny(lower, "scared", "worried", "fuck", "shit", "panic", "unwanted", "cry")) {
                    return -0.9; // Unwanted pregnancy
                }
                if (containsAny(lower, "excited", "happy", "finally", "yay", "hope", "yippee")) {
                    return 0.9; // Wanted pregnancy
                }
                return -0.1;
            }
        }

        // Fear of pregnancy is negative
        if (containsAny(lower, "scared", "worried", "terrified") && lower.contains("pregnant")) {
            return -0.7;
        }

        return currentScore;
    }

    private double handleGeneralContext(double currentScore, String lower) {
        String[] mundaneNegatives = {
                "boring", "dull", "slow", "nothing", "tired", "sleepy",
                "exhausted", "busy", "long day", "normal", "fine", "okay", "meh"
        };

        // If the sentence is "boring"
        if (containsAny(lower, mundaneNegatives)) {
            // Check if there are NO high-alarm words present
            if (!containsAny(lower, "pain", "hurt", "sad", "cry", "angry", "hate", "terrible", "awful")) {
                return currentScore * 0.2;
            }
        }

        return currentScore * 0.5;
    }

    private boolean containsAny(String text, String... keywords) {
        for (String keyword : keywords) {
            if (text.contains(keyword)) return true;
        }
        return false;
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
