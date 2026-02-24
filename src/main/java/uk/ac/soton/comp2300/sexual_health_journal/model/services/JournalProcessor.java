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
    // Separate sentiment analyser!
    private SentimentAnalyser sentimentAnalyser;
    // Important threshold similarity
    private static final double THRESHOLD = 0.65;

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
        public boolean confident(double threshold) {
            return score >= threshold;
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
            String sentence = content.substring(start, end).trim();
            // Skips sentences too short or just punctuation
            if (sentence.length() < 5 || sentence.matches("^[\\p{Punct}\\s]+$")) {
                continue;
            }

            // Splits up very large sentences
            if (sentence.length() > MAX_CHARS_IN_SENTENCE) {
                sentences.addAll(splitLargeSentence(sentence));
            } else {
                sentences.add(sentence);
            }
        }
        return sentences;
    }

    // TODO: improve this large sentence split - work backwards from the end of a sentence
    // TODO: Or scrap this entirely if no longer needed with extra NLP layer
    private List<String> splitLargeSentence(String sentence) {
        List<String> splits = new ArrayList<>();

        int start = 0;
        while (start < sentence.length()) {
            if (sentence.length() - start <= MAX_CHARS_IN_SENTENCE) {
                splits.add(sentence.substring(start));
                break;
            }


            int end = start + MAX_CHARS_IN_SENTENCE;
            // Move back to the nearest whitespace for a cleaner break-off
            while (end > start && !Character.isWhitespace(sentence.charAt(end))) {
                end--;
            }

            // Fallback for strings with no spaces
            if (end == start) {
                end = start + MAX_CHARS_IN_SENTENCE;
            }

            splits.add(sentence.substring(start, end).trim());
            start = end;
        }
        return splits;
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
        final double CONFIDENT_THRESHOLD = 0.75;
        String previousSentence = "";
        String previousTopic = "";

        for (String currSentence : sentences) {
            ClassifyResult sentenceResult = classifyDetailed(currSentence);
            String topic = "General";

            boolean singularSuccess = sentenceResult.confident(CONFIDENT_THRESHOLD) && currSentence.length() > 30;
            if (singularSuccess) {
                topic = sentenceResult.topic();
            } else {
                if (!previousSentence.isEmpty()) {
                    String combinedSentence = previousSentence + " " + currSentence + " " + currSentence;
                    ClassifyResult combinedResult = classifyDetailed(combinedSentence);
                    if (combinedResult.topic().equals(previousTopic)) {
                        topic = previousTopic;
                    } else if (combinedResult.score() > sentenceResult.score()) {
                        topic = combinedResult.topic();
                    } else {
                        if (sentenceResult.score() >= THRESHOLD) {
                            topic = sentenceResult.topic();
                        }
                    }
                } else if (sentenceResult.score() >= THRESHOLD) {
                    topic = sentenceResult.topic();
                }
            }

            double sentimentScore = sentimentAnalyser.getSentimentScore(currSentence, topic);
            analysisMap.putIfAbsent(topic, new TopicAnalysis());
            analysisMap.get(topic).update(sentimentScore);

            previousSentence = currSentence;
            previousTopic = topic;
        }
        return analysisMap;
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
            System.out.println(processor.processContent(complexEntry));

            System.out.println(processor.processContentDetailed("I want to have sex but I can't get it up."));
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error during testing");
        }
    }
}
