//package uk.ac.soton.comp2300.sexual_health_journal.model.services;
//
//import org.junit.jupiter.api.*;
//import uk.ac.soton.comp2300.sexual_health_journal.model.data.*;
//import uk.ac.soton.comp2300.sexual_health_journal.model.database.Database;
//import uk.ac.soton.comp2300.sexual_health_journal.model.services.Encryption;
//
//import javax.crypto.SecretKey;
//import java.io.File;
//import java.sql.Connection;
//import java.sql.SQLException;
//import java.sql.Statement;
//import java.util.List;
//import java.util.function.BooleanSupplier;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
//public class DatabaseTest {
//
//    private static Database db;
//    private static SecretKey testKey;
//    private static SecretKey user2Key;
//    private static int testUserID;
//    private static int user2ID;
//    private static final String TEST_DB_PATH = "test_database_junit.db";
//    private static final String TEST_PASSWORD = "testPassword123";
//
//    @BeforeAll
//    static void setUp() throws Exception {
//        // Clean up any existing test database
//        File testDbFile = new File(TEST_DB_PATH);
//        if (testDbFile.exists()) {
//            testDbFile.delete();
//        }
//
//        // Initialize database
//        db = new Database(TEST_DB_PATH);
//        db.createDatabase();
//
//        // Create test user 1
//        String testSalt = Encryption.generateSalt();
//        testKey = Encryption.generateKey(TEST_PASSWORD, testSalt);
//        String testHash = Encryption.hashPassword(TEST_PASSWORD, testSalt);
//        db.executeUpdate("INSERT INTO Users (UserName, Hash, SaltHash) VALUES (?, ?, ?)",
//                "testUser", testHash, testSalt);
//        User testUser = db.getUser("testUser");
//        testUserID = testUser.getUserID();
//
//        // Create test user 2
//        String user2Salt = Encryption.generateSalt();
//        user2Key = Encryption.generateKey("user2Password", user2Salt);
//        String user2Hash = Encryption.hashPassword("user2Password", user2Salt);
//        db.executeUpdate("INSERT INTO Users (UserName, Hash, SaltHash) VALUES (?, ?, ?)",
//                "testUser2", user2Hash, user2Salt);
//        User user2 = db.getUser("testUser2");
//        user2ID = user2.getUserID();
//
//        // Create preferences for test user 1
//        db.executeUpdate("INSERT INTO Preferences (UserID, GeneralTerms, JournalProcessing, JournalDeletion) VALUES (?, ?, ?, ?)",
//                testUserID, true, true, false);
//
//        // Create preferences for test user 2
//        db.executeUpdate("INSERT INTO Preferences (UserID, GeneralTerms, JournalProcessing, JournalDeletion) VALUES (?, ?, ?, ?)",
//                user2ID, false, true, true);
//    }
//
//    @AfterAll
//    static void tearDown() {
//        File testDbFile = new File(TEST_DB_PATH);
//        if (testDbFile.exists()) {
//            testDbFile.delete();
//        }
//    }
//
//    @BeforeEach
//    void cleanJournalEntries() throws SQLException {
//        db.executeUpdate("DELETE FROM JournalEntries");
//        // Also clean resources/topics/bridge for isolation
//        db.executeUpdate("DELETE FROM Bridge");
//        db.executeUpdate("DELETE FROM Resources");
//        db.executeUpdate("DELETE FROM Topics");
//    }
//
//    // ========================================================================
//    // CREATE DATABASE TESTS
//    // ========================================================================
//
//    @Test
//    @Order(1)
//    @DisplayName("createDatabase creates the database file")
//    void testCreateDatabaseCreatesFile() {
//        File dbFile = new File(TEST_DB_PATH);
//        assertTrue(dbFile.exists(), "Database file should exist after creation");
//    }
//
//    @Test
//    @Order(2)
//    @DisplayName("createDatabase is idempotent (can be called multiple times)")
//    void testCreateDatabaseIdempotent() throws SQLException {
//        assertDoesNotThrow(() -> db.createDatabase(),
//                "Calling createDatabase again should not throw");
//    }
//
//    @Test
//    @Order(3)
//    @DisplayName("createDatabase creates all required tables")
//    void testCreateDatabaseCreatesAllTables() throws SQLException {
//        try (Connection connection = db.getConnection();
//             Statement statement = connection.createStatement()) {
//
//            // These queries will throw if the tables don't exist
//            assertDoesNotThrow(() ->
//                    statement.executeQuery("SELECT * FROM Users LIMIT 1"));
//            assertDoesNotThrow(() ->
//                    statement.executeQuery("SELECT * FROM JournalEntries LIMIT 1"));
//            assertDoesNotThrow(() ->
//                    statement.executeQuery("SELECT * FROM Preferences LIMIT 1"));
//            assertDoesNotThrow(() ->
//                    statement.executeQuery("SELECT * FROM Resources LIMIT 1"));
//            assertDoesNotThrow(() ->
//                    statement.executeQuery("SELECT * FROM Topics LIMIT 1"));
//            assertDoesNotThrow(() ->
//                    statement.executeQuery("SELECT * FROM Bridge LIMIT 1"));
//        }
//    }
//
//    @Test
//    @Order(4)
//    @DisplayName("Fresh database with new path creates successfully")
//    void testFreshDatabaseCreation() throws SQLException {
//        String freshPath = "test_fresh_db.db";
//        try {
//            Database freshDb = new Database(freshPath);
//            assertDoesNotThrow(() -> freshDb.createDatabase());
//
//            // Verify tables exist
//            User user = freshDb.getUser("nonexistent");
//            assertNull(user);
//        } finally {
//            File freshFile = new File(freshPath);
//            if (freshFile.exists()) {
//                freshFile.delete();
//            }
//        }
//    }
//
//    // ========================================================================
//    // GET CONNECTION TESTS
//    // ========================================================================
//
//    @Test
//    @Order(5)
//    @DisplayName("getConnection returns a valid connection")
//    void testGetConnectionReturnsValidConnection() throws SQLException {
//        try (Connection connection = db.getConnection()) {
//            assertNotNull(connection);
//            assertFalse(connection.isClosed());
//        }
//    }
//
//    @Test
//    @Order(6)
//    @DisplayName("getConnection enables foreign keys")
//    void testGetConnectionEnablesForeignKeys() throws SQLException {
//        try (Connection connection = db.getConnection();
//             Statement statement = connection.createStatement();
//             var resultSet = statement.executeQuery("PRAGMA foreign_keys;")) {
//            assertTrue(resultSet.next());
//            assertEquals(1, resultSet.getInt(1), "Foreign keys should be enabled");
//        }
//    }
//
//    @Test
//    @Order(7)
//    @DisplayName("Multiple connections can be opened simultaneously")
//    void testMultipleConnections() throws SQLException {
//        try (Connection conn1 = db.getConnection();
//             Connection conn2 = db.getConnection()) {
//            assertNotNull(conn1);
//            assertNotNull(conn2);
//            assertFalse(conn1.isClosed());
//            assertFalse(conn2.isClosed());
//        }
//    }
//
//    // ========================================================================
//    // EXECUTE UPDATE TESTS
//    // ========================================================================
//
//    @Test
//    @Order(8)
//    @DisplayName("executeUpdate inserts a row successfully")
//    void testExecuteUpdateInsert() throws Exception {
//        byte[] content = Encryption.encrypt(testKey, "Test content");
//        byte[] topics = Encryption.encrypt(testKey, "test");
//
//        assertDoesNotThrow(() ->
//                db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                        testUserID, "2024-01-01", content, topics));
//
//        List<JournalEntry> entries = db.getJournalEntriesByUserID(testUserID);
//        assertEquals(1, entries.size());
//    }
//
//    @Test
//    @Order(9)
//    @DisplayName("executeUpdate with invalid SQL throws SQLException")
//    void testExecuteUpdateInvalidSql() {
//        assertThrows(SQLException.class, () ->
//                db.executeUpdate("INSERT INTO NonExistentTable (Col) VALUES (?)", "value"));
//    }
//
//    @Test
//    @Order(10)
//    @DisplayName("executeUpdate prevents SQL injection via parameterized queries")
//    void testExecuteUpdatePreventsSqlInjection() throws Exception {
//        byte[] content = Encryption.encrypt(testKey, "Safe entry");
//        byte[] topics = Encryption.encrypt(testKey, "safe");
//
//        db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                testUserID, "2024-01-01", content, topics);
//
//        // Attempt SQL injection through parameter
//        String maliciousDate = "2024-01-02'; DROP TABLE JournalEntries; --";
//        byte[] content2 = Encryption.encrypt(testKey, "Injection attempt");
//        byte[] topics2 = Encryption.encrypt(testKey, "inject");
//
//        db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                testUserID, maliciousDate, content2, topics2);
//
//        // Table should still exist and have 2 entries
//        List<JournalEntry> entries = db.getJournalEntriesByUserID(testUserID);
//        assertEquals(2, entries.size());
//    }
//
//    @Test
//    @Order(11)
//    @DisplayName("executeUpdate deletes rows successfully")
//    void testExecuteUpdateDelete() throws Exception {
//        byte[] content = Encryption.encrypt(testKey, "To delete");
//        byte[] topics = Encryption.encrypt(testKey, "delete");
//
//        db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                testUserID, "2024-02-01", content, topics);
//
//        assertEquals(1, db.getJournalEntriesByUserID(testUserID).size());
//
//        db.executeUpdate("DELETE FROM JournalEntries WHERE UserID = ? AND Date = ?",
//                testUserID, "2024-02-01");
//
//        assertEquals(0, db.getJournalEntriesByUserID(testUserID).size());
//    }
//
//    @Test
//    @Order(12)
//    @DisplayName("executeUpdate with wrong number of parameters throws exception")
//    void testExecuteUpdateWrongParamCount() {
//        assertThrows(SQLException.class, () ->
//                db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                        testUserID, "2024-01-01"));
//    }
//
//    // ========================================================================
//    // GET USER TESTS
//    // ========================================================================
//
//    @Test
//    @Order(13)
//    @DisplayName("getUser returns existing user")
//    void testGetUserReturnsExistingUser() throws SQLException {
//        User user = db.getUser("testUser");
//
//        assertNotNull(user);
//        assertEquals("testUser", user.getUserName());
//        assertEquals(testUserID, user.getUserID());
//    }
//
//    @Test
//    @Order(14)
//    @DisplayName("getUser returns null for non-existent user")
//    void testGetUserReturnsNullForNonExistent() throws SQLException {
//        User user = db.getUser("nonExistentUser");
//        assertNull(user);
//    }
//
//    @Test
//    @Order(15)
//    @DisplayName("getUser returns correct hash and salt")
//    void testGetUserReturnsCorrectCredentials() throws SQLException {
//        User user = db.getUser("testUser");
//
//        assertNotNull(user.getHash());
//        assertNotNull(user.getSaltHash());
//        assertFalse(user.getHash().isEmpty());
//        assertFalse(user.getSaltHash().isEmpty());
//    }
//
//    @Test
//    @Order(16)
//    @DisplayName("getUser is case-sensitive")
//    void testGetUserCaseSensitive() throws SQLException {
//        User user = db.getUser("TESTUSER");
//        assertNull(user, "Username lookup should be case-sensitive");
//    }
//
//    @Test
//    @Order(17)
//    @DisplayName("getUser with empty string returns null")
//    void testGetUserEmptyString() throws SQLException {
//        User user = db.getUser("");
//        assertNull(user);
//    }
//
//    @Test
//    @Order(18)
//    @DisplayName("getUser with SQL injection returns null")
//    void testGetUserSqlInjection() throws SQLException {
//        User user = db.getUser("' OR '1'='1");
//        assertNull(user);
//    }
//
//    @Test
//    @Order(19)
//    @DisplayName("getUser returns different users correctly")
//    void testGetUserReturnsDifferentUsers() throws SQLException {
//        User user1 = db.getUser("testUser");
//        User user2 = db.getUser("testUser2");
//
//        assertNotNull(user1);
//        assertNotNull(user2);
//        assertNotEquals(user1.getUserID(), user2.getUserID());
//        assertEquals("testUser", user1.getUserName());
//        assertEquals("testUser2", user2.getUserName());
//    }
//
//    // ========================================================================
//    // GET PREFERENCES TESTS
//    // ========================================================================
//
//    @Test
//    @Order(20)
//    @DisplayName("getPreferences returns existing preferences")
//    void testGetPreferencesReturnsExisting() throws SQLException {
//        Preferences prefs = db.getPreferences(testUserID);
//
//        assertNotNull(prefs);
//        assertEquals(testUserID, prefs.getUserID());
//    }
//
//    @Test
//    @Order(21)
//    @DisplayName("getPreferences returns correct boolean values for user 1")
//    void testGetPreferencesCorrectValuesUser1() throws SQLException {
//        Preferences prefs = db.getPreferences(testUserID);
//
//        assertNotNull(prefs);
//        assertTrue(prefs.generalTermsProperty().get());
//        assertTrue(prefs.isJournalProcessing());
//        assertFalse(prefs.journalDeletionProperty().get());
//    }
//
//    @Test
//    @Order(22)
//    @DisplayName("getPreferences returns correct boolean values for user 2")
//    void testGetPreferencesCorrectValuesUser2() throws SQLException {
//        Preferences prefs = db.getPreferences(user2ID);
//
//        assertNotNull(prefs);
//        assertFalse(prefs.generalTermsProperty().get());
//        assertTrue(prefs.isJournalProcessing());
//        assertTrue(prefs.journalDeletionProperty().get());
//    }
//
//    @Test
//    @Order(23)
//    @DisplayName("getPreferences returns null for non-existent user")
//    void testGetPreferencesNonExistentUser() throws SQLException {
//        Preferences prefs = db.getPreferences(99999);
//        assertNull(prefs);
//    }
//
//    @Test
//    @Order(24)
//    @DisplayName("getPreferences returns null for negative user ID")
//    void testGetPreferencesNegativeUserId() throws SQLException {
//        Preferences prefs = db.getPreferences(-1);
//        assertNull(prefs);
//    }
//
//    @Test
//    @Order(25)
//    @DisplayName("getPreferences returns null for zero user ID")
//    void testGetPreferencesZeroUserId() throws SQLException {
//        Preferences prefs = db.getPreferences(0);
//        assertNull(prefs);
//    }
//
//    // ========================================================================
//    // GET JOURNAL ENTRY TESTS
//    // ========================================================================
//
//    @Test
//    @Order(26)
//    @DisplayName("getJournalEntry returns existing entry by ID")
//    void testGetJournalEntryReturnsExisting() throws Exception {
//        byte[] content = Encryption.encrypt(testKey, "Test entry");
//        byte[] topics = Encryption.encrypt(testKey, "test");
//
//        db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                testUserID, "2024-03-01", content, topics);
//
//        List<JournalEntry> entries = db.getJournalEntriesByUserID(testUserID);
//        int entryId = entries.get(0).getJournalID();
//
//        JournalEntry retrieved = db.getJournalEntry(entryId);
//
//        assertNotNull(retrieved);
//        assertEquals(entryId, retrieved.getJournalID());
//        assertEquals(testUserID, retrieved.getUserID());
//        assertEquals("2024-03-01", retrieved.getDate());
//    }
//
//    @Test
//    @Order(27)
//    @DisplayName("getJournalEntry returns null for non-existent ID")
//    void testGetJournalEntryReturnsNullForNonExistent() throws SQLException {
//        JournalEntry entry = db.getJournalEntry(99999);
//        assertNull(entry);
//    }
//
//    @Test
//    @Order(28)
//    @DisplayName("getJournalEntry returns null for negative ID")
//    void testGetJournalEntryReturnsNullForNegativeId() throws SQLException {
//        JournalEntry entry = db.getJournalEntry(-1);
//        assertNull(entry);
//    }
//
//    @Test
//    @Order(29)
//    @DisplayName("getJournalEntry returns null for zero ID")
//    void testGetJournalEntryReturnsNullForZeroId() throws SQLException {
//        JournalEntry entry = db.getJournalEntry(0);
//        assertNull(entry);
//    }
//
//    @Test
//    @Order(30)
//    @DisplayName("getJournalEntry content can be decrypted correctly")
//    void testGetJournalEntryContentDecryption() throws Exception {
//        String originalContent = "Decryptable content";
//        String originalTopics = "crypto,test";
//
//        byte[] content = Encryption.encrypt(testKey, originalContent);
//        byte[] topics = Encryption.encrypt(testKey, originalTopics);
//
//        db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                testUserID, "2024-03-02", content, topics);
//
//        List<JournalEntry> entries = db.getJournalEntriesByUserID(testUserID);
//        JournalEntry retrieved = db.getJournalEntry(entries.get(0).getJournalID());
//
//        assertEquals(originalContent, retrieved.getContent(testKey));
//        assertEquals(originalTopics, retrieved.getTopics(testKey));
//    }
//
//    @Test
//    @Order(31)
//    @DisplayName("getJournalEntry preserves special characters")
//    void testGetJournalEntrySpecialCharacters() throws Exception {
//        String specialContent = "Content with \"quotes\", 'apostrophes', <tags>, & symbols; -- SQL";
//
//        byte[] content = Encryption.encrypt(testKey, specialContent);
//        byte[] topics = Encryption.encrypt(testKey, "special");
//
//        db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                testUserID, "2024-03-03", content, topics);
//
//        List<JournalEntry> entries = db.getJournalEntriesByUserID(testUserID);
//        JournalEntry retrieved = db.getJournalEntry(entries.get(0).getJournalID());
//
//        assertEquals(specialContent, retrieved.getContent(testKey));
//    }
//
//    @Test
//    @Order(32)
//    @DisplayName("getJournalEntry preserves Unicode content")
//    void testGetJournalEntryUnicode() throws Exception {
//        String unicodeContent = "日本語テスト 🎉 émoji тест العربية";
//
//        byte[] content = Encryption.encrypt(testKey, unicodeContent);
//        byte[] topics = Encryption.encrypt(testKey, "unicode");
//
//        db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                testUserID, "2024-03-04", content, topics);
//
//        List<JournalEntry> entries = db.getJournalEntriesByUserID(testUserID);
//        JournalEntry retrieved = db.getJournalEntry(entries.get(0).getJournalID());
//
//        assertEquals(unicodeContent, retrieved.getContent(testKey));
//    }
//
//    // ========================================================================
//    // GET JOURNAL ENTRY FOR DATE TESTS
//    // ========================================================================
//
//    @Test
//    @Order(33)
//    @DisplayName("getJournalEntryForDate returns entry for matching user and date")
//    void testGetJournalEntryForDateReturnsMatch() throws Exception {
//        byte[] content = Encryption.encrypt(testKey, "Date entry");
//        byte[] topics = Encryption.encrypt(testKey, "date");
//
//        db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                testUserID, "2024-04-01", content, topics);
//
//        String query = "SELECT * FROM JournalEntries WHERE UserID = ? AND Date = ?";
//        JournalEntry retrieved = db.getJournalEntryForDate(query, testUserID, "2024-04-01");
//
//        assertNotNull(retrieved);
//        assertEquals(testUserID, retrieved.getUserID());
//        assertEquals("2024-04-01", retrieved.getDate());
//    }
//
//    @Test
//    @Order(34)
//    @DisplayName("getJournalEntryForDate returns null for non-matching date")
//    void testGetJournalEntryForDateReturnsNullForNoMatch() throws Exception {
//        byte[] content = Encryption.encrypt(testKey, "Entry");
//        byte[] topics = Encryption.encrypt(testKey, "test");
//
//        db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                testUserID, "2024-04-02", content, topics);
//
//        String query = "SELECT * FROM JournalEntries WHERE UserID = ? AND Date = ?";
//        JournalEntry retrieved = db.getJournalEntryForDate(query, testUserID, "1999-01-01");
//
//        assertNull(retrieved);
//    }
//
//    @Test
//    @Order(35)
//    @DisplayName("getJournalEntryForDate returns null for wrong user")
//    void testGetJournalEntryForDateWrongUser() throws Exception {
//        byte[] content = Encryption.encrypt(testKey, "User1 entry");
//        byte[] topics = Encryption.encrypt(testKey, "test");
//
//        db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                testUserID, "2024-04-03", content, topics);
//
//        String query = "SELECT * FROM JournalEntries WHERE UserID = ? AND Date = ?";
//        JournalEntry retrieved = db.getJournalEntryForDate(query, user2ID, "2024-04-03");
//
//        assertNull(retrieved);
//    }
//
//    @Test
//    @Order(36)
//    @DisplayName("getJournalEntryForDate content can be decrypted")
//    void testGetJournalEntryForDateDecryption() throws Exception {
//        String originalContent = "Date-based retrieval content";
//        String originalTopics = "date,decrypt";
//
//        byte[] content = Encryption.encrypt(testKey, originalContent);
//        byte[] topics = Encryption.encrypt(testKey, originalTopics);
//
//        db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                testUserID, "2024-04-04", content, topics);
//
//        String query = "SELECT * FROM JournalEntries WHERE UserID = ? AND Date = ?";
//        JournalEntry retrieved = db.getJournalEntryForDate(query, testUserID, "2024-04-04");
//
//        assertNotNull(retrieved);
//        assertEquals(originalContent, retrieved.getContent(testKey));
//        assertEquals(originalTopics, retrieved.getTopics(testKey));
//    }
//
//    @Test
//    @Order(37)
//    @DisplayName("getJournalEntryForDate with ISO datetime format")
//    void testGetJournalEntryForDateWithIsoFormat() throws Exception {
//        byte[] content = Encryption.encrypt(testKey, "ISO date entry");
//        byte[] topics = Encryption.encrypt(testKey, "iso");
//
//        db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                testUserID, "2024-04-05T14:30:00", content, topics);
//
//        String query = "SELECT * FROM JournalEntries WHERE UserID = ? AND Date = ?";
//        JournalEntry retrieved = db.getJournalEntryForDate(query, testUserID, "2024-04-05T14:30:00");
//
//        assertNotNull(retrieved);
//        assertEquals("2024-04-05T14:30:00", retrieved.getDate());
//    }
//
//    @Test
//    @Order(38)
//    @DisplayName("getJournalEntryForDate returns null for non-existent user ID")
//    void testGetJournalEntryForDateNonExistentUser() throws SQLException {
//        String query = "SELECT * FROM JournalEntries WHERE UserID = ? AND Date = ?";
//        JournalEntry retrieved = db.getJournalEntryForDate(query, 99999, "2024-04-01");
//
//        assertNull(retrieved);
//    }
//
//    // ========================================================================
//    // GET JOURNAL ENTRIES BY USER ID TESTS
//    // ========================================================================
//
//    @Test
//    @Order(39)
//    @DisplayName("getJournalEntriesByUserID returns all entries for user")
//    void testGetJournalEntriesByUserIDReturnsAll() throws Exception {
//        for (int i = 1; i <= 5; i++) {
//            byte[] content = Encryption.encrypt(testKey, "Entry " + i);
//            byte[] topics = Encryption.encrypt(testKey, "topic" + i);
//            db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                    testUserID, "2024-05-" + String.format("%02d", i), content, topics);
//        }
//
//        List<JournalEntry> entries = db.getJournalEntriesByUserID(testUserID);
//        assertEquals(5, entries.size());
//    }
//
//    @Test
//    @Order(40)
//    @DisplayName("getJournalEntriesByUserID returns empty list for user with no entries")
//    void testGetJournalEntriesByUserIDEmptyList() throws SQLException {
//        List<JournalEntry> entries = db.getJournalEntriesByUserID(testUserID);
//        assertNotNull(entries);
//        assertTrue(entries.isEmpty());
//    }
//
//    @Test
//    @Order(41)
//    @DisplayName("getJournalEntriesByUserID returns empty list for non-existent user")
//    void testGetJournalEntriesByUserIDNonExistentUser() throws SQLException {
//        List<JournalEntry> entries = db.getJournalEntriesByUserID(99999);
//        assertNotNull(entries);
//        assertTrue(entries.isEmpty());
//    }
//
//    @Test
//    @Order(42)
//    @DisplayName("getJournalEntriesByUserID returns empty list for negative user ID")
//    void testGetJournalEntriesByUserIDNegativeId() throws SQLException {
//        List<JournalEntry> entries = db.getJournalEntriesByUserID(-1);
//        assertNotNull(entries);
//        assertTrue(entries.isEmpty());
//    }
//
//    @Test
//    @Order(43)
//    @DisplayName("getJournalEntriesByUserID returns entries ordered by date DESC")
//    void testGetJournalEntriesByUserIDOrderedDesc() throws Exception {
//        String[] dates = {"2024-05-01", "2024-05-15", "2024-05-10", "2024-05-05", "2024-05-20"};
//        for (String date : dates) {
//            byte[] content = Encryption.encrypt(testKey, "Entry for " + date);
//            byte[] topics = Encryption.encrypt(testKey, "date");
//            db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                    testUserID, date, content, topics);
//        }
//
//        List<JournalEntry> entries = db.getJournalEntriesByUserID(testUserID);
//
//        for (int i = 0; i < entries.size() - 1; i++) {
//            String date1 = entries.get(i).getDate();
//            String date2 = entries.get(i + 1).getDate();
//            assertTrue(date1.compareTo(date2) >= 0,
//                    "Entries should be ordered by date DESC: " + date1 + " should be >= " + date2);
//        }
//    }
//
//    @Test
//    @Order(44)
//    @DisplayName("getJournalEntriesByUserID only returns entries for specified user")
//    void testGetJournalEntriesByUserIDIsolation() throws Exception {
//        // Create entries for user 1
//        for (int i = 1; i <= 3; i++) {
//            byte[] content = Encryption.encrypt(testKey, "User1 Entry " + i);
//            byte[] topics = Encryption.encrypt(testKey, "user1");
//            db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                    testUserID, "2024-06-0" + i, content, topics);
//        }
//
//        // Create entries for user 2
//        for (int i = 1; i <= 2; i++) {
//            byte[] content = Encryption.encrypt(user2Key, "User2 Entry " + i);
//            byte[] topics = Encryption.encrypt(user2Key, "user2");
//            db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                    user2ID, "2024-06-1" + i, content, topics);
//        }
//
//        List<JournalEntry> user1Entries = db.getJournalEntriesByUserID(testUserID);
//        List<JournalEntry> user2Entries = db.getJournalEntriesByUserID(user2ID);
//
//        assertEquals(3, user1Entries.size());
//        assertEquals(2, user2Entries.size());
//
//        for (JournalEntry e : user1Entries) {
//            assertEquals(testUserID, e.getUserID());
//        }
//        for (JournalEntry e : user2Entries) {
//            assertEquals(user2ID, e.getUserID());
//        }
//    }
//
//    @Test
//    @Order(45)
//    @DisplayName("getJournalEntriesByUserID entries have valid journal IDs")
//    void testGetJournalEntriesByUserIDValidIds() throws Exception {
//        for (int i = 1; i <= 3; i++) {
//            byte[] content = Encryption.encrypt(testKey, "Entry " + i);
//            byte[] topics = Encryption.encrypt(testKey, "id");
//            db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                    testUserID, "2024-06-2" + i, content, topics);
//        }
//
//        List<JournalEntry> entries = db.getJournalEntriesByUserID(testUserID);
//
//        for (JournalEntry e : entries) {
//            assertTrue(e.getJournalID() > 0, "Journal ID should be positive");
//        }
//
//        // Verify IDs are unique
//        long uniqueIds = entries.stream().mapToInt(JournalEntry::getJournalID).distinct().count();
//        assertEquals(entries.size(), uniqueIds, "All journal IDs should be unique");
//    }
//
//    // ========================================================================
//    // REMOVE JOURNAL ENTRY TESTS
//    // ========================================================================
//
//    @Test
//    @Order(46)
//    @DisplayName("removeJournalEntry removes entry by user ID and date")
//    void testRemoveJournalEntryRemovesEntry() throws Exception {
//        byte[] content = Encryption.encrypt(testKey, "Entry to remove");
//        byte[] topics = Encryption.encrypt(testKey, "remove");
//
//        db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                testUserID, "2024-07-01", content, topics);
//
//        assertEquals(1, db.getJournalEntriesByUserID(testUserID).size());
//
//        db.removeJournalEntry(testUserID, "2024-07-01");
//
//        assertEquals(0, db.getJournalEntriesByUserID(testUserID).size());
//    }
//
//    @Test
//    @Order(47)
//    @DisplayName("removeJournalEntry doesn't affect other entries")
//    void testRemoveJournalEntryDoesntAffectOthers() throws Exception {
//        String[] dates = {"2024-07-01", "2024-07-02", "2024-07-03"};
//        for (String date : dates) {
//            byte[] content = Encryption.encrypt(testKey, "Entry for " + date);
//            byte[] topics = Encryption.encrypt(testKey, "test");
//            db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                    testUserID, date, content, topics);
//        }
//
//        db.removeJournalEntry(testUserID, "2024-07-02");
//
//        List<JournalEntry> remaining = db.getJournalEntriesByUserID(testUserID);
//        assertEquals(2, remaining.size());
//
//        boolean has07_01 = remaining.stream().anyMatch(e -> e.getDate().equals("2024-07-01"));
//        boolean has07_02 = remaining.stream().anyMatch(e -> e.getDate().equals("2024-07-02"));
//        boolean has07_03 = remaining.stream().anyMatch(e -> e.getDate().equals("2024-07-03"));
//
//        assertTrue(has07_01);
//        assertFalse(has07_02);
//        assertTrue(has07_03);
//    }
//
//    @Test
//    @Order(48)
//    @DisplayName("removeJournalEntry doesn't affect other user's entries with same date")
//    void testRemoveJournalEntryUserIsolation() throws Exception {
//        byte[] content1 = Encryption.encrypt(testKey, "User1 entry");
//        byte[] topics1 = Encryption.encrypt(testKey, "user1");
//        db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                testUserID, "2024-07-10", content1, topics1);
//
//        byte[] content2 = Encryption.encrypt(user2Key, "User2 entry");
//        byte[] topics2 = Encryption.encrypt(user2Key, "user2");
//        db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                user2ID, "2024-07-10", content2, topics2);
//
//        db.removeJournalEntry(testUserID, "2024-07-10");
//
//        assertEquals(0, db.getJournalEntriesByUserID(testUserID).size());
//
//        List<JournalEntry> user2Entries = db.getJournalEntriesByUserID(user2ID);
//        assertEquals(1, user2Entries.size());
//        assertEquals("2024-07-10", user2Entries.get(0).getDate());
//    }
//
//    @Test
//    @Order(49)
//    @DisplayName("removeJournalEntry with non-existent date doesn't affect entries")
//    void testRemoveJournalEntryNonExistentDate() throws Exception {
//        byte[] content = Encryption.encrypt(testKey, "Entry");
//        byte[] topics = Encryption.encrypt(testKey, "test");
//        db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                testUserID, "2024-07-15", content, topics);
//
//        int countBefore = db.getJournalEntriesByUserID(testUserID).size();
//
//        db.removeJournalEntry(testUserID, "1999-01-01");
//
//        int countAfter = db.getJournalEntriesByUserID(testUserID).size();
//        assertEquals(countBefore, countAfter);
//    }
//
//    @Test
//    @Order(50)
//    @DisplayName("removeJournalEntry with non-existent user ID doesn't affect entries")
//    void testRemoveJournalEntryNonExistentUser() throws Exception {
//        byte[] content = Encryption.encrypt(testKey, "Entry");
//        byte[] topics = Encryption.encrypt(testKey, "test");
//        db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                testUserID, "2024-07-16", content, topics);
//
//        int countBefore = db.getJournalEntriesByUserID(testUserID).size();
//
//        db.removeJournalEntry(99999, "2024-07-16");
//
//        int countAfter = db.getJournalEntriesByUserID(testUserID).size();
//        assertEquals(countBefore, countAfter);
//    }
//
//    @Test
//    @Order(51)
//    @DisplayName("removeJournalEntry with negative user ID doesn't affect entries")
//    void testRemoveJournalEntryNegativeUserId() throws Exception {
//        byte[] content = Encryption.encrypt(testKey, "Entry");
//        byte[] topics = Encryption.encrypt(testKey, "test");
//        db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                testUserID, "2024-07-17", content, topics);
//
//        int countBefore = db.getJournalEntriesByUserID(testUserID).size();
//
//        db.removeJournalEntry(-1, "2024-07-17");
//
//        int countAfter = db.getJournalEntriesByUserID(testUserID).size();
//        assertEquals(countBefore, countAfter);
//    }
//
//    @Test
//    @Order(52)
//    @DisplayName("removeJournalEntry with empty date string doesn't affect entries")
//    void testRemoveJournalEntryEmptyDate() throws Exception {
//        byte[] content = Encryption.encrypt(testKey, "Entry");
//        byte[] topics = Encryption.encrypt(testKey, "test");
//        db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                testUserID, "2024-07-18", content, topics);
//
//        int countBefore = db.getJournalEntriesByUserID(testUserID).size();
//
//        db.removeJournalEntry(testUserID, "");
//
//        int countAfter = db.getJournalEntriesByUserID(testUserID).size();
//        assertEquals(countBefore, countAfter);
//    }
//
//    @Test
//    @Order(53)
//    @DisplayName("removeJournalEntry SQL injection prevention")
//    void testRemoveJournalEntrySqlInjection() throws Exception {
//        byte[] content = Encryption.encrypt(testKey, "Entry");
//        byte[] topics = Encryption.encrypt(testKey, "test");
//        db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                testUserID, "2024-07-20", content, topics);
//
//        int countBefore = db.getJournalEntriesByUserID(testUserID).size();
//
//        db.removeJournalEntry(testUserID, "2024-07-20'; DROP TABLE JournalEntries; --");
//
//        int countAfter = db.getJournalEntriesByUserID(testUserID).size();
//        assertEquals(countBefore, countAfter);
//    }
//
//    // ========================================================================
//    // CROSS-USER ENCRYPTION ISOLATION TESTS
//    // ========================================================================
//
//    @Test
//    @Order(54)
//    @DisplayName("User cannot decrypt another user's journal entry")
//    void testCrossUserDecryptionFails() throws Exception {
//        byte[] content = Encryption.encrypt(user2Key, "User2 secret content");
//        byte[] topics = Encryption.encrypt(user2Key, "secret");
//
//        db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                user2ID, "2024-08-01", content, topics);
//
//        List<JournalEntry> user2Entries = db.getJournalEntriesByUserID(user2ID);
//        JournalEntry user2Entry = user2Entries.get(0);
//
//        assertThrows(Exception.class, () -> user2Entry.getContent(testKey));
//    }
//
//    // ========================================================================
//    // ADD TOPIC TESTS
//    // ========================================================================
//
//    @Test
//    @Order(60)
//    @DisplayName("addTopic inserts a new topic successfully")
//    void testAddTopicInserts() throws SQLException {
//        db.addTopic("Sexual Health");
//
//        Topic topic = db.getTopic("Sexual Health");
//        assertNotNull(topic);
//        assertEquals("Sexual Health", topic.getTopicName());
//    }
//
//    @Test
//    @Order(61)
//    @DisplayName("addTopic is idempotent (INSERT OR IGNORE)")
//    void testAddTopicIdempotent() throws SQLException {
//        db.addTopic("Contraception");
//        db.addTopic("Contraception");
//
//        List<Topic> allTopics = db.getAllTopics();
//        long count = allTopics.stream().filter(t -> t.getTopicName().equals("Contraception")).count();
//        assertEquals(1, count, "Duplicate topic should not be inserted");
//    }
//
//    @Test
//    @Order(62)
//    @DisplayName("addTopic assigns a positive auto-incremented ID")
//    void testAddTopicAssignsId() throws SQLException {
//        db.addTopic("STI Testing");
//
//        Topic topic = db.getTopic("STI Testing");
//        assertNotNull(topic);
//        assertTrue(topic.getTopicID() > 0, "Topic ID should be positive");
//    }
//
//    @Test
//    @Order(63)
//    @DisplayName("addTopic handles special characters")
//    void testAddTopicSpecialCharacters() throws SQLException {
//        String specialName = "Topic with \"quotes\" & <symbols>";
//        db.addTopic(specialName);
//
//        Topic topic = db.getTopic(specialName);
//        assertNotNull(topic);
//        assertEquals(specialName, topic.getTopicName());
//    }
//
//    @Test
//    @Order(64)
//    @DisplayName("addTopic handles Unicode characters")
//    void testAddTopicUnicode() throws SQLException {
//        String unicodeName = "健康テスト 🩺";
//        db.addTopic(unicodeName);
//
//        Topic topic = db.getTopic(unicodeName);
//        assertNotNull(topic);
//        assertEquals(unicodeName, topic.getTopicName());
//    }
//
//    // ========================================================================
//    // GET TOPIC TESTS
//    // ========================================================================
//
//    @Test
//    @Order(65)
//    @DisplayName("getTopic returns existing topic")
//    void testGetTopicReturnsExisting() throws SQLException {
//        db.addTopic("Consent");
//
//        Topic topic = db.getTopic("Consent");
//        assertNotNull(topic);
//        assertEquals("Consent", topic.getTopicName());
//        assertTrue(topic.getTopicID() > 0);
//    }
//
//    @Test
//    @Order(66)
//    @DisplayName("getTopic returns null for non-existent topic")
//    void testGetTopicReturnsNullForNonExistent() throws SQLException {
//        Topic topic = db.getTopic("NonExistentTopic");
//        assertNull(topic);
//    }
//
//    @Test
//    @Order(67)
//    @DisplayName("getTopic is case-sensitive")
//    void testGetTopicCaseSensitive() throws SQLException {
//        db.addTopic("Relationships");
//
//        Topic topic = db.getTopic("RELATIONSHIPS");
//        assertNull(topic, "Topic lookup should be case-sensitive");
//    }
//
//    @Test
//    @Order(68)
//    @DisplayName("getTopic with empty string returns null")
//    void testGetTopicEmptyString() throws SQLException {
//        Topic topic = db.getTopic("");
//        assertNull(topic);
//    }
//
//    @Test
//    @Order(69)
//    @DisplayName("getTopic SQL injection returns null")
//    void testGetTopicSqlInjection() throws SQLException {
//        db.addTopic("SafeTopic");
//
//        Topic topic = db.getTopic("' OR '1'='1");
//        assertNull(topic);
//    }
//
//    // ========================================================================
//    // GET ALL TOPICS TESTS
//    // ========================================================================
//
//    @Test
//    @Order(70)
//    @DisplayName("getAllTopics returns empty list when no topics exist")
//    void testGetAllTopicsEmpty() throws SQLException {
//        List<Topic> topics = db.getAllTopics();
//        assertNotNull(topics);
//        assertTrue(topics.isEmpty());
//    }
//
//    @Test
//    @Order(71)
//    @DisplayName("getAllTopics returns all inserted topics")
//    void testGetAllTopicsReturnsAll() throws SQLException {
//        db.addTopic("Topic A");
//        db.addTopic("Topic B");
//        db.addTopic("Topic C");
//
//        List<Topic> topics = db.getAllTopics();
//        assertEquals(3, topics.size());
//    }
//
//    @Test
//    @Order(72)
//    @DisplayName("getAllTopics returns topics with valid IDs and titles")
//    void testGetAllTopicsValidData() throws SQLException {
//        db.addTopic("Wellness");
//        db.addTopic("Prevention");
//
//        List<Topic> topics = db.getAllTopics();
//
//        for (Topic t : topics) {
//            assertTrue(t.getTopicID() > 0);
//            assertNotNull(t.getTopicName());
//            assertFalse(t.getTopicName().isEmpty());
//        }
//    }
//
//    @Test
//    @Order(73)
//    @DisplayName("getAllTopics returns unique topic IDs")
//    void testGetAllTopicsUniqueIds() throws SQLException {
//        db.addTopic("Alpha");
//        db.addTopic("Beta");
//        db.addTopic("Gamma");
//
//        List<Topic> topics = db.getAllTopics();
//        long uniqueIds = topics.stream().mapToInt(Topic::getTopicID).distinct().count();
//        assertEquals(topics.size(), uniqueIds, "All topic IDs should be unique");
//    }
//
//    // ========================================================================
//    // ADD RESOURCE TESTS
//    // ========================================================================
//
//    @Test
//    @Order(74)
//    @DisplayName("addResource inserts a resource linked to a single topic")
//    void testAddResourceSingleTopic() throws SQLException {
//        db.addTopic("STIs");
//
//        db.addResource(
//                List.of("STIs"),
//                "Understanding STIs",
//                "A summary about STIs",
//                "Advice info here",
//                "sti_image.png",
//                "Scenario info here",
//                "https://example.com/stis"
//        );
//
//        List<Resource> resources = db.getResourcesForTopic("STIs");
//        assertEquals(1, resources.size());
//        assertEquals("Understanding STIs", resources.get(0).getresourceTitle());
//        assertEquals("A summary about STIs", resources.get(0).getSummary());
//        assertEquals("Advice info here", resources.get(0).getAdviceInfo());
//        assertEquals("sti_image.png", resources.get(0).getimage());
//        assertEquals("Scenario info here", resources.get(0).getscenarioInfo());
//        assertEquals("https://example.com/stis", resources.get(0).geturl());
//    }
//
//    @Test
//    @Order(75)
//    @DisplayName("addResource inserts a resource linked to multiple topics")
//    void testAddResourceMultipleTopics() throws SQLException {
//        db.addTopic("Health");
//        db.addTopic("Education");
//
//        db.addResource(
//                List.of("Health", "Education"),
//                "Health Education Guide",
//                "Summary",
//                "Advice",
//                "image.png",
//                "Scenario",
//                "https://example.com/guide"
//        );
//
//        List<Resource> healthResources = db.getResourcesForTopic("Health");
//        List<Resource> educationResources = db.getResourcesForTopic("Education");
//
//        assertEquals(1, healthResources.size());
//        assertEquals(1, educationResources.size());
//        assertEquals(healthResources.get(0).getResourceID(), educationResources.get(0).getResourceID(),
//                "Same resource should appear under both topics");
//    }
//
//    @Test
//    @Order(76)
//    @DisplayName("addResource throws SQLException for non-existent topic")
//    void testAddResourceNonExistentTopic() {
//        assertThrows(SQLException.class, () ->
//                db.addResource(
//                        List.of("NonExistentTopic"),
//                        "Title", "Summary", "Advice", "img.png", "Scenario", "https://example.com"
//                ));
//    }
//
//    @Test
//    @Order(77)
//    @DisplayName("addResource rolls back on failure (no partial inserts)")
//    void testAddResourceRollbackOnFailure() throws SQLException {
//        db.addTopic("ValidTopic");
//
//        try {
//            db.addResource(
//                    List.of("ValidTopic", "InvalidTopic"),
//                    "Rollback Test", "Summary", "Advice", "img.png", "Scenario", "https://example.com"
//            );
//            fail("Should have thrown SQLException");
//        } catch (SQLException e) {
//            // Expected
//        }
//
//        // The resource should not exist because the transaction was rolled back
//        List<Resource> resources = db.getResourcesForTopic("ValidTopic");
//        assertTrue(resources.isEmpty(), "Transaction should have been rolled back");
//    }
//
//    @Test
//    @Order(78)
//    @DisplayName("addResource assigns a positive resource ID")
//    void testAddResourceAssignsId() throws SQLException {
//        db.addTopic("Testing");
//
//        db.addResource(
//                List.of("Testing"),
//                "Test Resource", "Summary", "Advice", "img.png", "Scenario", "https://example.com"
//        );
//
//        List<Resource> resources = db.getResourcesForTopic("Testing");
//        assertEquals(1, resources.size());
//        assertTrue(resources.get(0).getResourceID() > 0, "Resource ID should be positive");
//    }
//
//    @Test
//    @Order(79)
//    @DisplayName("addResource handles special characters in fields")
//    void testAddResourceSpecialCharacters() throws SQLException {
//        db.addTopic("Special");
//
//        db.addResource(
//                List.of("Special"),
//                "Title with \"quotes\" & <tags>",
//                "Summary with 'apostrophes'",
//                "Advice; -- SQL attempt",
//                "image (1).png",
//                "Scenario with\nnewlines",
//                "https://example.com/path?q=test&x=1"
//        );
//
//        List<Resource> resources = db.getResourcesForTopic("Special");
//        assertEquals(1, resources.size());
//        assertEquals("Title with \"quotes\" & <tags>", resources.get(0).getresourceTitle());
//    }
//
//    @Test
//    @Order(80)
//    @DisplayName("Multiple resources can be linked to the same topic")
//    void testMultipleResourcesSameTopic() throws SQLException {
//        db.addTopic("Shared");
//
//        for (int i = 1; i <= 3; i++) {
//            db.addResource(
//                    List.of("Shared"),
//                    "Resource " + i, "Summary " + i, "Advice " + i,
//                    "img" + i + ".png", "Scenario " + i, "https://example.com/" + i
//            );
//        }
//
//        List<Resource> resources = db.getResourcesForTopic("Shared");
//        assertEquals(3, resources.size());
//    }
//
//    // ========================================================================
//    // GET RESOURCES FOR TOPIC TESTS
//    // ========================================================================
//
//    @Test
//    @Order(81)
//    @DisplayName("getResourcesForTopic returns empty list for topic with no resources")
//    void testGetResourcesForTopicEmpty() throws SQLException {
//        db.addTopic("EmptyTopic");
//
//        List<Resource> resources = db.getResourcesForTopic("EmptyTopic");
//        assertNotNull(resources);
//        assertTrue(resources.isEmpty());
//    }
//
//    @Test
//    @Order(82)
//    @DisplayName("getResourcesForTopic returns empty list for non-existent topic")
//    void testGetResourcesForTopicNonExistent() throws SQLException {
//        List<Resource> resources = db.getResourcesForTopic("DoesNotExist");
//        assertNotNull(resources);
//        assertTrue(resources.isEmpty());
//    }
//
//    @Test
//    @Order(83)
//    @DisplayName("getResourcesForTopic is case-sensitive")
//    void testGetResourcesForTopicCaseSensitive() throws SQLException {
//        db.addTopic("CaseTopic");
//        db.addResource(
//                List.of("CaseTopic"),
//                "Case Resource", "Summary", "Advice", "img.png", "Scenario", "https://example.com"
//        );
//
//        List<Resource> resources = db.getResourcesForTopic("CASETOPIC");
//        assertTrue(resources.isEmpty(), "Topic lookup should be case-sensitive");
//    }
//
//    @Test
//    @Order(84)
//    @DisplayName("getResourcesForTopic returns all fields correctly")
//    void testGetResourcesForTopicAllFields() throws SQLException {
//        db.addTopic("FieldTest");
//        db.addResource(
//                List.of("FieldTest"),
//                "My Title", "My Summary", "My Advice", "my_image.jpg", "My Scenario", "https://example.com/full"
//        );
//
//        List<Resource> resources = db.getResourcesForTopic("FieldTest");
//        assertEquals(1, resources.size());
//
//        Resource r = resources.get(0);
//        assertTrue(r.getResourceID() > 0);
//        assertEquals("My Title", r.getresourceTitle());
//        assertEquals("My Summary", r.getSummary());
//        assertEquals("My Advice", r.getAdviceInfo());
//        assertEquals("my_image.jpg", r.getimage());
//        assertEquals("My Scenario", r.getscenarioInfo());
//        assertEquals("https://example.com/full", r.geturl());
//    }
//
//    @Test
//    @Order(85)
//    @DisplayName("getResourcesForTopic SQL injection returns empty list")
//    void testGetResourcesForTopicSqlInjection() throws SQLException {
//        db.addTopic("SafeResource");
//        db.addResource(
//                List.of("SafeResource"),
//                "Resource", "Summary", "Advice", "img.png", "Scenario", "https://example.com"
//        );
//
//        List<Resource> resources = db.getResourcesForTopic("' OR '1'='1");
//        assertTrue(resources.isEmpty());
//    }
//
//    @Test
//    @Order(86)
//    @DisplayName("getResourcesForTopic does not return resources from other topics")
//    void testGetResourcesForTopicIsolation() throws SQLException {
//        db.addTopic("TopicX");
//        db.addTopic("TopicY");
//
//        db.addResource(List.of("TopicX"), "Resource X", "Sum", "Adv", "img.png", "Scen", "https://x.com");
//        db.addResource(List.of("TopicY"), "Resource Y", "Sum", "Adv", "img.png", "Scen", "https://y.com");
//
//        List<Resource> xResources = db.getResourcesForTopic("TopicX");
//        List<Resource> yResources = db.getResourcesForTopic("TopicY");
//
//        assertEquals(1, xResources.size());
//        assertEquals(1, yResources.size());
//        assertEquals("Resource X", xResources.get(0).getresourceTitle());
//        assertEquals("Resource Y", yResources.get(0).getresourceTitle());
//    }
//
//    // ========================================================================
//    // CLEAR DATABASE TESTS
//    // ========================================================================
//
//    @Test
//    @Order(90)
//    @DisplayName("clearDatabase removes all resources, topics, and bridge data")
//    void testClearDatabaseRemovesAll() throws SQLException {
//        db.addTopic("ClearTopic1");
//        db.addTopic("ClearTopic2");
//        db.addResource(
//                List.of("ClearTopic1", "ClearTopic2"),
//                "ClearResource", "Summary", "Advice", "img.png", "Scenario", "https://example.com"
//        );
//
//        // Verify data exists
//        assertEquals(2, db.getAllTopics().size());
//        assertFalse(db.getResourcesForTopic("ClearTopic1").isEmpty());
//
//        db.clearDatabase();
//
//        // Verify all cleared
//        assertTrue(db.getAllTopics().isEmpty(), "Topics should be cleared");
//        assertTrue(db.getResourcesForTopic("ClearTopic1").isEmpty(), "Resources should be cleared");
//        assertTrue(db.getResourcesForTopic("ClearTopic2").isEmpty(), "Resources should be cleared");
//    }
//
//    @Test
//    @Order(91)
//    @DisplayName("clearDatabase is idempotent (can be called on empty tables)")
//    void testClearDatabaseIdempotent() throws SQLException {
//        db.clearDatabase();
//        assertDoesNotThrow(() -> db.clearDatabase(), "Clearing an already empty database should not throw");
//    }
//
//    @Test
//    @Order(92)
//    @DisplayName("clearDatabase does not affect Users, Preferences, or JournalEntries")
//    void testClearDatabaseDoesNotAffectOtherTables() throws Exception {
//        // Insert journal entry
//        byte[] content = Encryption.encrypt(testKey, "Should survive clear");
//        byte[] topics = Encryption.encrypt(testKey, "persist");
//        db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                testUserID, "2024-10-01", content, topics);
//
//        // Add some resources/topics
//        db.addTopic("TempTopic");
//        db.addResource(List.of("TempTopic"), "Temp", "Sum", "Adv", "img.png", "Scen", "https://temp.com");
//
//        db.clearDatabase();
//
//        // Users and preferences should still exist
//        User user = db.getUser("testUser");
//        assertNotNull(user, "Users should not be affected by clearDatabase");
//
//        Preferences prefs = db.getPreferences(testUserID);
//        assertNotNull(prefs, "Preferences should not be affected by clearDatabase");
//
//        // Journal entries should still exist
//        List<JournalEntry> entries = db.getJournalEntriesByUserID(testUserID);
//        assertEquals(1, entries.size(), "JournalEntries should not be affected by clearDatabase");
//    }
//
//    @Test
//    @Order(93)
//    @DisplayName("clearDatabase allows re-insertion of topics and resources")
//    void testClearDatabaseThenReinsert() throws SQLException {
//        db.addTopic("OldTopic");
//        db.addResource(List.of("OldTopic"), "Old", "Sum", "Adv", "img.png", "Scen", "https://old.com");
//
//        db.clearDatabase();
//
//        // Re-insert
//        db.addTopic("NewTopic");
//        db.addResource(List.of("NewTopic"), "New", "Sum", "Adv", "img.png", "Scen", "https://new.com");
//
//        List<Topic> topics = db.getAllTopics();
//        assertEquals(1, topics.size());
//        assertEquals("NewTopic", topics.get(0).getTopicName());
//
//        List<Resource> resources = db.getResourcesForTopic("NewTopic");
//        assertEquals(1, resources.size());
//        assertEquals("New", resources.get(0).getresourceTitle());
//    }
//
//    // ========================================================================
//    // INTEGRATION TESTS
//    // ========================================================================
//
//    @Test
//    @Order(55)
//    @DisplayName("Full lifecycle: insert, retrieve, verify, remove")
//    void testFullLifecycle() throws Exception {
//        String originalContent = "Lifecycle test content";
//        String originalTopics = "lifecycle,integration";
//
//        byte[] content = Encryption.encrypt(testKey, originalContent);
//        byte[] topics = Encryption.encrypt(testKey, originalTopics);
//
//        // Insert
//        db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                testUserID, "2024-09-01", content, topics);
//
//        // Retrieve via getJournalEntriesByUserID
//        List<JournalEntry> entries = db.getJournalEntriesByUserID(testUserID);
//        assertEquals(1, entries.size());
//        int entryId = entries.get(0).getJournalID();
//
//        // Retrieve via getJournalEntry
//        JournalEntry byId = db.getJournalEntry(entryId);
//        assertNotNull(byId);
//        assertEquals(originalContent, byId.getContent(testKey));
//        assertEquals(originalTopics, byId.getTopics(testKey));
//
//        // Retrieve via getJournalEntryForDate
//        String query = "SELECT * FROM JournalEntries WHERE UserID = ? AND Date = ?";
//        JournalEntry byDate = db.getJournalEntryForDate(query, testUserID, "2024-09-01");
//        assertNotNull(byDate);
//        assertEquals(entryId, byDate.getJournalID());
//
//        // Remove
//        db.removeJournalEntry(testUserID, "2024-09-01");
//
//        // Verify removed
//        assertNull(db.getJournalEntry(entryId));
//        assertEquals(0, db.getJournalEntriesByUserID(testUserID).size());
//    }
//
//    @Test
//    @Order(56)
//    @DisplayName("Multiple inserts and removes maintain consistency")
//    void testMultipleInsertsAndRemoves() throws Exception {
//        // Insert 5 entries
//        for (int i = 1; i <= 5; i++) {
//            byte[] content = Encryption.encrypt(testKey, "Entry " + i);
//            byte[] topics = Encryption.encrypt(testKey, "batch");
//            db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                    testUserID, "2024-09-" + String.format("%02d", i), content, topics);
//        }
//
//        assertEquals(5, db.getJournalEntriesByUserID(testUserID).size());
//
//        // Remove 2 entries
//        db.removeJournalEntry(testUserID, "2024-09-02");
//        db.removeJournalEntry(testUserID, "2024-09-04");
//
//        List<JournalEntry> remaining = db.getJournalEntriesByUserID(testUserID);
//        assertEquals(3, remaining.size());
//
//        // Verify correct entries remain
//        assertTrue(remaining.stream().anyMatch(e -> e.getDate().equals("2024-09-01")));
//        assertFalse(remaining.stream().anyMatch(e -> e.getDate().equals("2024-09-02")));
//        assertTrue(remaining.stream().anyMatch(e -> e.getDate().equals("2024-09-03")));
//        assertFalse(remaining.stream().anyMatch(e -> e.getDate().equals("2024-09-04")));
//        assertTrue(remaining.stream().anyMatch(e -> e.getDate().equals("2024-09-05")));
//    }
//
//    @Test
//    @Order(57)
//    @DisplayName("Long content stored and retrieved correctly")
//    void testLongContent() throws Exception {
//        String longContent = "A".repeat(10000);
//
//        byte[] content = Encryption.encrypt(testKey, longContent);
//        byte[] topics = Encryption.encrypt(testKey, "long");
//
//        db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                testUserID, "2024-09-10", content, topics);
//
//        List<JournalEntry> entries = db.getJournalEntriesByUserID(testUserID);
//        assertEquals(longContent, entries.get(0).getContent(testKey));
//    }
//
//    @Test
//    @Order(58)
//    @DisplayName("Empty content stored and retrieved correctly")
//    void testEmptyContent() throws Exception {
//        byte[] content = Encryption.encrypt(testKey, "");
//        byte[] topics = Encryption.encrypt(testKey, "empty");
//
//        db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
//                testUserID, "2024-09-11", content, topics);
//
//        List<JournalEntry> entries = db.getJournalEntriesByUserID(testUserID);
//        assertEquals(1, entries.size());
//        assertEquals("", entries.get(0).getContent(testKey));
//    }
//
//    @Test
//    @Order(95)
//    @DisplayName("Full resource lifecycle: add topics, add resource, retrieve, clear")
//    void testResourceFullLifecycle() throws SQLException {
//        // Add topics
//        db.addTopic("Lifecycle1");
//        db.addTopic("Lifecycle2");
//
//        assertNotNull(db.getTopic("Lifecycle1"));
//        assertNotNull(db.getTopic("Lifecycle2"));
//        assertEquals(2, db.getAllTopics().size());
//
//        // Add resource linked to both topics
//        db.addResource(
//                List.of("Lifecycle1", "Lifecycle2"),
//                "Lifecycle Resource", "Summary", "Advice", "img.png", "Scenario", "https://lifecycle.com"
//        );
//
//        // Retrieve via both topics
//        List<Resource> res1 = db.getResourcesForTopic("Lifecycle1");
//        List<Resource> res2 = db.getResourcesForTopic("Lifecycle2");
//        assertEquals(1, res1.size());
//        assertEquals(1, res2.size());
//        assertEquals(res1.get(0).getResourceID(), res2.get(0).getResourceID());
//
//        // Clear
//        db.clearDatabase();
//
//        // Verify all gone
//        assertTrue(db.getAllTopics().isEmpty());
//        assertTrue(db.getResourcesForTopic("Lifecycle1").isEmpty());
//        assertTrue(db.getResourcesForTopic("Lifecycle2").isEmpty());
//    }
//}