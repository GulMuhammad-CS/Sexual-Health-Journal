package uk.ac.soton.comp2300.sexual_health_journal.model.services;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class SentimentTest {

    private SentimentAnalyser analyser;

    @BeforeAll
    void setup() {
        System.out.println("Loading Sentiment Model (approx 2-5 seconds)...");
        analyser = new SentimentAnalyser();
    }

    @AfterAll
    void tearDown() {
        if (analyser != null) {
            analyser.close();
        }
    }

    @Test
    @DisplayName("Baseline: Clear Positive Emotion")
    void testBaselinePositive() {
        double score = analyser.getSentimentScore("I am feeling absolutely wonderful today!", "General");
        assertTrue(score > 0.5, "Expected strong positive score. Actual: " + score);
    }

    @Test
    @DisplayName("Baseline: Clear Negative Emotion")
    void testBaselineNegative() {
        double score = analyser.getSentimentScore("I feel terrible and I want to cry.", "General");
        assertTrue(score < -0.5, "Expected strong negative score. Actual: " + score);
    }


    @ParameterizedTest(name = "Contraception Negative: \"{0}\"")
    @MethodSource("provideContraceptionFailures")
    void testContraceptionFailures(String sentence) {
        // Even if phrased calmly, these should be negative due to your "missed/forgot" logic
        double score = analyser.getSentimentScore(sentence, "Contraception");
        assertTrue(score <= -0.6,
                "Expected score <= -0.6 for contraception failure. Actual: " + score);
    }

    private static Stream<Arguments> provideContraceptionFailures() {
        return Stream.of(
                Arguments.of("I forgot my pill yesterday."),
                Arguments.of("The condom broke during sex."),
                Arguments.of("I missed a dose of my medication."),
                Arguments.of("We had a slip up with the condom.")
        );
    }

    @Test
    @DisplayName("Medical: Negative Test Result (Should be GOOD)")
    void testNegativeSTIResult() {
        // "Negative" usually means bad sentiment, but in STIs it means "Clear"
        String input = "My chlamydia test came back negative.";
        double score = analyser.getSentimentScore(input, "Medical Maintenance");

        // Your code sets this to exactly 0.9
        assertEquals(0.9, score, 0.01,
                "Negative STI test should return hardcoded 0.9 (Relief)");
    }

    @Test
    @DisplayName("Medical: Positive Test Result (Should be BAD)")
    void testPositiveSTIResult() {
        // "Positive" usually means good sentiment, but in STIs it means "Infected"
        String input = "The doctor said my gonorrhoea test was positive.";
        double score = analyser.getSentimentScore(input, "Medical Maintenance");

        // Your code sets this to exactly -0.8
        assertEquals(-0.8, score, 0.01,
                "Positive STI test should return hardcoded -0.8 (Infection)");
    }

    @Test
    @DisplayName("Medical: Routine Procedure (Should be Neutral/Positive)")
    void testRoutineProcedure() {
        // "Went to the clinic" is often classified as negative (fear) by generic models.
        // Forces this to 0.1 if no fear words are present.
        String input = "I went to the clinic for a routine check up.";
        double score = analyser.getSentimentScore(input, "Medical Maintenance");

        assertEquals(0.1, score, 0.01,
                "Routine checkups without fear words should be neutral (0.1)");
    }

    @Test
    @DisplayName("Medical: Procedure WITH Fear (Should remain Negative)")
    void testScaryProcedure() {
        // If they explicitly say "terrified", your 0.1 override should NOT trigger.
        String input = "I am terrified about my appointment at the clinic.";
        double score = analyser.getSentimentScore(input, "Medical Maintenance");

        assertTrue(score < 0.0,
                "Explicit fear ('terrified') should keep the score negative. Actual: " + score);
        assertNotEquals(0.1, score, "Should not hit the neutral override");
    }

    @Test
    @DisplayName("Pregnancy: Unwanted Positive Test")
    void testUnwantedPregnancy() {
        String input = "The test is positive and I am panicking. I don't want this.";
        double score = analyser.getSentimentScore(input, "Pregnancy & Fertility");

        // Looks for "panic/unwanted" and sets -0.8
        assertEquals(-0.8, score, 0.01, "Unwanted pregnancy scare should be -0.8");
    }

    @Test
    @DisplayName("Pregnancy: Wanted Positive Test")
    void testWantedPregnancy() {
        String input = "The test is positive! I am so happy and excited!";
        double score = analyser.getSentimentScore(input, "Pregnancy & Fertility");

        // Looks for "happy/excited" and sets 0.9
        assertEquals(0.9, score, 0.01, "Wanted pregnancy should be 0.9");
    }

    @Test
    @DisplayName("Pregnancy: Ambiguity (No strong emotion words)")
    void testAmbiguousPregnancy() {
        // "The test came back positive." -> No "happy" or "sad" words.
        // `currentScore * 1.2`.
        String input = "The pregnancy test came back positive.";
        double score = analyser.getSentimentScore(input, "Pregnancy & Fertility");

        assertTrue(score > 0,
                "Ambiguous positive test usually defaults to positive sentiment in RoBERTa");
    }

    @Test
    @DisplayName("Edge Case: 'Body Positive' false flag")
    void testBodyPositiveException() {
        // !lower.contains("body positive")
        // This ensures "body positive" doesn't trigger the "Positive STI" logic (-0.8)
        String input = "I am trying to be body positive regarding my scars.";
        double score = analyser.getSentimentScore(input, "Physical Health");

        assertNotEquals(-0.8, score,
                "'Body positive' should not trigger the STI infection override (-0.8)");
        assertTrue(score > -0.5, "Should likely be neutral or positive");
    }

    @Test
    @DisplayName("Edge Case: Mixed Signals (Pain but Polite)")
    void testPolitelyPhrasedPain() {
        // A common phrase: "It hurt a bit, but the doctor was nice."
        // "hurt" is a fear word, so it bypasses the 0.1 override.
        // RoBERTa might see "nice" and outweigh "hurt".
        String input = "The procedure hurt quite a bit, but the nurse was nice.";
        double score = analyser.getSentimentScore(input, "Medical Maintenance");

        System.out.println("Politely phrased pain score: " + score);

        // We generally expect this to NOT be super positive.
        assertTrue(score < 0.8, "Pain shouldn't be overwhelmingly positive just because of 'nice'");
    }
}