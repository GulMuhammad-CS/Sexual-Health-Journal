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
        assertEquals(8, analysis.getFrequency());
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
                "My period is late and I might be pregnant.",
                "I love my body and feel beautiful.",
                "My boyfriend is being pretty annoying today.",
                "I forgot to take my contraceptive pill.",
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

        // Check frequency counts roughly match
        int periodCount = result.get("Pregnancy & Fertility").getFrequency();
        assertTrue(periodCount >= iterations, "Lost data during heavy processing.");
    }

    @ParameterizedTest(name = "{index} => Input='{0}'")
    @MethodSource("provideCompoundSentences")
    @DisplayName("Compound Sentences: Detecting Multiple Distinct Topics")
    void testCompoundSentences(String input, String topic1, String topic2) {
        Map<String, TopicAnalysis> result = processor.processContentDetailed(input);

        // We expect BOTH topics to be present if the splitter is working
        assertAll("Should detect both topics in compound sentence",
                () -> assertTrue(result.containsKey(topic1), "Failed to detect primary topic: " + topic1),
                () -> assertTrue(result.containsKey(topic2), "Failed to detect secondary topic: " + topic2)
        );

        // Verify that the 'General' topic didn't swallow them
        if (result.containsKey("General")) {
            assertTrue(result.get("General").getFrequency() < result.get(topic1).getFrequency(),
                    "General topic shouldn't overpower specific topics");
        }
    }

    private static Stream<Arguments> provideCompoundSentences() {
        return Stream.of(
                // Classic Split: Body Image + Relationship
                Arguments.of("I feel really fat and my boyfriend hates me.",
                        "Body Image", "Relationship Dynamics"),

                // Medical + Emotional
                Arguments.of("The doctor said I have chlamydia, but I feel surprisingly calm about it.",
                        "Physical Health", "Emotional Wellbeing"),

                // Sexual Function + Relationship
                Arguments.of("It hurt when we had sex, so I got angry at him.",
                        "Sexual Function", "Relationship Dynamics")
        );
    }

    @Test
    @DisplayName("Drift Prevention: Short vague sentences should adhere to previous topic")
    void testTopicDriftPrevention() {
        // Sequence:
        // 1. "We decided to have sex..." -> Relationship/Dating
        // 2. "It really hurt." -> Sexual Function
        // 3. "I don't know why." -> Should REMAIN Sexual Function (not drift to Medical/General)
        String content = "We decided to have sex last night. It really hurt. I don't know why.";

        Map<String, TopicAnalysis> result = processor.processContentDetailed(content);

        // The third sentence ("I don't know why") is the danger zone.
        // If it drifts, 'Medical Maintenance' or 'General' might appear with high frequency.
        // We want 'Sexual Function' to capture the pain and the confusion.

        assertTrue(result.containsKey("Sexual Function"), "Must contain Sexual Function");

        // Check that "Medical Maintenance" (the common drift error) is not dominant
        // If it exists, it should be lower frequency than the main topic
        if (result.containsKey("Medical Maintenance")) {
            int medicalFreq = result.get("Medical Maintenance").getFrequency();
            int sexFunctionFreq = result.get("Sexual Function").getFrequency();
            assertTrue(medicalFreq < sexFunctionFreq,
                    "Topic drifted to Medical Maintenance (freq=" + medicalFreq + ") " +
                            "instead of staying on Sexual Function (freq=" + sexFunctionFreq + ")");
        }
    }

    @Test
    @DisplayName("Valid Switch: Short sentence WITH strong keywords should switch")
    void testValidTopicSwitch() {
        // "I hate him" is short (3 words) but has strong Relationship signal.
        // It should break inertia from "Physical Health".
        String content = "My stomach hurts. I hate my boyfriend.";

        Map<String, TopicAnalysis> result = processor.processContentDetailed(content);

        assertTrue(result.containsKey("Physical Health"), "Should detect stomach ache");
        assertTrue(result.containsKey("Relationship Dynamics"), "Should detect hatred despite short sentence length");
    }

    @Test
    @DisplayName("Scenario: Sexual Function with Inertia Protection")
    void testSexualFunctionAndDrift() {
        String content = "We decided to have sex last night. It really hurt. I don't know why.";

        Map<String, TopicAnalysis> result = processor.processContentDetailed(content);

        // Verify Topics Present
        assertTrue(result.containsKey("Relationship Dynamics"), "First sentence should trigger Relationships");
        assertTrue(result.containsKey("Sexual Function"), "Second sentence should trigger Sexual Function");
        assertTrue(result.containsKey("Medical Maintenance"), "Pain should trigger Medical Maintenance as secondary");

        // 'Dating' should be suppressed by 'Relationship Dynamics' in the first clause
        assertFalse(result.containsKey("Dating & New Partners"), "Dating should be suppressed by Relationship Dynamics");

        // Expected Counts: SexFunction=2 (Clause 2+3), MedMaint=1 (Clause 2 only), RelDyn=1 (Clause 1)
        assertEquals(2, result.get("Sexual Function").getFrequency(), "Sexual Function should capture the inertia sentence");
        assertEquals(1, result.get("Relationship Dynamics").getFrequency());
    }

    @Test
    @DisplayName("Scenario: Pregnancy Panic vs Work Stress (Topic Switching)")
    void testPregnancyAndWorkStress() {
        // "My period is late and I am panicking. My boss is being really annoying today."
        String content = "My period is late and I am panicking. My boss is being really annoying today.";

        Map<String, TopicAnalysis> result = processor.processContentDetailed(content);

        // 1. Verify Topic Switch
        assertTrue(result.containsKey("Pregnancy & Fertility"));
        assertTrue(result.containsKey("Emotional Wellbeing"));

        // Verify suppression in first clause
        // "Period is late" is Pregnancy. It should not be Physical Health or Contraception.
        assertFalse(result.containsKey("Physical Health"));
        assertFalse(result.containsKey("Contraception"));

        // "Period is late" (Pregnancy) + "Panicking" (Pregnancy context) = 2
        // "Boss is annoying" (Emotional) = 1
        assertEquals(2, result.get("Pregnancy & Fertility").getFrequency());
        assertEquals(1, result.get("Emotional Wellbeing").getFrequency());
    }

    @Test
    @DisplayName("Scenario: The Pregnancy Scare (Anxiety -> Action -> Relief)")
    void testPregnancyScareNarrative() {
        String entry = "I have been so worried because my period is late. " + // Pregnancy
                "I literally couldn't sleep last night. " +          // Emotional/General
                "I finally took a test this morning. " +             // Pregnancy/Medical
                "It was negative! " +                                // Pregnancy (Positive sentiment)
                "I feel so much better now.";                        // Emotional (Positive)

        Map<String, TopicAnalysis> result = processor.processContentDetailed(entry);

        // Must identify Pregnancy
        assertTrue(result.containsKey("Pregnancy & Fertility"));

        // The aggregate sentiment should not be too negative
        double pregnancySentiment = result.get("Pregnancy & Fertility").getAverageSentiment();

        assertTrue(pregnancySentiment > -0.4,
                "Sentiment should reflect relief (negative test), not despair. Actual: " + pregnancySentiment);
    }

    @Test
    @DisplayName("Scenario: The Bad Date (Dating -> Body Image -> Regret)")
    void testBadDateNarrative() {
        String entry = "I went on a Hinge date last night. " +               // Dating
                "The guy was okay but he made a comment about my weight. " + // Body Image
                "Now I feel disgusting. " +                           // Body Image
                "I regret going out at all.";                         // Emotional/General

        Map<String, TopicAnalysis> result = processor.processContentDetailed(entry);

        assertTrue(result.containsKey("Dating & New Partners"), "Missed the context of the date");
        assertTrue(result.containsKey("Body Image"), "Missed the trigger comment");

        // Ensure Body Image has highly negative sentiment
        double bodySentiment = result.get("Body Image").getAverageSentiment();
        assertTrue(bodySentiment < -0.4, "Body image sentiment should be negative");
    }

    @Test
    @DisplayName("Scenario: Complex Argument (Multi-Clause Momentum)")
    void testComplexArgumentNarrative() {
        // Long, complex entry with mix of Contraception and Relationship arguments
        String content = "I had a big fight with my partner because he doesn't want to wear protection " +
                "and wants me to go on the pill despite my negative experiences previously. " +
                "He's saying that I'm overreacting to the consequences of unprotected sex and that I should grow up. " +
                "Fuming!!! I don't think I want to remain in this cycle of constant arguments but I can't see a good solution.";

        Map<String, TopicAnalysis> result = processor.processContentDetailed(content);

        assertTrue(result.containsKey("Relationship Dynamics"));
        assertTrue(result.containsKey("Contraception"));

        // This is primarily an argument (Relationship), with Contraception as the subject of the argument.
        // Relationship count should be higher than Contraception count
        int relCount = result.get("Relationship Dynamics").getFrequency();
        int contraCount = result.get("Contraception").getFrequency();

        assertTrue(relCount > contraCount,
                "Relationship Dynamics should be the dominant topic in an argument narrative. Rel: " + relCount + ", Contra: " + contraCount);

        // Verify Sentiment Detection
        double avgSentiment = result.get("Relationship Dynamics").getAverageSentiment();
        assertTrue(avgSentiment < -0.6, "Overall sentiment should be strongly negative.");
    }

    @Test
    @DisplayName("Ambiguity: 'Positive' Result Disambiguation")
    void testPositiveResultAmbiguity() {
        // Case A: Wanted Pregnancy (Context: 'Happy', 'Finally')
        String happyPregnancy = "I took a pregnancy test. It's positive! We are so happy.";
        Map<String, TopicAnalysis> happyResult = processor.processContentDetailed(happyPregnancy);

        double happyScore = happyResult.get("Pregnancy & Fertility").getAverageSentiment();
        assertTrue(happyScore > 0.5, "Wanted pregnancy should be positive sentiment. Got: " + happyScore);

        // Case B: Unwanted STI (Context: 'Chlamydia', 'Positive')
        String sadSTI = "I got my chlamydia results. It's positive.";
        Map<String, TopicAnalysis> stiResult = processor.processContentDetailed(sadSTI);

        // If the map uses 'Physical Health' or 'Medical Maintenance'
        String key = stiResult.containsKey("Physical Health") ? "Physical Health" : "Medical Maintenance";
        double stiScore = stiResult.get(key).getAverageSentiment();

        assertTrue(stiScore < -0.2, "Positive STI test should be negative sentiment. Got: " + stiScore);
    }
}
