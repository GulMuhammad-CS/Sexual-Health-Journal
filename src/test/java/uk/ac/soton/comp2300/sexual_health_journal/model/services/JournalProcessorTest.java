package uk.ac.soton.comp2300.sexual_health_journal.model.services;

import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class JournalProcessorTest {
    @Test
    void testSentenceSplitting() {
        JournalProcessor processor = new JournalProcessor(null, null);

        String input = "Hello world. This is a test string that should get split.";
        var sentences = processor.makeSentences(input);

        assertEquals(2, sentences.size());
        assertEquals("Hello world.", sentences.getFirst());
    }
}
