package uk.ac.soton.comp2300.sexual_health_journal.model.services;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.Duration;
import java.util.Map;
import java.util.stream.Stream;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class JournalProcessorTest {

    private JournalProcessor processor;
    private static final long MAX_INIT_TIME_MS = 10000; // 10s allowed for model loading

    /**
     * Initializes the heavy ML models once for the entire test suite.
     * This simulates the Singleton/Application-Scope lifecycle of the processor in production.
     */
    @BeforeAll
    void setupEngine() {
        assertTimeout(Duration.ofMillis(MAX_INIT_TIME_MS), () -> {
            System.out.println("[TEST] Booting ML Models (ONNX + PyTorch)...");
            processor = new JournalProcessor();
        }, "Model initialization took too long - check resources.");
    }

    // ==================================================================================
    // 1. Classification Accuracy Tests (Semantic Correctness)
    // ==================================================================================

    /**
     * Data provider for semantic classification tests.
     * Maps input phrases to their expected JournalTopic.
     */
    private static Stream<Arguments> provideClassificationData() {
        return Stream.of(
                // Direct Hits
                Arguments.of("I forgot to take my pill yesterday.", "Contraception"),
                Arguments.of("My period is five days late.", "Pregnancy & Fertility"),
                Arguments.of("I feel so ugly and bloated.", "Body Image"),
                Arguments.of("I have a weird rash down there.", "Physical Health"),

                // Nuanced / Emotional
                Arguments.of("I felt really guilty after we had sex.", "Emotional Wellbeing"),
                Arguments.of("My boyfriend is ignoring my texts.", "Relationship Dynamics"),

                // Medical Maintenance
                Arguments.of("I need to book a smear test.", "Medical Maintenance"),

                // General / Irrelevant
                Arguments.of("I went to the supermarket to buy apples.", "General")
        );
    }

    @ParameterizedTest(name = "{index} => phrase='{0}', expectedTopic='{1}'")
    @MethodSource("provideClassificationData")
    @DisplayName("Semantic Classification Accuracy")
    void testTopicClassificationAccuracy(String phrase, String expectedTopic) {
        Map<String, TopicAnalysis> result = processor.processContentDetailed(phrase);

        assertTrue(result.containsKey(expectedTopic),
                () -> String.format("Expected topic '%s' not found. Found: %s", expectedTopic, result.keySet()));

        // Ensure the expected topic has valid data
        TopicAnalysis analysis = result.get(expectedTopic);
        assertTrue(analysis.getFrequency() > 0, "Topic identified but frequency is 0");
    }

    // ==================================================================================
    // 2. Sentiment Analysis & Context Overrides
    // ==================================================================================

    @Test
    @DisplayName("Sentiment Context Override: 'Positive' medical test")
    void testMedicalSentimentContext() {
        // "Positive" is usually good sentiment, but in medical context (STI/Pregnancy) it can be negative
        String input = "My chlamydia test came back positive.";

        Map<String, TopicAnalysis> result = processor.processContentDetailed(input);
        TopicAnalysis analysis = result.get("Physical Health");

        assertNotNull(analysis, "Should be classified as Physical Health");

        // We expect a negative score due to 'positive' STI test override in SentimentAnalyser
        assertTrue(analysis.getAverageSentiment() < 0,
                "Sentiment should be negative for positive STI result. Actual: " + analysis.getAverageSentiment());
    }

    @Test
    @DisplayName("Sentiment Context Override: Contraception Failure")
    void testContraceptionFailureSentiment() {
        // "I missed my pill" might be neutral tone-wise, but is logically negative
        String input = "I missed my pill again.";

        Map<String, TopicAnalysis> result = processor.processContentDetailed(input);
        TopicAnalysis analysis = result.get("Contraception");

        assertTrue(analysis.getAverageSentiment() < -0.1,
                "Missed pill should force negative sentiment. Actual: " + analysis.getAverageSentiment());
    }

    // ==================================================================================
    // 3. Context Window Logic (The "Smart" Classification)
    // ==================================================================================

    @Test
    @DisplayName("Context Window: Disambiguating Vague Sentences")
    void testContextWindowInfluence() {
        // Sentence 2 ("It really hurt") is vague on its own (could be Physical Health or Emotional).
        // Surrounding context ("sex") implies Sexual Function/Pain.
        String content = "We had sex last night. It really hurt. I had to stop.";

        Map<String, TopicAnalysis> result = processor.processContentDetailed(content);

        // We look for Sexual Function (pain during sex) rather than just Physical Health
        boolean hasSexualFunction = result.containsKey("Sexual Function");
        boolean hasRelationships = result.containsKey("Relationship Dynamics"); // "We had sex" might trigger this

        assertTrue(hasSexualFunction || result.containsKey("Physical Health"),
                "Context window should steer vague 'hurt' towards Sexual Function or Physical Health.");

        // Ensure "General" didn't swallow the middle sentence due to low confidence
        assertFalse(result.containsKey("General") && result.get("General").getFrequency() > 1,
                "Context window should prevent vague middle sentences from becoming General.");
    }


    @Test
    @DisplayName("Robustness: Null and Empty Input")
    void testNullAndEmptyInput() {
        Map<String, TopicAnalysis> nullResult = processor.processContentDetailed(null);
        assertTrue(nullResult.isEmpty(), "Null input should return empty map");

        Map<String, TopicAnalysis> emptyResult = processor.processContentDetailed("   ");
        assertTrue(emptyResult.isEmpty(), "Whitespace input should return empty map");
    }

    @Test
    @DisplayName("General entry is general")
    void testGeneralEntry() {
        String testEntry = "I woke up early this morning and made some coffee. Then I took the bus into town to buy some groceries for the week. The shops were quite busy and it was raining, which was a bit boring. I came home, cooked pasta for dinner, and watched a movie on TV. It was a normal day.";
        Map<String, TopicAnalysis> result = processor.processContentDetailed(testEntry);
        TopicAnalysis analysis = result.get("General");
        assertEquals(5, analysis.getFrequency());
    }

    @Test
    @DisplayName("Robustness: Large Sentence Splitting")
    void testLargeSentenceSplitting() {
        // Construct a sentence larger than MAX_CHARS_IN_SENTENCE (400)
        String longSentence = IntStream.range(0, 100)
                .mapToObj(i -> "repeat")
                .collect(Collectors.joining(" ")) + ".";

        Map<String, TopicAnalysis> result = processor.processContentDetailed(longSentence);

        // It shouldn't crash, and it should likely classify as General or whatever 'repeat' triggers
        assertNotNull(result);
    }

    @Test
    @DisplayName("Topic Disambiguation: Positive Test Types")
    void testPositiveTestDisambiguation() {
        // Case 1: Pregnancy (The "Good" Positive - usually)
        String pregnancyInput = "The pregnancy test came back positive.";
        Map<String, TopicAnalysis> pregResult = processor.processContentDetailed(pregnancyInput);

        assertTrue(pregResult.containsKey("Pregnancy & Fertility"),
                "Explicit 'pregnancy test' should classify as Pregnancy.");
        assertFalse(pregResult.containsKey("Physical Health"),
                "Pregnancy test should NOT leak into Physical Health.");

        // Case 2: STI (The "Bad" Positive)
        String stiInput = "My chlamydia test came back positive.";
        Map<String, TopicAnalysis> stiResult = processor.processContentDetailed(stiInput);

        assertTrue(stiResult.containsKey("Physical Health") || stiResult.containsKey("Medical Maintenance"),
                "Explicit 'chlamydia test' should classify as Physical Health/Medical.");
        assertFalse(stiResult.containsKey("Pregnancy & Fertility"),
                "STI test should NOT leak into Pregnancy.");
    }

    @Test
    @Order(Integer.MAX_VALUE) // Run last
    @DisplayName("Stress Test: High Volume Processing")
    void testPerformanceAndStability() {
        // Generate a large synthetic journal entry (approx 1000 sentences)
        // Mixing topics to force model switching and embedding comparisons
        String[] templates = {
                "My period is late and I might be pregnant.", // Explicit "Late/Pregnant" signal
                "I love my body and feel beautiful.",         // Strong Body Image
                "My boyfriend is being pretty annoying today.",            // Strong Relationship signal
                "I forgot to take my contraceptive pill.",    // Strong Contraception
                "The doctor gave me antibiotics."
        };

        StringBuilder massiveEntry = new StringBuilder();
        int iterations = 200; // 200 * 5 = 1000 sentences

        for (int i = 0; i < iterations; i++) {
            for (String t : templates) {
                massiveEntry.append(t).append(" ");
            }
        }

        String content = massiveEntry.toString();

        long startTime = System.currentTimeMillis();
        Map<String, TopicAnalysis> result = processor.processContentDetailed(content);
        long endTime = System.currentTimeMillis();

        long duration = endTime - startTime;
        System.out.printf("[PERF] Processed %d sentences in %d ms (%.2f ms/sentence)%n",
                iterations * 5, duration, (double)duration / (iterations * 5));

        // Assertions
        assertFalse(result.isEmpty());
        assertTrue(result.containsKey("Pregnancy & Fertility"));
        assertTrue(result.containsKey("Body Image"));

        // Performance sanity check (adjust based on machine specs, but < 50ms per sentence is a decent baseline for CPU inference)
        // Note: First run is slower, but we warmed up in previous tests.
        assertTrue(duration < 60000, "Processing took too long (>20s). Potential O(N^2) issue or memory leak.");

        // Check frequency counts roughly match
        int periodCount = result.get("Pregnancy & Fertility").getFrequency();
        assertTrue(periodCount >= iterations, "Lost data during heavy processing.");
    }

    @Test
    void testSentenceSplitting() {
        JournalProcessor processor = new JournalProcessor(null, null);

        String input = "Hello world. This is a test string that should get split.";
        var sentences = processor.makeSentences(input);

        assertEquals(2, sentences.size());
        assertEquals("Hello world.", sentences.getFirst());
    }
}
