package uk.ac.soton.comp2300.sexual_health_journal.model.services;

import dev.langchain4j.data.document.DefaultDocument;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.JournalEntry;

import dev.langchain4j.store.embedding.*;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import dev.langchain4j.data.document.splitter.DocumentSplitters;

import javax.crypto.SecretKey;
import java.text.BreakIterator;
import java.util.*;
import java.util.stream.Collectors;

public class JournalProcessor {
 
    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore<TextSegment> embeddingStore;
    // Separate sentiment analyser!
    private SentimentAnalyser sentimentAnalyser;
    // Important threshold similarity
    private static final double THRESHOLD = 0.69;
    private static final double MULTI_TOPIC_THRESHOLD = 0.8;
    private static final int CONTEXT_SIZE = 1;
    private static final double CONTEXT_BIAS = 0.05;

    private static final int MAX_CHARS_IN_SENTENCE = 400;

    // Constructor used in the application
    public JournalProcessor() {
        this(new AllMiniLmL6V2EmbeddingModel(), new InMemoryEmbeddingStore<>());
        seedTopics();
        this.sentimentAnalyser = new SentimentAnalyser();
    }

    // Custom constructor, mainly for testing non-model methods
    public JournalProcessor(EmbeddingModel embeddingModel, EmbeddingStore<TextSegment> embeddingStore) {
        System.out.println("Initialising and loading journal processor...");
        this.embeddingModel = embeddingModel;
        this.embeddingStore = embeddingStore;
    }

    // Seed topics from enum in embedding model
    private void seedTopics() {
        for (JournalTopic topic : JournalTopic.values()) {
            for (String phrase : topic.getTopicPhrases()) {
                addTopic(topic, phrase);
            }
        }
    }

    // Adds a topic and phrase to the embedding model
    private void addTopic(JournalTopic topic, String phrase) {
        Embedding embedding = embeddingModel.embed(phrase).content();

        TextSegment segment = TextSegment.from(phrase, dev.langchain4j.data.document.Metadata.from("topic", topic.getTopicName()));
        embeddingStore.add(embedding, segment);
    }

    // Record to store a classification result - used to check confidence
    public record ClassifyResult(String topic, double score) {
        public boolean confident() {
            return score >= THRESHOLD;
        }
    }

    // Classifies a sentence to a topic - simplest version used for initial tests
    public String classify(String sentence) {
        if (sentence == null || sentence.isEmpty()) return "General";

        Embedding sentenceVector = embeddingModel.embed(sentence).content();
        EmbeddingSearchRequest request = EmbeddingSearchRequest.builder()
                .queryEmbedding(sentenceVector)
                .maxResults(1)
                .minScore(THRESHOLD)
                .build();

        EmbeddingSearchResult<TextSegment> result = embeddingStore.search(request);
        List<EmbeddingMatch<TextSegment>> matches = result.matches();

        if (matches.isEmpty()) {
            return "General";
        }
        return matches.getFirst().embedded().metadata().getString("topic");
    }

    // Detailed classify method to allow for use of a context window
    public ClassifyResult classifyDetailed (String sentence) {
        if (sentence == null || sentence.isEmpty()) return new ClassifyResult("General", 0.0);

        Embedding sentenceVector = embeddingModel.embed(sentence).content();

        EmbeddingSearchRequest request = EmbeddingSearchRequest.builder()
                .queryEmbedding(sentenceVector)
                .maxResults(1)
                .build();

        EmbeddingSearchResult<TextSegment> result = embeddingStore.search(request);
        List<EmbeddingMatch<TextSegment>> matches = result.matches();

        if (matches.isEmpty()) {return new ClassifyResult("General", 0.0);}
        EmbeddingMatch<TextSegment> match = matches.getFirst();
        return new ClassifyResult(match.embedded().metadata().getString("topic"), match.score());
    }

    // Fetches top three topics instead of just one - useful for sentences with multiple topics within them
    public List<ClassifyResult> classifyMultiple (String sentence) {
        if (sentence == null || sentence.isEmpty()) return List.of(new ClassifyResult("General", 0.0));
        Embedding sentenceVector = embeddingModel.embed(sentence).content();

        EmbeddingSearchRequest request = EmbeddingSearchRequest.builder()
                .queryEmbedding(sentenceVector)
                .maxResults(3)
                .minScore(THRESHOLD) // Filter out noise immediately
                .build();

        EmbeddingSearchResult<TextSegment> result = embeddingStore.search(request);
        List<EmbeddingMatch<TextSegment>> matches = result.matches();

        if (matches.isEmpty()) {
            return List.of(new ClassifyResult("General", 0.0));
        }

        // Convert all valid matches to classification records
        return matches.stream()
                .map(match -> new ClassifyResult(match.embedded().metadata().getString("topic"), match.score()))
                .collect(Collectors.toList());
    }

    // Splits string content into sentences used for processing
    public List<String> makeSentences(String content) {
        List<String> sentences = new ArrayList<>();
        if (content == null || content.isEmpty()) return sentences;

        // Line breaks become sentences and removes excess whitespace
        String cleanContent = content
                .replaceAll("[\r\n]+", ". ")
                .replaceAll("\\s+", " ")
                .trim();

        BreakIterator iter = BreakIterator.getSentenceInstance(Locale.UK);
        iter.setText(cleanContent);

        int start = iter.first();
        for (int end = iter.next(); end != BreakIterator.DONE; start = end, end = iter.next()) {
            String sentence = cleanContent.substring(start, end).trim();
            if (sentence.length() > 5 && !sentence.matches("^[\\p{Punct}\\s]+$")) {
                sentences.add(sentence);
            }
        }
        return sentences.stream()
                .flatMap(s -> splitIfLarge(s).stream())
                .collect(Collectors.toList());
    }

    // Splits large sentences in most apt way possible (ML model can only accept strings up to a certain length)
    private List<String> splitIfLarge(String sentence) {
        if (sentence.length() <= MAX_CHARS_IN_SENTENCE) {
            return List.of(sentence);
        }
        var splitter = DocumentSplitters.recursive(MAX_CHARS_IN_SENTENCE,0);

        return splitter.split(new DefaultDocument(sentence))
                .stream()
                .map(TextSegment::text)
                .collect(Collectors.toList());
    }

    // Finds sentences first and then splits based on common conjunctions
    public List<String> makeClauses(String content) {
        List<String> sentences = makeSentences(content);
        List<String> clauses = new ArrayList<>();

        for (String sentence : sentences) {
            String[] parts = sentence.split("(?<=[a-z0-9])[,;]?\\s+(?i)(and|but|however|although)\\s+");

            for (String part : parts) {
                String clean = part.trim();
                // Filter out tiny fragments that might result from over-splitting
                if (clean.split("\\s+").length >= 2) {
                    clauses.add(clean);
                }
            }
        }
        return clauses;
    }

    // (Deprecated) Processes content by creating a topic and analysis object mapping
    public Map<String, TopicAnalysis> processContent(String content) {
        List<String> sentences = makeSentences(content);
        Map<String, TopicAnalysis> analysisMap = new HashMap<>();

        for (String sentence : sentences) {
            System.out.println("--- Sentence: " + sentence);
            String topic = classify(sentence);
            double score = sentimentAnalyser.getSentimentScore(sentence, topic);
            System.out.println("Contextualised Sentiment Score: " + score);
            analysisMap.putIfAbsent(topic, new TopicAnalysis());
            analysisMap.get(topic).update(score);
        }
        return analysisMap;
    }

    // Processes content (uses more sophisticated methods) by creating a topic and analysis object mapping
    public Map<String, TopicAnalysis> processContentDetailed(String content) {
        List<String> clauses = makeClauses(content);
        Map<String, TopicAnalysis> analysisMap = new HashMap<>();
        double multiTopicMargin = 0.08;
        String previousTopic = "General";

        for (int i = 0; i < clauses.size(); i++) {
            String currClause = clauses.get(i);
            ClassifyResult initialResult = classifyDetailed(currClause);
            List<ClassifyResult> soloResults = classifyMultiple(currClause);

            String contextWindow = buildContextWindow(clauses, i);
            ClassifyResult contextResult = classifyDetailed(contextWindow);

            String resolvedPrimaryTopic = determineBestTopic(initialResult, contextResult, currClause);

            int wordCount = currClause.split("\\s+").length;
            boolean topicSwitched = !resolvedPrimaryTopic.equals(previousTopic) && !previousTopic.equals("General");

            if (wordCount < 5 && topicSwitched) {
                // Check if the solo classification actually supports this new topic.
                // If the solo score for the new topic is weak/non-existent, it's just 'Context Drift'.
                String finalResolvedPrimaryTopic = resolvedPrimaryTopic;
                boolean soloJustifiesSwitch = soloResults.stream()
                        .anyMatch(r -> r.topic().equals(finalResolvedPrimaryTopic) && r.confident());

                if (!soloJustifiesSwitch) {
                    System.out.println("  [INERTIA] Reverting drift from " + resolvedPrimaryTopic + " back to " + previousTopic);
                    resolvedPrimaryTopic = previousTopic;
                }
            }

            double primaryScore = initialResult.topic().equals(resolvedPrimaryTopic) ? initialResult.score() : contextResult.score();
            System.out.println("\n--- DEBUG: Processing Clause ---");
            System.out.println("Clause: " + currClause);
            System.out.printf("Primary Winner: %s (Score: %.4f)%n", resolvedPrimaryTopic, primaryScore);

            Set<String> finalTopics = new HashSet<>();
            // Always add the resolved primary topic
            finalTopics.add(resolvedPrimaryTopic);
            JournalTopic primaryEnum = JournalTopic.fromString(resolvedPrimaryTopic);

            for (ClassifyResult secondary : soloResults) {
                // Skip the winner
                if (secondary.topic().equals(resolvedPrimaryTopic)) continue;
                if (primaryEnum != null) {
                    boolean isCompatible = primaryEnum.isCompatibleWith(secondary.topic());

                    // Exception: If the model is very confident (> 0.85), we allow the clash.
                    if (!isCompatible && secondary.score() < 0.85) {
                        System.out.printf("  [SUPPRESSED] %s (Incompatible with %s)%n",
                                secondary.topic(), resolvedPrimaryTopic);
                        continue;
                    }
                }

                // Only add if it is "close enough" to the primary score.
                double marginDiff = primaryScore - secondary.score();

                // DEBUG: Print why we are accepting/rejecting
                if (marginDiff < multiTopicMargin) {
                    System.out.printf("  [ACCEPTED] Secondary: %s (Score: %.4f) | Within margin (Diff: %.4f)%n",
                            secondary.topic(), secondary.score(), marginDiff);
                    finalTopics.add(secondary.topic());
                } else {
                    System.out.printf("  [REJECTED] Secondary: %s (Score: %.4f) | Too weak (Diff: %.4f > Margin %.2f)%n",
                            secondary.topic(), secondary.score(), marginDiff, multiTopicMargin);
                }
            }

            if (resolvedPrimaryTopic.equals("Emotional Wellbeing")
                    && !previousTopic.equals("General")
                    && !previousTopic.equals("Emotional Wellbeing")) {

                if (wordCount <= 4) {
                    System.out.println("  [LINKING] Attributing emotional reaction to previous context: " + previousTopic);
                    finalTopics.add(previousTopic);
                }
            }

            for (String topic : finalTopics) {
                double sentimentScore = sentimentAnalyser.getSentimentScore(currClause, topic);
                analysisMap.putIfAbsent(topic, new TopicAnalysis());
                analysisMap.get(topic).update(sentimentScore);

                System.out.printf("  -> Finalized: %s (Sentiment: %.2f)%n", topic, sentimentScore);
            }
            previousTopic = resolvedPrimaryTopic;
        }
        return analysisMap;
    }

    // Helps determine best topic by comparing the sentence with or without extra context
    private String determineBestTopic(ClassifyResult solo, ClassifyResult context, String sentence) {
        double minSoloThreshold = 0.35;
        double disagreementThreshold = 0.5;
        int significantLength = 5; // Length in words

        if (solo.score() > 0.8) {
            return solo.topic();
        }
        int wordCount = sentence.split("\\s+").length;

        // Use context for very short sentences
        if (wordCount < significantLength) {
            if (context.confident()) {
                return context.topic();
            }
            // If context failed, only use solo if it is also confident
            if (solo.confident()) {
                return solo.topic();
            }
            // If neither is confident, it's just vague noise
            return "General";
        }

        // Ignores sentences very likely to be completely irrelevant
        if (solo.score() < minSoloThreshold) {
            return "General";
        }

        boolean topicMatch = solo.topic().equals(context.topic());
        // If the solo topic is different from the context window, and the solo score is not irrelevant.
        if (!topicMatch && solo.score() > disagreementThreshold) {
            if (solo.confident()) {
                return solo.topic();
            }
            if (context.confident()) {
                return context.topic();
            }
            return "General";
        }

        // Single sentence and context window is consistent
        if (topicMatch) {
            return solo.score() >= THRESHOLD ? solo.topic() : "General";
        }

        // Trust the single sentence only if it beats the context window
        if (solo.score() > (context.score() + CONTEXT_BIAS)) {
            return solo.confident() ? solo.topic() : "General";
        } else {
            return context.confident() ? context.topic() : "General";
        }
    }

    // Creates the context window needed for contextual analysis
    private String buildContextWindow(List<String> sentences, int currIndex) {
        StringBuilder window = new StringBuilder();
        int start = Math.max(0, currIndex - CONTEXT_SIZE);

        for (int i = start; i <= currIndex; i++) {
            window.append(sentences.get(i)).append(" ");
        }
        return window.toString().trim();
    }

    // Takes and updates a journal entry object based on the processing of its string content
    public void processJournalEntry(JournalEntry journalEntry, SecretKey secretKey) throws Exception {
        byte[] encryptedContent = journalEntry.getencContents();

        String content = Encryption.decrypt(secretKey, encryptedContent);

        // Returns in the (impossible) case of no content in entry
        if (content.isEmpty()) {
            return;
        }

        Map<String, TopicAnalysis> analysisMap = processContentDetailed(content);

        // Modifies journal entry object based on journal processing
        journalEntry.setAnalysisMap(analysisMap, secretKey);

    }

    // Basic test output - see JournalProcessorTest.java for thorough testing.
    public static void main(String[] args) {
        try {
            JournalProcessor processor = new JournalProcessor();

            String complexEntry = "I am so worried that I might be pregnant because my period is late. " +
                    "I missed my pill last week and now I am panicking. " +
                    "On top of that, I feel really ugly and bloated today. " +
                    "I just want to hide in bed.";

            //System.out.println("About to process:");
            //System.out.println(processor.processContentDetailed("It hurt when we had sex, so I got angry at him."));
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error during testing");
        }
    }
}
