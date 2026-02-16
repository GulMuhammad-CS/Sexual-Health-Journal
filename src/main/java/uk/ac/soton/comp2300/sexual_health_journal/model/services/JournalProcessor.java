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
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class JournalProcessor {

    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore<TextSegment> embeddingStore;
    private static final double THRESHOLD = 0.65;

    public JournalProcessor() {
        embeddingModel = new AllMiniLmL6V2EmbeddingModel();
        embeddingStore = new InMemoryEmbeddingStore();
        seedTopics();
    }

    private void seedTopics() {
        addTopic("Anxiety", "Feeling nervous, panic attacks, racing heart, fear, or overwhelming worry.");
        addTopic("Contraception", "Pregnancy prevention, pills, condoms, coil, or birth control.");
        addTopic("Relationship Issues", "Arguments, communication issues, boyfriend, girlfriend, partner.");
    }

    private void addTopic(String topicName, String definition) {
        TextSegment segment = TextSegment.from(definition, dev.langchain4j.data.document.Metadata.from("topic", topicName));

        Embedding embedding = embeddingModel.embed(definition).content();
        embeddingStore.add(embedding, segment);
    }

    public String classify(String sentence) throws Exception {
        if (sentence == null || sentence.isEmpty()) throw new Exception("No sentence provided");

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

    public List<String> makeSentences(JournalEntry journalEntry, SecretKey secretKey) throws Exception {
        List<String> sentences = new ArrayList<>();
        String content = journalEntry.getContent(secretKey);
        if (content == null || content.isEmpty()) throw new Exception("No journal content provided");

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

    public void processJournalEntry(JournalEntry journalEntry, SecretKey secretKey) throws Exception {
        List<String> sentences = makeSentences(journalEntry, secretKey);

        List<TextSegment> segments = sentences.stream()
                .map(TextSegment::from)
                .toList();

        if (segments.isEmpty()) return;
        List<Embedding> embeddings = embeddingModel.embedAll(segments).content();
        String overallTopic = classify(sentences.get(0));

        // Use setters to modify journal entry object based on journal processing!
    }

    public static void main(String[] args) {
        try {
            JournalProcessor processor = new JournalProcessor();
            String testString = "I had a fight about condoms with my wife last night";
            String classification = processor.classify(testString);
            System.out.println(classification);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error during testing");
        }
    }
}
