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

    public record ClassifyResult(String topic, double score) {
        public boolean confident() {
            return score >= THRESHOLD;
        }
    }

    // Classifies a sentence to a topic
    public String classify(String sentence) {
        if (sentence == null || sentence.isEmpty()) return "General";

        Embedding sentenceVector = embeddingModel.embed(sentence).content();
        // Finds topic matches from sentence vector - currently max is one but could be more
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

    // New classify method to allow for context window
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

    private List<String> splitIfLarge(String sentence) {
        if (sentence.length() <= MAX_CHARS_IN_SENTENCE) {
            return List.of(sentence);
        }
        var splitter = DocumentSplitters.recursive(MAX_CHARS_IN_SENTENCE,0);

        return splitter.split(new DefaultDocument(sentence)) // Wrap string in Document
                .stream()
                .map(TextSegment::text)
                .collect(Collectors.toList());
    }

    // Processes content by creating a topic and analysis object mapping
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

    public Map<String, TopicAnalysis> processContentDetailed(String content) {
        List<String> sentences = makeSentences(content);
        Map<String, TopicAnalysis> analysisMap = new HashMap<>();

        for (int i = 0; i < sentences.size(); i++) {
            String currSentence = sentences.get(i);
            ClassifyResult sentenceResult = classifyDetailed(currSentence);

            String contextWindow = buildContextWindow(sentences, i);
            ClassifyResult contextResult = classifyDetailed(contextWindow);

            String topic = determineBestTopic(sentenceResult, contextResult, currSentence);

            double sentimentScore = sentimentAnalyser.getSentimentScore(currSentence, topic);
            analysisMap.putIfAbsent(topic, new TopicAnalysis());
            analysisMap.get(topic).update(sentimentScore);

            System.out.printf("Processed: [%s] -> Topic: %s (Solo: %.2f, Context: %.2f)%n",
                    currSentence, topic, sentenceResult.score(), contextResult.score());
        }
        return analysisMap;
    }

    private String determineBestTopic(ClassifyResult solo, ClassifyResult context, String sentence) {
        double minSoloThreshold = 0.35;
        double disagreementThreshold = 0.5;
        int significantLength = 5; // Length in words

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
            return solo.confident() ? solo.topic() : "General";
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

        // Unused main topic logic - feel free to use this in other areas if wanted!
        String mainTopic = analysisMap.entrySet().stream()
                .filter(entry -> !entry.getKey().equals("General"))
                .max(Comparator.comparingInt(entry -> entry.getValue().getFrequency()))
                .map(Map.Entry::getKey)
                .orElse("General");

        // Modifies journal entry object based on journal processing
        System.out.println("Entry classified as: " + mainTopic);
        journalEntry.setAnalysisMap(analysisMap, secretKey);

    }

    // Very basic initial test instance
    // TODO: Better testing and improving accuracy
    public static void main(String[] args) {
        try {
            JournalProcessor processor = new JournalProcessor();

            String complexEntry = "I am so worried that I might be pregnant because my period is late. " +
                    "I missed my pill last week and now I am panicking. " +
                    "On top of that, I feel really ugly and bloated today. " +
                    "I just want to hide in bed.";

            System.out.println("About to process:");
            //System.out.println(processor.processContentDetailed(complexEntry));

            String testEntry = "We decided to have sex last night. It really hurt. I don't know why.";
            String entry = "My period is late and I am panicking. My boss is being really annoying today.";

            System.out.println("Processing: " + complexEntry);
            Map<String, TopicAnalysis> result = processor.processContentDetailed("I woke up early this morning and made some coffee. Then I took the bus into town to buy some groceries for the week. The shops were quite busy and it was raining, which was a bit boring. I came home, cooked pasta for dinner, and watched a movie on TV. It was a normal day.");
            System.out.println("Result: " + result);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error during testing");
        }
    }
}
