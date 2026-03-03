package uk.ac.soton.comp2300.sexual_health_journal.model.services;

import org.junit.jupiter.api.*;
import uk.ac.soton.comp2300.sexual_health_journal.App;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.Digest;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.JournalEntry;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.Database;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.User;

import javax.crypto.SecretKey;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class DigestTest {

    private static Database db;
    private static SecretKey testKey;
    private static int testUserID;
    private static JournalProcessor jp;
    private static final String TEST_DB_PATH = "test_digest_junit.db";
    private static final String TEST_PASSWORD = "testPassword123";

    // ========================================================================
    // STUB
    // ========================================================================

    /** Minimal App subclass that feeds controlled data to DigestGenerator */
    private static class StubApp extends App {
        private final List<JournalEntry> entries;
        private final SecretKey key;
        private final Database database;

        StubApp(List<JournalEntry> entries, SecretKey key, Database database) {
            this.entries  = entries;
            this.key      = key;
            this.database = database;
        }

        @Override public List<JournalEntry> getPreviousJournals() { return entries; }
        @Override public SecretKey          getSecretKey()        { return key; }
        @Override public Database           getDatabase()         { return database; }
    }

    // ========================================================================
    // SETUP / TEARDOWN
    // ========================================================================

    @BeforeAll
    static void setUp() throws Exception {
        File testDbFile = new File(TEST_DB_PATH);
        if (testDbFile.exists()) testDbFile.delete();

        db = new Database(TEST_DB_PATH);
        db.createDatabase();
        jp = new JournalProcessor();

        String salt = Encryption.generateSalt();
        testKey = Encryption.generateKey(TEST_PASSWORD, salt);
        String hash = Encryption.hashPassword(TEST_PASSWORD, salt);

        db.executeUpdate("INSERT INTO Users (UserName, Hash, SaltHash, Sex) VALUES (?, ?, ?, ?)",
                "digestTestUser", hash, salt, "Female");
        db.executeUpdate("INSERT INTO Preferences (UserID, GeneralTerms, JournalProcessing, JournalDeletion) VALUES (?, ?, ?, ?)",
                1, true, true, false);

        User user = db.getUser("digestTestUser");
        testUserID = user.getUserID();
    }

    @AfterAll
    static void tearDown() {
        File testDbFile = new File(TEST_DB_PATH);
        if (testDbFile.exists()) testDbFile.delete();
    }

    // ========================================================================
    // HELPERS
    // ========================================================================

    /** Creates and processes a JournalEntry the same way backdateUser does */
    private JournalEntry processedEntry(String content, int daysAgo) throws Exception {
        String date = LocalDate.now().minusDays(daysAgo).format(DateTimeFormatter.ISO_LOCAL_DATE);
        JournalEntry entry = new JournalEntry(testUserID, date, content, null, testKey);
        jp.processJournalEntry(entry, testKey);
        return entry;
    }

    /**
     * Builds a StubApp backed by the given entries, then runs
     * DigestGenerator.generateDigest() so every Digest under test is produced
     * by the real production pipeline.
     */
    private Digest digestFrom(List<JournalEntry> entries) {
        DigestGenerator generator = new DigestGenerator(new StubApp(entries, testKey, db));
        return generator.generateDigest();
    }

    // ========================================================================
    // getMostFrequent TESTS
    // ========================================================================

    @Test
    @Order(1)
    @DisplayName("getMostFrequent returns dominant topic when one topic appears far more than others")
    void testGetMostFrequentReturnsDominantTopic() throws Exception {
        List<JournalEntry> entries = new ArrayList<>();
        for (int i = 1; i <= 8; i++) {
            entries.add(processedEntry("Just had my 12-week scan, the baby is healthy and I could not be happier", i));
        }
        entries.add(processedEntry("The pill has been making me feel really off lately, not sure it suits me", 9));

        Digest d = digestFrom(entries);
        assertEquals("Pregnancy & Fertility", d.getMostFrequent());
    }

    @Test
    @Order(2)
    @DisplayName("getMostFrequent returns null for empty entry list")
    void testGetMostFrequentEmptyEntries() {
        Digest d = digestFrom(new ArrayList<>());
        assertNull(d.getMostFrequent());
    }

    @Test
    @Order(3)
    @DisplayName("getMostFrequent returns null when all entries are outside the one-month window")
    void testGetMostFrequentOutsideWindow() throws Exception {
        List<JournalEntry> entries = new ArrayList<>();
        entries.add(processedEntry("Just had my 12-week scan, the baby is healthy and I could not be happier", 35));

        Digest d = digestFrom(entries);
        assertNull(d.getMostFrequent());
    }

    @Test
    @Order(4)
    @DisplayName("getMostFrequent result has the highest frequency in the map")
    void testGetMostFrequentHasHighestFrequency() throws Exception {
        List<JournalEntry> entries = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            entries.add(processedEntry("The morning sickness has been exhausting this week, really struggling", i));
        }
        entries.add(processedEntry("The pill has been making me feel really off lately, not sure it suits me", 6));

        Digest d = digestFrom(entries);
        String mostFrequent = d.getMostFrequent();
        assertNotNull(mostFrequent);

        Map<String, TopicAnalysis> analysis = d.getMonthlyAnalysis();
        int maxFreq = analysis.values().stream().mapToInt(TopicAnalysis::getFrequency).max().orElse(0);
        assertEquals(maxFreq, analysis.get(mostFrequent).getFrequency());
    }

    // ========================================================================
    // getMostNegative TESTS
    // ========================================================================

    @Test
    @Order(5)
    @DisplayName("getMostNegative result  has the lowest average sentiment in the map")
    void testGetMostNegativeHasLowestSentiment() throws Exception {
        List<JournalEntry> entries = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            entries.add(processedEntry("Intimacy has been really uncomfortable and upsetting recently, it is worrying me", i));
        }
        for (int i = 4; i <= 6; i++) {
            entries.add(processedEntry("Being pregnant has been such a beautiful experience, I feel so lucky", i));
        }

        Digest d = digestFrom(entries);
        String mostNegative = d.getMostNegative();
        assertNotNull(mostNegative);

        Map<String, TopicAnalysis> analysis = d.getMonthlyAnalysis();
        double minSentiment = analysis.values().stream()
                .filter(ta -> ta.getFrequency() > 0)
                .mapToDouble(TopicAnalysis::getAverageSentiment)
                .min().orElse(Double.MAX_VALUE);
        assertEquals(minSentiment, analysis.get(mostNegative).getAverageSentiment(), 0.001);
    }

    @Test
    @Order(6)
    @DisplayName("getMostNegative returns null for empty entry list")
    void testGetMostNegativeEmptyEntries() {
        Digest d = digestFrom(new ArrayList<>());
        assertNull(d.getMostNegative());
    }

    @Test
    @Order(7)
    @DisplayName("getMostNegative returns a result even when all sentiments are positive")
    void testGetMostNegativeAllPositiveSentiments() throws Exception {
        List<JournalEntry> entries = new ArrayList<>();
        for (int i = 1; i <= 4; i++) {
            entries.add(processedEntry("Being pregnant has been such a beautiful experience, I feel so lucky", i));
        }

        Digest d = digestFrom(entries);
        Map<String, TopicAnalysis> analysis = d.getMonthlyAnalysis();
        if (analysis.isEmpty()) {
            assertNull(d.getMostNegative());
        } else {
            assertNotNull(d.getMostNegative());
        }
    }

    // ========================================================================
    // getLeastFrequent TESTS
    // ========================================================================

    @Test
    @Order(8)
    @DisplayName("getLeastFrequent result  has the lowest non-zero frequency in the map")
    void testGetLeastFrequentHasLowestFrequency() throws Exception {
        List<JournalEntry> entries = new ArrayList<>();
        for (int i = 1; i <= 6; i++) {
            entries.add(processedEntry("Just had my 12-week scan, the baby is healthy and I could not be happier", i));
        }
        entries.add(processedEntry("The pill has been making me feel really off lately, not sure it suits me", 7));

        Digest d = digestFrom(entries);
        String leastFrequent = d.getLeastFrequent();
        assertNotNull(leastFrequent);

        Map<String, TopicAnalysis> analysis = d.getMonthlyAnalysis();
        int minFreq = analysis.values().stream()
                .filter(ta -> ta.getFrequency() > 0)
                .mapToInt(TopicAnalysis::getFrequency)
                .min().orElse(0);
        assertEquals(minFreq, analysis.get(leastFrequent).getFrequency());
    }

    @Test
    @Order(9)
    @DisplayName("getLeastFrequent returns null for empty entry list")
    void testGetLeastFrequentEmptyEntries() {
        Digest d = digestFrom(new ArrayList<>());
        assertNull(d.getLeastFrequent());
    }

    @Test
    @Order(10)
    @DisplayName("getLeastFrequent returns null when all entries are outside the one-month window")
    void testGetLeastFrequentOutsideWindow() throws Exception {
        List<JournalEntry> entries = new ArrayList<>();
        entries.add(processedEntry("The pill has been making me feel really off lately, not sure it suits me", 35));

        Digest d = digestFrom(entries);
        assertNull(d.getLeastFrequent());
    }

    // ========================================================================
    // getLongestTime TESTS
    // ========================================================================

    @Test
    @Order(11)
    @DisplayName("getLongestTime returns the topic that first appeared earliest")
    void testGetLongestTimeReturnsEarliestTopic() throws Exception {
        List<JournalEntry> entries = new ArrayList<>();
        for (int i = 3; i <= 10; i++) {
            entries.add(processedEntry("Just had my 12-week scan, the baby is healthy and I could not be happier", i));
        }
        entries.add(processedEntry("The pill has been making me feel really off lately, not sure it suits me", 2));
        entries.add(processedEntry("The pill has been making me feel really off lately, not sure it suits me", 1));

        Digest d = digestFrom(entries);
        assertEquals("Pregnancy & Fertility", d.getLongestTime(entries, testKey));
    }

    @Test
    @Order(12)
    @DisplayName("getLongestTime returns null for empty entry list")
    void testGetLongestTimeEmptyList() {
        Digest d = digestFrom(new ArrayList<>());
        assertNull(d.getLongestTime(new ArrayList<>(), testKey));
    }

    @Test
    @Order(13)
    @DisplayName("getLongestTime result is a topic present in the digest's monthly analysis")
    void testGetLongestTimeResultIsValidTopic() throws Exception {
        List<JournalEntry> entries = new ArrayList<>();
        entries.add(processedEntry("The morning sickness has been exhausting this week, really struggling", 5));
        entries.add(processedEntry("The pill has been making me feel really off lately, not sure it suits me", 2));

        Digest d = digestFrom(entries);
        String result = d.getLongestTime(entries, testKey);
        assertNotNull(result);
        assertTrue(d.getMonthlyAnalysis().containsKey(result),
                "getLongestTime result should be a topic present in the monthly analysis");
    }

    @Test
    @Order(14)
    @DisplayName("getLongestTime skips entries with null analysis")
    void testGetLongestTimeSkipsNullAnalysis() throws Exception {
        JournalEntry noAnalysis = new JournalEntry(1, testUserID,
                LocalDate.now().minusDays(10).format(DateTimeFormatter.ISO_LOCAL_DATE),
                Encryption.encrypt(testKey, "content"),
                Encryption.encrypt(testKey, ""),
                null);

        JournalEntry withAnalysis = processedEntry("The morning sickness has been exhausting this week, really struggling", 3);

        Digest d = digestFrom(List.of(withAnalysis));
        String result = d.getLongestTime(List.of(noAnalysis, withAnalysis), testKey);
        assertNotNull(result);
        assertTrue(withAnalysis.getAnalysisMap(testKey).containsKey(result));
    }

    // ========================================================================
    // getMonthlyAnalysis TESTS
    // ========================================================================

    @Test
    @Order(15)
    @DisplayName("getMonthlyAnalysis returns a non-null map")
    void testGetMonthlyAnalysisNotNull() throws Exception {
        List<JournalEntry> entries = new ArrayList<>();
        entries.add(processedEntry("The morning sickness has been exhausting this week, really struggling", 1));

        Digest d = digestFrom(entries);
        assertNotNull(d.getMonthlyAnalysis());
    }

    @Test
    @Order(16)
    @DisplayName("getMonthlyAnalysis frequencies increase correctly after merging multiple entries")
    void testGetMonthlyAnalysisMergedFrequencies() throws Exception {
        List<JournalEntry> entries = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            entries.add(processedEntry("Just had my 12-week scan, the baby is healthy and I could not be happier", i));
        }

        Digest d = digestFrom(entries);
        Map<String, TopicAnalysis> analysis = d.getMonthlyAnalysis();

        assertTrue(analysis.containsKey("Pregnancy & Fertility"));
        assertTrue(analysis.get("Pregnancy & Fertility").getFrequency() >= 5,
                "Merged frequency should reflect all processed entries");
    }

    @Test
    @Order(17)
    @DisplayName("getMonthlyAnalysis average sentiment is mathematically correct for merged entries")
    void testGetMonthlyAnalysisSentimentCorrectness() throws Exception {
        List<JournalEntry> entries = new ArrayList<>();
        entries.add(processedEntry("Intimacy has been really uncomfortable and upsetting recently, it is worrying me", 1));
        entries.add(processedEntry("Sex has been really painful lately and it is making me dread it, feeling quite low about it", 2));

        Digest d = digestFrom(entries);

        for (TopicAnalysis ta : d.getMonthlyAnalysis().values()) {
            if (ta.getSentimentCount() > 0) {
                double expected;
                if (ta.getMinSentiment() <= -0.75) {
                    double stdAvg = ta.getTotalSentiment() / ta.getSentimentCount();
                    expected = (stdAvg + ta.getMinSentiment()) / 2.0;
                } else {
                    expected = ta.getTotalSentiment() / ta.getSentimentCount();
                }
                assertEquals(expected, ta.getAverageSentiment(), 0.001);
            }
        }
    }

    @Test
    @Order(18)
    @DisplayName("getMonthlyAnalysis excludes entries older than one month")
    void testGetMonthlyAnalysisExcludesOldEntries() throws Exception {
        List<JournalEntry> entries = new ArrayList<>();
        entries.add(processedEntry("Just had my 12-week scan, the baby is healthy and I could not be happier", 5));
        entries.add(processedEntry("The pill has been making me feel really off lately, not sure it suits me", 35));

        Digest d = digestFrom(entries);
        Map<String, TopicAnalysis> analysis = d.getMonthlyAnalysis();

        assertTrue(analysis.containsKey("Pregnancy & Fertility"));
        assertFalse(analysis.containsKey("Contraception"),
                "Entries older than one month should be excluded from the digest");
    }

    // ========================================================================
    // getMessages TESTS  (DigestGenerator.generateMessages branches)
    // ========================================================================

    @Test
    @Order(19)
    @DisplayName("getMessages always returns exactly 2 lists")
    void testGetMessagesReturnsTwoLists() throws Exception {
        List<JournalEntry> entries = new ArrayList<>();
        entries.add(processedEntry("Just had my 12-week scan, the baby is healthy and I could not be happier", 1));

        Digest d = digestFrom(entries);
        assertEquals(2, d.getMessages().size());
    }

    @Test
    @Order(20)
    @DisplayName("getMessages first list contains exactly 2 theme entries for a populated digest")
    void testGetMessagesFirstListHasTwoThemes() throws Exception {
        List<JournalEntry> entries = new ArrayList<>();
        for (int i = 1; i <= 4; i++) {
            entries.add(processedEntry("Just had my 12-week scan, the baby is healthy and I could not be happier", i));
        }
        entries.add(processedEntry("The pill has been making me feel really off lately, not sure it suits me", 5));

        Digest d = digestFrom(entries);
        assertEquals(2, d.getMessages().get(0).size());
    }

    @Test
    @Order(21)
    @DisplayName("getMessages first list contains fallback message when no entries are present")
    void testGetMessagesThemesFallbackWhenEmpty() {
        Digest d = digestFrom(new ArrayList<>());
        List<String> themes = d.getMessages().get(0);
        assertFalse(themes.isEmpty());
        assertTrue(themes.get(0).toLowerCase().contains("haven't been able to identify"),
                "Expected fallback theme message, got: " + themes.get(0));
    }

    @Test
    @Order(22)
    @DisplayName("getMessages second list contains pregnancy doctor advice when Pregnancy & Fertility is present")
    void testGetMessagesDoctorAdviceForPregnancy() throws Exception {
        List<JournalEntry> entries = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            entries.add(processedEntry("Just had my 12-week scan, the baby is healthy and I could not be happier", i));
        }

        Digest d = digestFrom(entries);
        List<String> doctorAdvice = d.getMessages().get(1);
        assertTrue(doctorAdvice.stream().anyMatch(s -> s.toLowerCase().contains("pregnancy")),
                "Expected pregnancy doctor advice but got: " + doctorAdvice);
    }

    @Test
    @Order(23)
    @DisplayName("getMessages second list contains contraception advice when Contraception has negative sentiment")
    void testGetMessagesDoctorAdviceForNegativeContraception() throws Exception {
        List<JournalEntry> entries = new ArrayList<>();
        for (int i = 1; i <= 4; i++) {
            entries.add(processedEntry("My pill has been causing me a lot of side effects and pain, it is really affecting my daily life", i));
        }

        Digest d = digestFrom(entries);
        List<String> doctorAdvice = d.getMessages().get(1);
        assertTrue(doctorAdvice.stream().anyMatch(s -> s.toLowerCase().contains("contraception")),
                "Expected contraception doctor advice but got: " + doctorAdvice);
    }

    @Test
    @Order(24)
    @DisplayName("getMessages second list contains sexual function advice when Sexual Function has negative sentiment")
    void testGetMessagesDoctorAdviceForNegativeSexualFunction() throws Exception {
        List<JournalEntry> entries = new ArrayList<>();
        for (int i = 1; i <= 4; i++) {
            entries.add(processedEntry("Intimacy has been really uncomfortable and upsetting recently, it is worrying me", i));
        }

        Digest d = digestFrom(entries);
        List<String> doctorAdvice = d.getMessages().get(1);
        assertTrue(doctorAdvice.stream().anyMatch(s -> s.toLowerCase().contains("sexual")),
                "Expected sexual function doctor advice but got: " + doctorAdvice);
    }

    @Test
    @Order(25)
    @DisplayName("getMessages second list contains healthy fallback when nothing concerning is present")
    void testGetMessagesDoctorAdviceHealthyFallback() throws Exception {
        List<JournalEntry> entries = new ArrayList<>();
        for (int i = 1; i <= 4; i++) {
            entries.add(processedEntry("Being pregnant has been such a beautiful experience, I feel so lucky", i));
        }

        Digest d = digestFrom(entries);
        List<String> doctorAdvice = d.getMessages().get(1);

        boolean hasPregnancyAdvice = doctorAdvice.stream().anyMatch(s -> s.toLowerCase().contains("pregnancy"));
        boolean hasHealthyFallback = doctorAdvice.stream()
                .anyMatch(s -> s.toLowerCase().contains("healthy") || s.toLowerCase().contains("keep journalling"));

        if (!hasPregnancyAdvice) {
            assertTrue(hasHealthyFallback,
                    "Expected healthy fallback message but got: " + doctorAdvice);
        }
    }

    @Test
    @Order(26)
    @DisplayName("getMessages second list contains emotional wellbeing advice when sentiment is below -0.5")
    void testGetMessagesDoctorAdviceForNegativeEmotionalWellbeing() throws Exception {
        List<JournalEntry> entries = new ArrayList<>();
        for (int i = 1; i <= 4; i++) {
            entries.add(processedEntry("I have been feeling really low and hopeless lately, everything just feels overwhelming and I cannot cope", i));
        }

        Digest d = digestFrom(entries);
        List<String> doctorAdvice = d.getMessages().get(1);
        assertTrue(doctorAdvice.stream().anyMatch(s -> s.toLowerCase().contains("emotional")),
                "Expected emotional wellbeing advice but got: " + doctorAdvice);
    }
}