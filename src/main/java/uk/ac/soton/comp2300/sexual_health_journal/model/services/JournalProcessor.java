package uk.ac.soton.comp2300.sexual_health_journal.model.services;

import uk.ac.soton.comp2300.sexual_health_journal.model.data.JournalEntry;

import dev.langchain4j.store.embedding.*;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;

import javax.crypto.SecretKey;
import java.text.BreakIterator;
import java.util.*;

public class JournalProcessor {

    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore<TextSegment> embeddingStore;
    private static final double THRESHOLD = 0.7;

    // Constructor used in the application
    public JournalProcessor() {
        this(new AllMiniLmL6V2EmbeddingModel(), new InMemoryEmbeddingStore<>());
        seedTopics();
    }

    // Custom constructor, mainly for testing non-model methods
    public JournalProcessor(EmbeddingModel embeddingModel, EmbeddingStore<TextSegment> embeddingStore) {
        this.embeddingModel = embeddingModel;
        this.embeddingStore = embeddingStore;
    }

    // Seed topics from enum in embedding model
    private void seedTopics() {
        for (JournalTopic topic : JournalTopic.values()) {
            addTopic(topic);
        }
    }

    // Adds an individual topic to the embedding model
    private void addTopic(JournalTopic topic) {
        TextSegment segment = TextSegment.from(topic.getTopicPhrase(), dev.langchain4j.data.document.Metadata.from("topic", topic.getTopicName()));
        Embedding embedding = embeddingModel.embed(topic.getTopicPhrase()).content();
        embeddingStore.add(embedding, segment);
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

    // Splits string content into sentences used for processing
    public List<String> makeSentences(String content) {
        List<String> sentences = new ArrayList<>();
        if (content == null || content.isEmpty()) return sentences;

        BreakIterator iter = BreakIterator.getSentenceInstance(Locale.UK);
        iter.setText(content);

        int start = iter.first();
        for (int end = iter.next(); end != BreakIterator.DONE; start = end, end = iter.next()) {
            String sentence = content.substring(start, end).trim();
            if (!sentence.isEmpty()) {
                sentences.add(sentence);
            }
        }
        return sentences;
    }

    // Processes content by creating a topic - frequency mapping
    public Map<String, Integer> processContent(String content) {
        List<String> sentences = makeSentences(content);
        Map<String, Integer> topicFrequencies = new HashMap<>();

        if (sentences.isEmpty()) {
            return topicFrequencies;
        }

        for (String sentence : sentences) {
            String topic = classify(sentence);

            if (!topic.equals("General")) {
                topicFrequencies.put(topic, topicFrequencies.getOrDefault(topic, 0) + 1);
            }
        }
        return topicFrequencies;
    }

    // Takes and updates a journal entry object based on the processing of its string content
    public void processJournalEntry(JournalEntry journalEntry, SecretKey secretKey) throws Exception {
        byte[] encryptedContent = journalEntry.getencContents();

        String content = Encryption.decrypt(secretKey, encryptedContent);

        if (content.isEmpty()) {
            // journalEntry.setTopic("General");
            return;
        }

        Map<String, Integer> topicFrequencies = processContent(content);
        String mainTopic;
        if (topicFrequencies.isEmpty()) {
            mainTopic = "General";
        } else {
            mainTopic = topicFrequencies.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse("General");
        }

        // Use setters to modify journal entry object based on journal processing!
        System.out.println("Entry classified as: " + mainTopic);
        // journalEntry.setTopic(mainTopic);
        // journalEntry.setTopicFrequencies(topicFrequencies);
    }

    public static void main(String[] args) {
        try {
            JournalProcessor processor = new JournalProcessor();
            String testString = "I took my pill last night.";
            String classification = processor.classify(testString);
            System.out.println(classification);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error during testing");
        }
    }
}
