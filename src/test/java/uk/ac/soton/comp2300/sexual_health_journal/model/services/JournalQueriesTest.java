package uk.ac.soton.comp2300.sexual_health_journal.model.services;



import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.JournalEntry;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.User;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.Database;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.JournalQueries;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.Encryption;

import javax.crypto.SecretKey;
import java.io.File;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class JournalQueriesTest {

    private static Database db;
    private static JournalQueries journalQueries;
    private static SecretKey testKey;
    private static SecretKey user2Key;
    private static int testUserID;
    private static int user2ID;
    private static final String TEST_DB_PATH = "test_journal_queries_junit.db";
    private static final String TEST_PASSWORD = "testPassword123";

    @BeforeAll
    static void setUp() throws Exception {
        // Clean up any existing test database
        File testDbFile = new File(TEST_DB_PATH);
        if (testDbFile.exists()) {
            testDbFile.delete();
        }

        // Initialize database
        db = new Database(TEST_DB_PATH);
        db.createDatabase();
        journalQueries = new JournalQueries(db);

        // Create test user 1
        String testSalt = Encryption.generateSalt();
        testKey = Encryption.generateKey(TEST_PASSWORD, testSalt);
        String testHash = Encryption.hashPassword(TEST_PASSWORD, testSalt);
        db.executeUpdate("INSERT INTO Users (UserName, Hash, SaltHash, Sex) VALUES (?, ?, ?, ?)",
                "testUser", testHash, testSalt, "prefer not to say");
        User testUser = db.getUser("testUser");
        testUserID = testUser.getUserID();

        // Create test user 2
        String user2Salt = Encryption.generateSalt();
        user2Key = Encryption.generateKey("user2Password", user2Salt);
        String user2Hash = Encryption.hashPassword("user2Password", user2Salt);
        String sex="prefer not to say";
        db.executeUpdate("INSERT INTO Users (UserName, Hash, SaltHash, Sex) VALUES (?, ?, ?, ?)",
                "testUser2", user2Hash, user2Salt, sex);
        User user2 = db.getUser("testUser2");
        user2ID = user2.getUserID();
    }

    @AfterAll
    static void tearDown() {
        File testDbFile = new File(TEST_DB_PATH);
        if (testDbFile.exists()) {
            testDbFile.delete();
        }
    }

    @BeforeEach
    void cleanEntries() throws SQLException {
        // Clean all journal entries before each test
        db.executeUpdate("DELETE FROM JournalEntries");
    }

    // ========================================================================
    // SAVE ENTRY TESTS
    // ========================================================================


    private byte[] generateDummyAnalysis(SecretKey secretKey) {
        Map<String, TopicAnalysis> dummyMap=new HashMap<>();
        TopicAnalysis topicAnalysis=new TopicAnalysis();
        topicAnalysis.update(0.8);
        dummyMap.put("health", topicAnalysis);
        byte[] analysis= AnalysisConverter.serializeAndEncrypt(dummyMap, secretKey);
        return analysis;
    }

    @Test
    @Order(1)
    @DisplayName("Save a new journal entry")
    void testSaveNewEntry() throws Exception {
        byte[] content = Encryption.encrypt(testKey, "My first journal entry");
        byte[] topics = Encryption.encrypt(testKey, "health,wellness");
        Map<String, TopicAnalysis> dummyMap=new HashMap<>();
        TopicAnalysis topicAnalysis=new TopicAnalysis();
        topicAnalysis.update(0.8);
        dummyMap.put("health", topicAnalysis);
        byte[] analysis= AnalysisConverter.serializeAndEncrypt(dummyMap, testKey);
        JournalEntry entry = new JournalEntry(0, testUserID, "2024-01-15", content, topics, analysis);

        journalQueries.saveEntry(entry);

        List<JournalEntry> entries = journalQueries.getAllEntries(testUserID);
        assertEquals(1, entries.size());
        Map<String, TopicAnalysis> retrievedMap=entries.get(0).getAnalysisMap(testKey);
        assertNotNull(retrievedMap);
        assertTrue(retrievedMap.containsKey("health"));
    }

    @Test
    @Order(2)
    @DisplayName("Saved entry content matches original")
    void testSavedEntryContentMatches() throws Exception {
        String originalContent = "Content to verify";
        String originalTopics = "verification,test";

        byte[] content = Encryption.encrypt(testKey, originalContent);
        byte[] topics = Encryption.encrypt(testKey, originalTopics);
        JournalEntry entry = new JournalEntry(0, testUserID, "2024-01-16", content, topics, generateDummyAnalysis(testKey));

        journalQueries.saveEntry(entry);

        List<JournalEntry> entries = journalQueries.getAllEntries(testUserID);
        JournalEntry retrieved = entries.get(0);

        assertEquals(originalContent, retrieved.getContent(testKey));
        assertEquals(originalTopics, retrieved.getTopics(testKey));
    }

    @Test
    @Order(3)
    @DisplayName("Save multiple entries")
    void testSaveMultipleEntries() throws Exception {
        for (int i = 1; i <= 5; i++) {
            byte[] content = Encryption.encrypt(testKey, "Entry " + i);
            byte[] topics = Encryption.encrypt(testKey, "topic" + i);
            JournalEntry entry = new JournalEntry(0, testUserID, "2024-01-" + String.format("%02d", i), content, topics,generateDummyAnalysis(testKey));
            journalQueries.saveEntry(entry);
        }

        List<JournalEntry> entries = journalQueries.getAllEntries(testUserID);
        assertEquals(5, entries.size());
    }

    @Test
    @Order(4)
    @DisplayName("Save entry with special characters")
    void testSaveEntryWithSpecialCharacters() throws Exception {
        String specialContent = "Content with \"quotes\", 'apostrophes', <tags>, & symbols; -- SQL";

        byte[] content = Encryption.encrypt(testKey, specialContent);
        byte[] topics = Encryption.encrypt(testKey, "special");
        JournalEntry entry = new JournalEntry(0, testUserID, "2024-01-20", content, topics, generateDummyAnalysis(testKey));

        journalQueries.saveEntry(entry);

        List<JournalEntry> entries = journalQueries.getAllEntries(testUserID);
        assertEquals(specialContent, entries.get(0).getContent(testKey));
    }

    @Test
    @Order(5)
    @DisplayName("Save entry with Unicode content")
    void testSaveEntryWithUnicode() throws Exception {
        String unicodeContent = "日本語テスト 🎉 émoji тест العربية";

        byte[] content = Encryption.encrypt(testKey, unicodeContent);
        byte[] topics = Encryption.encrypt(testKey, "unicode");
        JournalEntry entry = new JournalEntry(0, testUserID, "2024-01-21", content, topics, generateDummyAnalysis(testKey));

        journalQueries.saveEntry(entry);

        List<JournalEntry> entries = journalQueries.getAllEntries(testUserID);
        assertEquals(unicodeContent, entries.get(0).getContent(testKey));
    }

    @Test
    @Order(6)
    @DisplayName("Save entry with long content")
    void testSaveEntryWithLongContent() throws Exception {
        String longContent = "A".repeat(10000);

        byte[] content = Encryption.encrypt(testKey, longContent);
        byte[] topics = Encryption.encrypt(testKey, "long");
        JournalEntry entry = new JournalEntry(0, testUserID, "2024-01-22", content, topics, generateDummyAnalysis(testKey));

        journalQueries.saveEntry(entry);

        List<JournalEntry> entries = journalQueries.getAllEntries(testUserID);
        assertEquals(longContent, entries.get(0).getContent(testKey));
    }

    @Test
    @Order(7)
    @DisplayName("Save entry with newlines and formatting")
    void testSaveEntryWithNewlines() throws Exception {
        String formattedContent = "Line 1\nLine 2\n\tIndented\r\nWindows line";

        byte[] content = Encryption.encrypt(testKey, formattedContent);
        byte[] topics = Encryption.encrypt(testKey, "formatted");
        JournalEntry entry = new JournalEntry(0, testUserID, "2024-01-23", content, topics, generateDummyAnalysis(testKey));

        journalQueries.saveEntry(entry);

        List<JournalEntry> entries = journalQueries.getAllEntries(testUserID);
        assertEquals(formattedContent, entries.get(0).getContent(testKey));
    }

    @Test
    @Order(8)
    @DisplayName("Save entry with empty content")
    void testSaveEntryWithEmptyContent() throws Exception {
        byte[] content = Encryption.encrypt(testKey, "");
        byte[] topics = Encryption.encrypt(testKey, "empty");
        JournalEntry entry = new JournalEntry(0, testUserID, "2024-01-24", content, topics, generateDummyAnalysis(testKey));

        journalQueries.saveEntry(entry);

        List<JournalEntry> entries = journalQueries.getAllEntries(testUserID);
        assertEquals(1, entries.size());
        assertEquals("", entries.get(0).getContent(testKey));
    }

    // ========================================================================
    // GET ENTRY TESTS
    // ========================================================================

    @Test
    @Order(9)
    @DisplayName("Get existing entry with analysis by ID")
    void testGetExistingEntry() throws Exception {
        byte[] content = Encryption.encrypt(testKey, "Entry to retrieve");
        byte[] topics = Encryption.encrypt(testKey, "retrieve");
        Map<String, TopicAnalysis> dummyMap = new HashMap<>();
        dummyMap.put("General", new TopicAnalysis());
        byte[] analysis=AnalysisConverter.serializeAndEncrypt(dummyMap, testKey);
        JournalEntry entry = new JournalEntry(0, testUserID, "2024-02-01", content, topics, analysis);
        journalQueries.saveEntry(entry);

        List<JournalEntry> entries = journalQueries.getAllEntries(testUserID);
        int entryId = entries.get(0).getJournalID();

        JournalEntry retrieved = journalQueries.getEntry(entryId);

        assertNotNull(retrieved);
        assertEquals(entryId, retrieved.getJournalID());
        assertEquals(testUserID, retrieved.getUserID());
        assertEquals("2024-02-01", retrieved.getDate());
    }

    @Test
    @Order(10)
    @DisplayName("Get non-existent entry throws exception")
    void testGetNonExistentEntry() {
        Exception exception = assertThrows(Exception.class, () -> {
            journalQueries.getEntry(99999);
        });

        assertEquals("Journal doesn't exist", exception.getMessage());
    }

    @Test
    @Order(11)
    @DisplayName("Get entry with negative ID throws exception")
    void testGetEntryWithNegativeId() {
        Exception exception = assertThrows(Exception.class, () -> {
            journalQueries.getEntry(-1);
        });

        assertEquals("Journal doesn't exist", exception.getMessage());
    }

    @Test
    @Order(12)
    @DisplayName("Get entry with zero ID throws exception")
    void testGetEntryWithZeroId() {
        Exception exception = assertThrows(Exception.class, () -> {
            journalQueries.getEntry(0);
        });

        assertEquals("Journal doesn't exist", exception.getMessage());
    }

    @Test
    @Order(13)
    @DisplayName("Get entry content can be decrypted")
    void testGetEntryContentDecryption() throws Exception {
        String originalContent = "Decryption test content";
        String originalTopics = "decryption,test";

        byte[] content = Encryption.encrypt(testKey, originalContent);
        byte[] topics = Encryption.encrypt(testKey, originalTopics);
        JournalEntry entry = new JournalEntry(0, testUserID, "2024-02-02", content, topics, generateDummyAnalysis(testKey));
        journalQueries.saveEntry(entry);

        List<JournalEntry> entries = journalQueries.getAllEntries(testUserID);
        JournalEntry retrieved = journalQueries.getEntry(entries.get(0).getJournalID());

        assertEquals(originalContent, retrieved.getContent(testKey));
        assertEquals(originalTopics, retrieved.getTopics(testKey));
    }

    // ========================================================================
    // DELETE ENTRY TESTS
    // ========================================================================

    @Test
    @Order(14)
    @DisplayName("Delete existing entry")
    void testDeleteExistingEntry() throws Exception {
        byte[] content = Encryption.encrypt(testKey, "Entry to delete");
        byte[] topics = Encryption.encrypt(testKey, "delete");
        JournalEntry entry = new JournalEntry(0, testUserID, "2024-03-01", content, topics, generateDummyAnalysis(testKey));
        journalQueries.saveEntry(entry);

        List<JournalEntry> entriesBefore = journalQueries.getAllEntries(testUserID);
        assertEquals(1, entriesBefore.size());

        journalQueries.removeJournalEntry(testUserID, "2024-03-01");

        List<JournalEntry> entriesAfter = journalQueries.getAllEntries(testUserID);
        assertEquals(0, entriesAfter.size());
    }

    @Test
    @Order(15)
    @DisplayName("Delete non-existent entry doesn't affect entries")
    void testDeleteNonExistentEntry() throws Exception {
        byte[] content = Encryption.encrypt(testKey, "Existing entry");
        byte[] topics = Encryption.encrypt(testKey, "test");
        JournalEntry entry = new JournalEntry(0, testUserID, "2024-03-02", content, topics, generateDummyAnalysis(testKey));
        journalQueries.saveEntry(entry);

        int countBefore = journalQueries.getAllEntries(testUserID).size();

        journalQueries.removeJournalEntry(testUserID, "1999-01-01");

        int countAfter = journalQueries.getAllEntries(testUserID).size();
        assertEquals(countBefore, countAfter);
    }

    @Test
    @Order(16)
    @DisplayName("Delete with negative user ID doesn't affect entries")
    void testDeleteWithNegativeUserId() throws Exception {
        byte[] content = Encryption.encrypt(testKey, "Entry");
        byte[] topics = Encryption.encrypt(testKey, "test");
        JournalEntry entry = new JournalEntry(0, testUserID, "2024-03-03", content, topics, generateDummyAnalysis(testKey));
        journalQueries.saveEntry(entry);

        int countBefore = journalQueries.getAllEntries(testUserID).size();

        journalQueries.removeJournalEntry(-1, "2024-03-03");

        int countAfter = journalQueries.getAllEntries(testUserID).size();
        assertEquals(countBefore, countAfter);
    }

    @Test
    @Order(17)
    @DisplayName("Delete doesn't affect other entries")
    void testDeleteDoesntAffectOtherEntries() throws Exception {
        for (int i = 1; i <= 3; i++) {
            byte[] content = Encryption.encrypt(testKey, "Entry " + i);
            byte[] topics = Encryption.encrypt(testKey, "topic" + i);
            JournalEntry entry = new JournalEntry(0, testUserID, "2024-03-0" + i, content, topics, generateDummyAnalysis(testKey));
            journalQueries.saveEntry(entry);
        }

        List<JournalEntry> entriesBefore = journalQueries.getAllEntries(testUserID);
        assertEquals(3, entriesBefore.size());

        journalQueries.removeJournalEntry(testUserID, "2024-03-02");

        List<JournalEntry> entriesAfter = journalQueries.getAllEntries(testUserID);
        assertEquals(2, entriesAfter.size());

        boolean has03_01 = false;
        boolean has03_02 = false;
        boolean has03_03 = false;
        for (JournalEntry e : entriesAfter) {
            if (e.getDate().equals("2024-03-01")) has03_01 = true;
            if (e.getDate().equals("2024-03-02")) has03_02 = true;
            if (e.getDate().equals("2024-03-03")) has03_03 = true;
        }

        assertTrue(has03_01);
        assertFalse(has03_02);
        assertTrue(has03_03);
    }

    @Test
    @Order(18)
    @DisplayName("Delete then get throws exception")
    void testDeleteThenGetThrowsException() throws Exception {
        byte[] content = Encryption.encrypt(testKey, "Entry to delete and get");
        byte[] topics = Encryption.encrypt(testKey, "delete");
        JournalEntry entry = new JournalEntry(0, testUserID, "2024-03-10", content, topics, generateDummyAnalysis(testKey));
        journalQueries.saveEntry(entry);

        List<JournalEntry> entries = journalQueries.getAllEntries(testUserID);
        int entryId = entries.get(0).getJournalID();

        journalQueries.removeJournalEntry(testUserID, "2024-03-10");

        Exception exception = assertThrows(Exception.class, () -> {
            journalQueries.getEntry(entryId);
        });

        assertEquals("Journal doesn't exist", exception.getMessage());
    }

    // ========================================================================
    // GET ALL ENTRIES TESTS
    // ========================================================================

    @Test
    @Order(19)
    @DisplayName("Get all entries for user")
    void testGetAllEntriesForUser() throws Exception {
        for (int i = 1; i <= 5; i++) {
            byte[] content = Encryption.encrypt(testKey, "Entry " + i);
            byte[] topics = Encryption.encrypt(testKey, "topic" + i);
            JournalEntry entry = new JournalEntry(0, testUserID, "2024-04-" + String.format("%02d", i), content, topics, generateDummyAnalysis(testKey));
            journalQueries.saveEntry(entry);
        }

        List<JournalEntry> entries = journalQueries.getAllEntries(testUserID);
        assertEquals(5, entries.size());
    }

    @Test
    @Order(20)
    @DisplayName("Get all entries returns empty list for user with no entries")
    void testGetAllEntriesEmptyList() throws Exception {
        List<JournalEntry> entries = journalQueries.getAllEntries(testUserID);
        assertNotNull(entries);
        assertTrue(entries.isEmpty());
    }

    @Test
    @Order(21)
    @DisplayName("Get all entries for non-existent user returns empty list")
    void testGetAllEntriesNonExistentUser() throws Exception {
        List<JournalEntry> entries = journalQueries.getAllEntries(99999);
        assertNotNull(entries);
        assertTrue(entries.isEmpty());
    }

    @Test
    @Order(22)
    @DisplayName("Get all entries for negative user ID returns empty list")
    void testGetAllEntriesNegativeUserId() throws Exception {
        List<JournalEntry> entries = journalQueries.getAllEntries(-1);
        assertNotNull(entries);
        assertTrue(entries.isEmpty());
    }

    @Test
    @Order(23)
    @DisplayName("Get all entries ordered by date DESC")
    void testGetAllEntriesOrderedByDateDesc() throws Exception {
        String[] dates = {"2024-04-01", "2024-04-15", "2024-04-10", "2024-04-05", "2024-04-20"};
        for (String date : dates) {
            byte[] content = Encryption.encrypt(testKey, "Entry for " + date);
            byte[] topics = Encryption.encrypt(testKey, "date");
            JournalEntry entry = new JournalEntry(0, testUserID, date, content, topics, generateDummyAnalysis(testKey));
            journalQueries.saveEntry(entry);
        }

        List<JournalEntry> entries = journalQueries.getAllEntries(testUserID);

        // Verify descending order
        for (int i = 0; i < entries.size() - 1; i++) {
            String date1 = entries.get(i).getDate();
            String date2 = entries.get(i + 1).getDate();
            assertTrue(date1.compareTo(date2) >= 0,
                    "Entries should be ordered by date DESC: " + date1 + " should be >= " + date2);
        }
    }

    @Test
    @Order(24)
    @DisplayName("Get all entries only returns entries for specified user")
    void testGetAllEntriesOnlyForSpecifiedUser() throws Exception {
        // Create entries for user 1
        for (int i = 1; i <= 3; i++) {
            byte[] content = Encryption.encrypt(testKey, "User1 Entry " + i);
            byte[] topics = Encryption.encrypt(testKey, "user1");
            JournalEntry entry = new JournalEntry(0, testUserID, "2024-05-0" + i, content, topics, generateDummyAnalysis(testKey));
            journalQueries.saveEntry(entry);
        }

        // Create entries for user 2
        for (int i = 1; i <= 2; i++) {
            byte[] content = Encryption.encrypt(user2Key, "User2 Entry " + i);
            byte[] topics = Encryption.encrypt(user2Key, "user2");
            JournalEntry entry = new JournalEntry(0, user2ID, "2024-05-1" + i, content, topics, generateDummyAnalysis(testKey));
            journalQueries.saveEntry(entry);
        }

        List<JournalEntry> user1Entries = journalQueries.getAllEntries(testUserID);
        List<JournalEntry> user2Entries = journalQueries.getAllEntries(user2ID);

        assertEquals(3, user1Entries.size());
        assertEquals(2, user2Entries.size());

        // Verify all entries belong to correct user
        for (JournalEntry e : user1Entries) {
            assertEquals(testUserID, e.getUserID());
        }
        for (JournalEntry e : user2Entries) {
            assertEquals(user2ID, e.getUserID());
        }
    }

    // ========================================================================
    // REMOVE JOURNAL ENTRY TESTS
    // ========================================================================

    @Test
    @Order(25)
    @DisplayName("Remove entry by user ID and date")
    void testRemoveEntryByUserIdAndDate() throws Exception {
        byte[] content = Encryption.encrypt(testKey, "Entry to remove");
        byte[] topics = Encryption.encrypt(testKey, "remove");
        JournalEntry entry = new JournalEntry(0, testUserID, "2024-06-15", content, topics, generateDummyAnalysis(testKey));
        journalQueries.saveEntry(entry);

        List<JournalEntry> entriesBefore = journalQueries.getAllEntries(testUserID);
        assertEquals(1, entriesBefore.size());

        journalQueries.removeJournalEntry(testUserID, "2024-06-15");

        List<JournalEntry> entriesAfter = journalQueries.getAllEntries(testUserID);
        assertEquals(0, entriesAfter.size());
    }

    @Test
    @Order(26)
    @DisplayName("Remove doesn't affect other entries")
    void testRemoveDoesntAffectOtherEntries() throws Exception {
        String[] dates = {"2024-06-01", "2024-06-02", "2024-06-03"};
        for (String date : dates) {
            byte[] content = Encryption.encrypt(testKey, "Entry for " + date);
            byte[] topics = Encryption.encrypt(testKey, "test");
            JournalEntry entry = new JournalEntry(0, testUserID, date, content, topics, generateDummyAnalysis(testKey));
            journalQueries.saveEntry(entry);
        }

        journalQueries.removeJournalEntry(testUserID, "2024-06-02");

        List<JournalEntry> remaining = journalQueries.getAllEntries(testUserID);
        assertEquals(2, remaining.size());

        boolean has06_01 = false;
        boolean has06_02 = false;
        boolean has06_03 = false;
        for (JournalEntry e : remaining) {
            if (e.getDate().equals("2024-06-01")) has06_01 = true;
            if (e.getDate().equals("2024-06-02")) has06_02 = true;
            if (e.getDate().equals("2024-06-03")) has06_03 = true;
        }

        assertTrue(has06_01);
        assertFalse(has06_02);
        assertTrue(has06_03);
    }

    @Test
    @Order(27)
    @DisplayName("Remove doesn't affect other user's entries with same date")
    void testRemoveDoesntAffectOtherUsersEntries() throws Exception {
        // Create entry for user 1
        byte[] content1 = Encryption.encrypt(testKey, "User1 entry");
        byte[] topics1 = Encryption.encrypt(testKey, "user1");
        JournalEntry entry1 = new JournalEntry(0, testUserID, "2024-06-10", content1, topics1, generateDummyAnalysis(testKey));
        journalQueries.saveEntry(entry1);

        // Create entry for user 2 with same date
        byte[] content2 = Encryption.encrypt(user2Key, "User2 entry");
        byte[] topics2 = Encryption.encrypt(user2Key, "user2");
        JournalEntry entry2 = new JournalEntry(0, user2ID, "2024-06-10", content2, topics2, generateDummyAnalysis(testKey));
        journalQueries.saveEntry(entry2);

        // Remove user 1's entry
        journalQueries.removeJournalEntry(testUserID, "2024-06-10");

        // Verify user 2's entry still exists
        List<JournalEntry> user2Entries = journalQueries.getAllEntries(user2ID);
        assertEquals(1, user2Entries.size());
        assertEquals("2024-06-10", user2Entries.get(0).getDate());
    }

    @Test
    @Order(28)
    @DisplayName("Remove with non-existent date doesn't affect entries")
    void testRemoveNonExistentDate() throws Exception {
        byte[] content = Encryption.encrypt(testKey, "Existing entry");
        byte[] topics = Encryption.encrypt(testKey, "test");
        JournalEntry entry = new JournalEntry(0, testUserID, "2024-06-20", content, topics, generateDummyAnalysis(testKey));
        journalQueries.saveEntry(entry);

        int countBefore = journalQueries.getAllEntries(testUserID).size();

        journalQueries.removeJournalEntry(testUserID, "1999-01-01");

        int countAfter = journalQueries.getAllEntries(testUserID).size();
        assertEquals(countBefore, countAfter);
    }

    @Test
    @Order(29)
    @DisplayName("Remove with non-existent user ID doesn't affect entries")
    void testRemoveNonExistentUserId() throws Exception {
        byte[] content = Encryption.encrypt(testKey, "Existing entry");
        byte[] topics = Encryption.encrypt(testKey, "test");
        JournalEntry entry = new JournalEntry(0, testUserID, "2024-06-21", content, topics, generateDummyAnalysis(testKey));
        journalQueries.saveEntry(entry);

        int countBefore = journalQueries.getAllEntries(testUserID).size();

        journalQueries.removeJournalEntry(99999, "2024-06-21");

        int countAfter = journalQueries.getAllEntries(testUserID).size();
        assertEquals(countBefore, countAfter);
    }

    @Test
    @Order(30)
    @DisplayName("Remove with ISO date format including time")
    void testRemoveWithIsoDateFormat() throws Exception {
        byte[] content = Encryption.encrypt(testKey, "Entry with time");
        byte[] topics = Encryption.encrypt(testKey, "time");
        JournalEntry entry = new JournalEntry(0, testUserID, "2024-06-25T14:30:00", content, topics, generateDummyAnalysis(testKey));
        journalQueries.saveEntry(entry);

        journalQueries.removeJournalEntry(testUserID, "2024-06-25T14:30:00");

        List<JournalEntry> entries = journalQueries.getAllEntries(testUserID);
        boolean entryExists = entries.stream()
                .anyMatch(e -> e.getDate().equals("2024-06-25T14:30:00"));
        assertFalse(entryExists);
    }

    @Test
    @Order(31)
    @DisplayName("Remove with negative user ID doesn't affect entries")
    void testRemoveWithNegativeUserId() throws Exception {
        byte[] content = Encryption.encrypt(testKey, "Entry");
        byte[] topics = Encryption.encrypt(testKey, "test");
        JournalEntry entry = new JournalEntry(0, testUserID, "2024-06-26", content, topics, generateDummyAnalysis(testKey));
        journalQueries.saveEntry(entry);

        int countBefore = journalQueries.getAllEntries(testUserID).size();

        journalQueries.removeJournalEntry(-1, "2024-06-26");

        int countAfter = journalQueries.getAllEntries(testUserID).size();
        assertEquals(countBefore, countAfter);
    }

    @Test
    @Order(32)
    @DisplayName("Remove with empty date string doesn't affect entries")
    void testRemoveWithEmptyDateString() throws Exception {
        byte[] content = Encryption.encrypt(testKey, "Entry");
        byte[] topics = Encryption.encrypt(testKey, "test");
        JournalEntry entry = new JournalEntry(0, testUserID, "2024-06-27", content, topics, generateDummyAnalysis(testKey));
        journalQueries.saveEntry(entry);

        int countBefore = journalQueries.getAllEntries(testUserID).size();

        journalQueries.removeJournalEntry(testUserID, "");

        int countAfter = journalQueries.getAllEntries(testUserID).size();
        assertEquals(countBefore, countAfter);
    }

    // ========================================================================
    // SQL INJECTION TESTS
    // ========================================================================

    @Test
    @Order(33)
    @DisplayName("SQL injection prevention in date parameter for remove")
    void testSqlInjectionPreventionInRemoveDate() throws Exception {
        byte[] content = Encryption.encrypt(testKey, "Entry");
        byte[] topics = Encryption.encrypt(testKey, "test");
        JournalEntry entry = new JournalEntry(0, testUserID, "2024-07-01", content, topics, generateDummyAnalysis(testKey));
        journalQueries.saveEntry(entry);

        int countBefore = journalQueries.getAllEntries(testUserID).size();

        // Attempt SQL injection
        journalQueries.removeJournalEntry(testUserID, "2024-07-01'; DROP TABLE JournalEntries; --");

        // Verify table still exists and entry count unchanged
        int countAfter = journalQueries.getAllEntries(testUserID).size();
        assertEquals(countBefore, countAfter);
    }

    @Test
    @Order(34)
    @DisplayName("SQL injection prevention via malicious date in save")
    void testSqlInjectionPreventionInSaveDate() throws Exception {
        String maliciousDate = "2024-07-02'; DELETE FROM JournalEntries WHERE '1'='1";

        byte[] content = Encryption.encrypt(testKey, "Injection test");
        byte[] topics = Encryption.encrypt(testKey, "injection");
        JournalEntry entry = new JournalEntry(0, testUserID, maliciousDate, content, topics, generateDummyAnalysis(testKey));
        journalQueries.saveEntry(entry);

        // Add another entry to verify no deletion occurred
        byte[] content2 = Encryption.encrypt(testKey, "Safe entry");
        byte[] topics2 = Encryption.encrypt(testKey, "safe");
        JournalEntry entry2 = new JournalEntry(0, testUserID, "2024-07-03", content2, topics2, generateDummyAnalysis(testKey));
        journalQueries.saveEntry(entry2);

        List<JournalEntry> entries = journalQueries.getAllEntries(testUserID);
        assertEquals(2, entries.size());
    }

    @Test
    @Order(35)
    @DisplayName("SQL injection prevention in content")
    void testSqlInjectionPreventionInContent() throws Exception {
        String maliciousContent = "'; DROP TABLE JournalEntries; --";

        byte[] content = Encryption.encrypt(testKey, maliciousContent);
        byte[] topics = Encryption.encrypt(testKey, "injection");
        JournalEntry entry = new JournalEntry(0, testUserID, "2024-07-04", content, topics, generateDummyAnalysis(testKey));
        journalQueries.saveEntry(entry);

        List<JournalEntry> entries = journalQueries.getAllEntries(testUserID);
        assertEquals(1, entries.size());
        assertEquals(maliciousContent, entries.get(0).getContent(testKey));
    }

    // ========================================================================
    // JOURNAL ID TESTS
    // ========================================================================

    @Test
    @Order(36)
    @DisplayName("New entries get unique auto-incremented IDs")
    void testAutoIncrementedIds() throws Exception {
        for (int i = 1; i <= 3; i++) {
            byte[] content = Encryption.encrypt(testKey, "Entry " + i);
            byte[] topics = Encryption.encrypt(testKey, "id");
            JournalEntry entry = new JournalEntry(0, testUserID, "2024-08-0" + i, content, topics, generateDummyAnalysis(testKey));
            journalQueries.saveEntry(entry);
        }

        List<JournalEntry> entries = journalQueries.getAllEntries(testUserID);

        // Get all IDs
        int[] ids = entries.stream().mapToInt(JournalEntry::getJournalID).toArray();

        // Verify all IDs are unique
        for (int i = 0; i < ids.length; i++) {
            for (int j = i + 1; j < ids.length; j++) {
                assertNotEquals(ids[i], ids[j], "Journal IDs should be unique");
            }
        }
    }

    @Test
    @Order(37)
    @DisplayName("Journal ID persists after retrieval")
    void testJournalIdPersistsAfterRetrieval() throws Exception {
        byte[] content = Encryption.encrypt(testKey, "Persistence test");
        byte[] topics = Encryption.encrypt(testKey, "persist");
        JournalEntry entry = new JournalEntry(0, testUserID, "2024-08-10", content, topics, generateDummyAnalysis(testKey));
        journalQueries.saveEntry(entry);

        List<JournalEntry> entries = journalQueries.getAllEntries(testUserID);
        int originalId = entries.get(0).getJournalID();

        JournalEntry retrieved = journalQueries.getEntry(originalId);

        assertEquals(originalId, retrieved.getJournalID());
    }

    @Test
    @Order(38)
    @DisplayName("Deleted ID is not reused")
    void testDeletedIdNotReused() throws Exception {
        // Create and delete an entry
        byte[] content1 = Encryption.encrypt(testKey, "Entry to delete");
        byte[] topics1 = Encryption.encrypt(testKey, "delete");
        JournalEntry entry1 = new JournalEntry(0, testUserID, "2024-08-15", content1, topics1, generateDummyAnalysis(testKey));
        journalQueries.saveEntry(entry1);

        List<JournalEntry> entries1 = journalQueries.getAllEntries(testUserID);
        int deletedId = entries1.get(0).getJournalID();
        journalQueries.removeJournalEntry(testUserID, "2024-08-15");

        // Create a new entry
        byte[] content2 = Encryption.encrypt(testKey, "New entry");
        byte[] topics2 = Encryption.encrypt(testKey, "new");
        JournalEntry entry2 = new JournalEntry(0, testUserID, "2024-08-16", content2, topics2, generateDummyAnalysis(testKey));
        journalQueries.saveEntry(entry2);

        List<JournalEntry> entries2 = journalQueries.getAllEntries(testUserID);
        int newId = entries2.get(0).getJournalID();

        assertNotEquals(deletedId, newId, "Deleted ID should not be reused");
        assertTrue(newId > deletedId, "New ID should be greater than deleted ID");
    }

    // ========================================================================
    // MULTI-USER ISOLATION TESTS
    // ========================================================================

    @Test
    @Order(39)
    @DisplayName("Users can only see their own entries")
    void testUserIsolation() throws Exception {
        // Create entries for user 1
        for (int i = 1; i <= 3; i++) {
            byte[] content = Encryption.encrypt(testKey, "User1 Entry " + i);
            byte[] topics = Encryption.encrypt(testKey, "user1");
            JournalEntry entry = new JournalEntry(0, testUserID, "2024-09-0" + i, content, topics, generateDummyAnalysis(testKey));
            journalQueries.saveEntry(entry);
        }

        // Create entries for user 2
        for (int i = 1; i <= 2; i++) {
            byte[] content = Encryption.encrypt(user2Key, "User2 Entry " + i);
            byte[] topics = Encryption.encrypt(user2Key, "user2");
            JournalEntry entry = new JournalEntry(0, user2ID, "2024-09-1" + i, content, topics, generateDummyAnalysis(testKey));
            journalQueries.saveEntry(entry);
        }

        List<JournalEntry> user1Entries = journalQueries.getAllEntries(testUserID);
        List<JournalEntry> user2Entries = journalQueries.getAllEntries(user2ID);

        assertEquals(3, user1Entries.size());
        assertEquals(2, user2Entries.size());

        // Verify no cross-contamination
        for (JournalEntry e : user1Entries) {
            assertEquals(testUserID, e.getUserID());
        }
        for (JournalEntry e : user2Entries) {
            assertEquals(user2ID, e.getUserID());
        }
    }

    @Test
    @Order(40)
    @DisplayName("User cannot decrypt other user's entries")
    void testCrossUserDecryptionFails() throws Exception {
        byte[] content = Encryption.encrypt(user2Key, "User2 secret content");
        byte[] topics = Encryption.encrypt(user2Key, "secret");
        JournalEntry entry = new JournalEntry(0, user2ID, "2024-09-20", content, topics, generateDummyAnalysis(testKey));
        journalQueries.saveEntry(entry);

        List<JournalEntry> user2Entries = journalQueries.getAllEntries(user2ID);
        JournalEntry user2Entry = user2Entries.get(0);

        // Attempt to decrypt with wrong key
        assertThrows(Exception.class, () -> {
            user2Entry.getContent(testKey);
        });
    }

    // ========================================================================
    // INTEGRATION TESTS
    // ========================================================================

    @Test
    @Order(41)
    @DisplayName("Full CRUD cycle")
    void testFullCrudCycle() throws Exception {
        // CREATE
        byte[] content = Encryption.encrypt(testKey, "CRUD test content");
        byte[] topics = Encryption.encrypt(testKey, "crud");
        JournalEntry entry = new JournalEntry(0, testUserID, "2024-10-01", content, topics, generateDummyAnalysis(testKey));
        journalQueries.saveEntry(entry);

        // READ
        List<JournalEntry> entries = journalQueries.getAllEntries(testUserID);
        assertEquals(1, entries.size());
        int entryId = entries.get(0).getJournalID();

        JournalEntry retrieved = journalQueries.getEntry(entryId);
        assertEquals("CRUD test content", retrieved.getContent(testKey));

        // DELETE
        journalQueries.removeJournalEntry(testUserID, "2024-10-01");

        // Verify deleted
        Exception exception = assertThrows(Exception.class, () -> {
            journalQueries.getEntry(entryId);
        });
        assertEquals("Journal doesn't exist", exception.getMessage());

        List<JournalEntry> afterDelete = journalQueries.getAllEntries(testUserID);
        assertEquals(0, afterDelete.size());
    }

    @Test
    @Order(42)
    @DisplayName("Save and getAllEntries consistency")
    void testSaveAndGetAllConsistency() throws Exception {
        int numEntries = 10;

        for (int i = 1; i <= numEntries; i++) {
            byte[] content = Encryption.encrypt(testKey, "Consistency Entry " + i);
            byte[] topics = Encryption.encrypt(testKey, "consistency");
            JournalEntry entry = new JournalEntry(0, testUserID, "2024-10-" + String.format("%02d", i), content, topics, generateDummyAnalysis(testKey));
            journalQueries.saveEntry(entry);
        }

        List<JournalEntry> entries = journalQueries.getAllEntries(testUserID);
        assertEquals(numEntries, entries.size());
    }

    @Test
    @Order(43)
    @DisplayName("Delete and getAllEntries consistency")
    void testDeleteAndGetAllConsistency() throws Exception {
        // Create 5 entries
        for (int i = 1; i <= 5; i++) {
            byte[] content = Encryption.encrypt(testKey, "Entry " + i);
            byte[] topics = Encryption.encrypt(testKey, "delete");
            JournalEntry entry = new JournalEntry(0, testUserID, "2024-10-2" + i, content, topics, generateDummyAnalysis(testKey));
            journalQueries.saveEntry(entry);
        }

        List<JournalEntry> entriesBefore = journalQueries.getAllEntries(testUserID);
        assertEquals(5, entriesBefore.size());

        // Delete first entry by its date
        journalQueries.removeJournalEntry(testUserID, entriesBefore.get(0).getDate());

        List<JournalEntry> entriesAfter = journalQueries.getAllEntries(testUserID);
        assertEquals(4, entriesAfter.size());
    }

    @Test
    @Order(44)
    @DisplayName("Remove and getAllEntries consistency")
    void testRemoveAndGetAllConsistency() throws Exception {
        // Create 5 entries
        String[] dates = {"2024-11-01", "2024-11-02", "2024-11-03", "2024-11-04", "2024-11-05"};
        for (String date : dates) {
            byte[] content = Encryption.encrypt(testKey, "Entry for " + date);
            byte[] topics = Encryption.encrypt(testKey, "remove");
            JournalEntry entry = new JournalEntry(0, testUserID, date, content, topics, generateDummyAnalysis(testKey));
            journalQueries.saveEntry(entry);
        }

        assertEquals(5, journalQueries.getAllEntries(testUserID).size());

        // Remove by date
        journalQueries.removeJournalEntry(testUserID, "2024-11-03");

        assertEquals(4, journalQueries.getAllEntries(testUserID).size());

        // Verify correct entry was removed
        List<JournalEntry> remaining = journalQueries.getAllEntries(testUserID);
        boolean removedEntryExists = remaining.stream()
                .anyMatch(e -> e.getDate().equals("2024-11-03"));
        assertFalse(removedEntryExists);
    }

    @Test
    @Order(45)
    @DisplayName("Different date formats are preserved")
    void testDifferentDateFormatsPreserved() throws Exception {
        String[] dateFormats = {
                "2024-12-01",
                "2024-12-02T10:30:00",
                "2024-12-03T15:45:30.123",
                "12/04/2024",
                "December 5, 2024"
        };

        for (String date : dateFormats) {
            byte[] content = Encryption.encrypt(testKey, "Entry for " + date);
            byte[] topics = Encryption.encrypt(testKey, "date");
            JournalEntry entry = new JournalEntry(0, testUserID, date, content, topics, generateDummyAnalysis(testKey));
            journalQueries.saveEntry(entry);
        }

        List<JournalEntry> entries = journalQueries.getAllEntries(testUserID);
        assertEquals(dateFormats.length, entries.size());

        // Verify each date format is preserved
        for (String expectedDate : dateFormats) {
            boolean found = entries.stream()
                    .anyMatch(e -> e.getDate().equals(expectedDate));
            assertTrue(found, "Date format should be preserved: " + expectedDate);
        }
    }

    @ParameterizedTest
    @Order(46)
    @DisplayName("Partition Testing: Journal Content Length")
    @ValueSource(ints = {5, 250, 5005})
    void testContentLengthPartitions(int length) throws Exception {
        String testContent = "a".repeat(length);
        byte[] encryptedContent = Encryption.encrypt(testKey, testContent);
        byte[] encryptedTopics = Encryption.encrypt(testKey, "partition-test");
        JournalEntry entry = new JournalEntry(0, testUserID, "2024-12-10",
                encryptedContent, encryptedTopics, generateDummyAnalysis(testKey));

        assertDoesNotThrow(() -> journalQueries.saveEntry(entry),
                "Database should handle partition of size " + length);

        List<JournalEntry> retrieved = journalQueries.getAllEntries(testUserID);
        assertEquals(testContent, retrieved.get(0).getContent(testKey),
                "Retrieved content length should match partition input: " + length);
    }
}