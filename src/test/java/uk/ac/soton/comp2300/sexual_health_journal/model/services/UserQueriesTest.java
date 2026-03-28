package uk.ac.soton.comp2300.sexual_health_journal.model.services;

import org.junit.jupiter.api.*;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.Preferences;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.User;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.Database;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.UserQueries;

import javax.crypto.SecretKey;
import java.io.File;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UserQueriesTest {

    private static Database db;
    private static UserQueries userQueries;
    private static final String TEST_DB_PATH = "test_user_queries_junit.db";

    @BeforeAll
    static void setUp() throws Exception {
        File testDbFile = new File(TEST_DB_PATH);
        if (testDbFile.exists()) {
            testDbFile.delete();
        }

        db = new Database(TEST_DB_PATH);
        db.createDatabase();
        userQueries = new UserQueries(db);
    }

    @AfterAll
    static void tearDown() {
        File testDbFile = new File(TEST_DB_PATH);
        if (testDbFile.exists()) {
            testDbFile.delete();
        }
    }

    @BeforeEach
    void cleanDatabase() throws SQLException {
        db.executeUpdate("DELETE FROM Preferences");
        db.executeUpdate("DELETE FROM JournalEntries");
        db.executeUpdate("DELETE FROM Users");
    }

    // Helper to create a default Preferences object
    private Preferences makePrefs(boolean general, boolean processing, boolean deletion, boolean contrast) {
        return new Preferences(0, general, processing, deletion, contrast);
    }

    // ========================================================================
    // REGISTER USER - SUCCESSFUL REGISTRATION TESTS
    // ========================================================================

    @Test
    @Order(1)
    @DisplayName("Register a new user successfully")
    void testRegisterNewUser() throws Exception {
        userQueries.registerUser("alice", "password123", "Prefer Not to Say", null, null, makePrefs(true, true, false, false));

        User user = db.getUser("alice");
        assertNotNull(user);
        assertEquals("alice", user.getUserName());
    }

    @Test
    @Order(2)
    @DisplayName("Registered user has a positive user ID")
    void testRegisteredUserHasPositiveId() throws Exception {
        userQueries.registerUser("bob", "password123", "Prefer Not to Say", null, null, makePrefs(true, true, false, false));

        User user = db.getUser("bob");
        assertNotNull(user);
        assertTrue(user.getUserID() > 0);
    }

    @Test
    @Order(3)
    @DisplayName("Registered user has hash and salt stored")
    void testRegisteredUserHasHashAndSalt() throws Exception {
        userQueries.registerUser("charlie", "password123", "Prefer Not to Say", null, null, makePrefs(true, true, false, false));

        User user = db.getUser("charlie");
        assertNotNull(user);
        assertNotNull(user.getHash());
        assertNotNull(user.getSaltHash());
        assertFalse(user.getHash().isEmpty());
        assertFalse(user.getSaltHash().isEmpty());
    }

    @Test
    @Order(4)
    @DisplayName("Registered user password is not stored in plaintext")
    void testPasswordNotStoredPlaintext() throws Exception {
        String password = "password123";
        userQueries.registerUser("diana", password, "Prefer Not to Say", null, null, makePrefs(true, true, false, false));

        User user = db.getUser("diana");
        assertNotNull(user);
        assertNotEquals(password, user.getHash());
    }

    @Test
    @Order(5)
    @DisplayName("Register creates preferences for the user")
    void testRegisterCreatesPreferences() throws Exception {
        userQueries.registerUser("eve", "password123", "Prefer Not to Say", null, null, makePrefs(true, false, true, false));

        User user = db.getUser("eve");
        assertNotNull(user);

        Preferences prefs = db.getPreferences(user.getUserID());
        assertNotNull(prefs);
        assertTrue(prefs.generalTermsProperty().get());
        assertFalse(prefs.isJournalProcessing());
        assertTrue(prefs.journalDeletionProperty().get());
    }

    @Test
    @Order(6)
    @DisplayName("Register with all preferences false")
    void testRegisterWithAllPrefsFalse() throws Exception {
        userQueries.registerUser("frank", "password123", "Prefer Not to Say", null, null, makePrefs(false, false, false, false));

        User user = db.getUser("frank");
        Preferences prefs = db.getPreferences(user.getUserID());

        assertNotNull(prefs);
        assertFalse(prefs.generalTermsProperty().get());
        assertFalse(prefs.isJournalProcessing());
        assertFalse(prefs.journalDeletionProperty().get());
    }

    @Test
    @Order(7)
    @DisplayName("Register with all preferences true")
    void testRegisterWithAllPrefsTrue() throws Exception {
        userQueries.registerUser("grace", "password123", "Prefer Not to Say", null, null, makePrefs(true, true, true, true));

        User user = db.getUser("grace");
        Preferences prefs = db.getPreferences(user.getUserID());

        assertNotNull(prefs);
        assertTrue(prefs.generalTermsProperty().get());
        assertTrue(prefs.isJournalProcessing());
        assertTrue(prefs.journalDeletionProperty().get());
        assertTrue(prefs.highContrastColourProperty().get());
    }

    @Test
    @Order(8)
    @DisplayName("Register multiple users successfully")
    void testRegisterMultipleUsers() throws Exception {
        userQueries.registerUser("user1", "password123", "Prefer Not to Say", null, null, makePrefs(true, true, false, false));
        userQueries.registerUser("user2", "password456", "Prefer Not to Say", null, null, makePrefs(false, true, true, false));
        userQueries.registerUser("user3", "password789", "Prefer Not to Say", null, null, makePrefs(true, false, false, false));

        assertNotNull(db.getUser("user1"));
        assertNotNull(db.getUser("user2"));
        assertNotNull(db.getUser("user3"));
    }

    @Test
    @Order(9)
    @DisplayName("Multiple registered users get unique IDs")
    void testMultipleUsersGetUniqueIds() throws Exception {
        userQueries.registerUser("uniqueA", "password123", "Prefer Not to Say", null, null, makePrefs(true, true, false, false));
        userQueries.registerUser("uniqueB", "password456", "Prefer Not to Say", null, null, makePrefs(true, true, false, false));

        User userA = db.getUser("uniqueA");
        User userB = db.getUser("uniqueB");

        assertNotEquals(userA.getUserID(), userB.getUserID());
    }

    @Test
    @Order(10)
    @DisplayName("Different users with same password get different hashes")
    void testSamePasswordDifferentHashes() throws Exception {
        String sharedPassword = "samePassword123";
        userQueries.registerUser("hashA", sharedPassword, "Prefer Not to Say", null, null, makePrefs(true, true, false, false));
        userQueries.registerUser("hashB", sharedPassword, "Prefer Not to Say", null, null, makePrefs(true, true, false, false));

        User userA = db.getUser("hashA");
        User userB = db.getUser("hashB");

        // Different salts should produce different hashes
        assertNotEquals(userA.getSaltHash(), userB.getSaltHash());
        assertNotEquals(userA.getHash(), userB.getHash());
    }

    @Test
    @Order(11)
    @DisplayName("Register user with exactly 8 character password succeeds")
    void testRegisterWithMinLengthPassword() throws Exception {
        assertDoesNotThrow(() ->
                userQueries.registerUser("minpass", "12345678", "Prefer Not to Say", null, null, makePrefs(true, true, false, false)));

        assertNotNull(db.getUser("minpass"));
    }

    @Test
    @Order(12)
    @DisplayName("Register user with very long password succeeds")
    void testRegisterWithLongPassword() throws Exception {
        String longPassword = "a".repeat(200);
        assertDoesNotThrow(() ->
                userQueries.registerUser("longpass", longPassword, "Prefer Not to Say", null, null, makePrefs(true, true, false, false)));

        assertNotNull(db.getUser("longpass"));
    }

    @Test
    @Order(13)
    @DisplayName("Register user with special characters in username")
    void testRegisterWithSpecialCharsUsername() throws Exception {
        assertDoesNotThrow(() ->
                userQueries.registerUser("user-name_123.test", "password123", "Prefer Not to Say", null, null, makePrefs(true, true, false, false)));

        assertNotNull(db.getUser("user-name_123.test"));
    }

    @Test
    @Order(14)
    @DisplayName("Register user with Unicode username")
    void testRegisterWithUnicodeUsername() throws Exception {
        assertDoesNotThrow(() ->
                userQueries.registerUser("用户名", "password123", "Prefer Not to Say", null, null, makePrefs(true, true, false, false)));

        assertNotNull(db.getUser("用户名"));
    }

    @Test
    @Order(15)
    @DisplayName("Register user with special characters in password")
    void testRegisterWithSpecialCharsPassword() throws Exception {
        assertDoesNotThrow(() ->
                userQueries.registerUser("specialpass", "p@$$w0rd!#%&", "Prefer Not to Say", null, null, makePrefs(true, true, false, false)));

        assertNotNull(db.getUser("specialpass"));
    }

    // ========================================================================
    // REGISTER USER - VALIDATION AND ERROR TESTS
    // ========================================================================

    @Test
    @Order(16)
    @DisplayName("Register with duplicate username throws exception")
    void testRegisterDuplicateUsername() throws Exception {
        userQueries.registerUser("duplicate", "password123", "Prefer Not to Say", null, null, makePrefs(true, true, false, false));

        Exception exception = assertThrows(Exception.class, () ->
                userQueries.registerUser("duplicate", "differentPass123", "Prefer Not to Say", null, null, makePrefs(false, false, false, false)));

        assertEquals("Username already in use", exception.getMessage());
    }

    @Test
    @Order(17)
    @DisplayName("Duplicate registration doesn't overwrite existing user")
    void testDuplicateRegistrationDoesntOverwrite() throws Exception {
        userQueries.registerUser("protect", "password123", "Prefer Not to Say", null, null, makePrefs(true, true, false, false));
        User originalUser = db.getUser("protect");
        int originalId = originalUser.getUserID();
        String originalHash = originalUser.getHash();

        try {
            userQueries.registerUser("protect", "newpassword123", "Prefer Not to Say", null, null, makePrefs(false, false, true, false));
        } catch (Exception ignored) {
        }

        User afterAttempt = db.getUser("protect");
        assertEquals(originalId, afterAttempt.getUserID());
        assertEquals(originalHash, afterAttempt.getHash());
    }

    @Test
    @Order(18)
    @DisplayName("Duplicate registration doesn't overwrite preferences")
    void testDuplicateRegistrationDoesntOverwritePrefs() throws Exception {
        userQueries.registerUser("protectprefs", "password123", "Prefer Not to Say", null, null, makePrefs(true, false, true, false));
        User user = db.getUser("protectprefs");

        try {
            userQueries.registerUser("protectprefs", "newpassword123", "Prefer Not to Say", null, null, makePrefs(false, true, false, false));
        } catch (Exception ignored) {
        }

        Preferences prefs = db.getPreferences(user.getUserID());
        assertTrue(prefs.generalTermsProperty().get());
        assertFalse(prefs.isJournalProcessing());
        assertTrue(prefs.journalDeletionProperty().get());
    }

    @Test
    @Order(19)
    @DisplayName("Register with password shorter than 8 characters throws exception")
    void testRegisterShortPassword() {
        Exception exception = assertThrows(Exception.class, () ->
                userQueries.registerUser("shortpw", "1234567", "Prefer Not to Say", null, null, makePrefs(true, true, false, false)));

        assertEquals("Password too short", exception.getMessage());
    }

    @Test
    @Order(20)
    @DisplayName("Register with 7 character password throws exception")
    void testRegisterSevenCharPassword() {
        Exception exception = assertThrows(Exception.class, () ->
                userQueries.registerUser("sevenpw", "abcdefg", "Prefer Not to Say", null, null, makePrefs(true, true, false, false)));

        assertEquals("Password too short", exception.getMessage());
    }

    @Test
    @Order(21)
    @DisplayName("Register with 1 character password throws exception")
    void testRegisterOneCharPassword() {
        Exception exception = assertThrows(Exception.class, () ->
                userQueries.registerUser("onepw", "a", "Prefer Not to Say", null, null, makePrefs(true, true, false, false)));

        assertEquals("Password too short", exception.getMessage());
    }

    @Test
    @Order(22)
    @DisplayName("Register with empty password throws exception")
    void testRegisterEmptyPassword() {
        Exception exception = assertThrows(Exception.class, () ->
                userQueries.registerUser("emptypw", "", "Prefer Not to Say", null, null, makePrefs(true, true, false, false)));

        assertEquals("Password too short", exception.getMessage());
    }

    @Test
    @Order(23)
    @DisplayName("Short password doesn't create a user in the database")
    void testShortPasswordDoesntCreateUser() throws SQLException {
        try {
            userQueries.registerUser("ghostuser", "short", "Prefer Not to Say", null, null, makePrefs(true, true, false, false));
        } catch (Exception ignored) {
        }

        assertNull(db.getUser("ghostuser"));
    }

    @Test
    @Order(24)
    @DisplayName("Short password doesn't create preferences")
    void testShortPasswordDoesntCreatePrefs() throws Exception {
        try {
            userQueries.registerUser("ghostprefs", "short", "Prefer Not to Say", null, null, makePrefs(true, true, false, false));
        } catch (Exception ignored) {
        }

        assertNull(db.getUser("ghostprefs"));
    }

    // ========================================================================
    // REGISTER USER - SQL INJECTION TESTS
    // ========================================================================

    @Test
    @Order(25)
    @DisplayName("SQL injection in username is prevented")
    void testSqlInjectionInUsername() throws Exception {
        String maliciousUsername = "'; DROP TABLE Users; --";

        assertDoesNotThrow(() ->
                userQueries.registerUser(maliciousUsername, "password123", "Prefer Not to Say", null, null, makePrefs(true, true, false, false)));

        // Table should still exist
        assertNotNull(db.getUser(maliciousUsername));
    }

    @Test
    @Order(26)
    @DisplayName("SQL injection in password is prevented")
    void testSqlInjectionInPassword() throws Exception {
        assertDoesNotThrow(() ->
                userQueries.registerUser("safeuser", "'; DROP TABLE Users; --password", "Prefer Not to Say", null, null, makePrefs(true, true, false, false)));

        assertNotNull(db.getUser("safeuser"));
    }

    // ========================================================================
    // REGISTER USER - TRANSACTION ATOMICITY TESTS
    // ========================================================================

    @Test
    @Order(27)
    @DisplayName("Successful registration creates both user and preferences atomically")
    void testRegistrationAtomicity() throws Exception {
        userQueries.registerUser("atomic", "password123", "Prefer Not to Say", null, null, makePrefs(true, false, true, false));

        User user = db.getUser("atomic");
        assertNotNull(user);

        Preferences prefs = db.getPreferences(user.getUserID());
        assertNotNull(prefs);
        assertEquals(user.getUserID(), prefs.getUserID());
    }

    // ========================================================================
    // VERIFY LOGIN - SUCCESSFUL LOGIN TESTS
    // ========================================================================

    @Test
    @Order(28)
    @DisplayName("Verify login with correct credentials returns a key")
    void testVerifyLoginCorrectCredentials() throws Exception {
        userQueries.registerUser("loginuser", "password123", "Prefer Not to Say", null, null, makePrefs(true, true, false, false));

        SecretKey key = userQueries.verifyLogin("loginuser", "password123");
        assertNotNull(key);
    }

    @Test
    @Order(29)
    @DisplayName("Verify login returns a valid encryption key")
    void testVerifyLoginReturnsValidKey() throws Exception {
        userQueries.registerUser("keyuser", "password123", "Prefer Not to Say", null, null, makePrefs(true, true, false, false));

        SecretKey key = userQueries.verifyLogin("keyuser", "password123");
        assertNotNull(key);
        assertNotNull(key.getEncoded());
        assertTrue(key.getEncoded().length > 0);
    }

    @Test
    @Order(30)
    @DisplayName("Verify login key can encrypt and decrypt data")
    void testVerifyLoginKeyWorksForEncryption() throws Exception {
        userQueries.registerUser("cryptouser", "password123", "Prefer Not to Say", null, null, makePrefs(true, true, false, false));

        SecretKey key = userQueries.verifyLogin("cryptouser", "password123");

        String original = "Test message for encryption";
        byte[] encrypted = Encryption.encrypt(key, original);
        String decrypted = Encryption.decrypt(key, encrypted);

        assertEquals(original, decrypted);
    }

    @Test
    @Order(31)
    @DisplayName("Verify login returns consistent key for same credentials")
    void testVerifyLoginConsistentKey() throws Exception {
        userQueries.registerUser("consistent", "password123", "Prefer Not to Say", null, null, makePrefs(true, true, false, false));

        SecretKey key1 = userQueries.verifyLogin("consistent", "password123");
        SecretKey key2 = userQueries.verifyLogin("consistent", "password123");

        assertArrayEquals(key1.getEncoded(), key2.getEncoded());
    }

    @Test
    @Order(32)
    @DisplayName("Verify login with special characters in password")
    void testVerifyLoginSpecialCharsPassword() throws Exception {
        String specialPass = "p@$$w0rd!#%&";
        userQueries.registerUser("speciallogin", specialPass, "Prefer Not to Say", null, null, makePrefs(true, true, false, false));

        SecretKey key = userQueries.verifyLogin("speciallogin", specialPass);
        assertNotNull(key);
    }

    @Test
    @Order(33)
    @DisplayName("Verify login with long password")
    void testVerifyLoginLongPassword() throws Exception {
        String longPass = "a".repeat(200);
        userQueries.registerUser("longlogin", longPass, "Prefer Not to Say", null, null, makePrefs(true, true, false, false));

        SecretKey key = userQueries.verifyLogin("longlogin", longPass);
        assertNotNull(key);
    }

    @Test
    @Order(34)
    @DisplayName("Verify login with Unicode username")
    void testVerifyLoginUnicodeUsername() throws Exception {
        userQueries.registerUser("ユーザー", "password123", "Prefer Not to Say", null, null, makePrefs(true, true, false, false));

        SecretKey key = userQueries.verifyLogin("ユーザー", "password123");
        assertNotNull(key);
    }

    // ========================================================================
    // VERIFY LOGIN - FAILED LOGIN TESTS
    // ========================================================================

    @Test
    @Order(35)
    @DisplayName("Verify login with wrong password throws exception")
    void testVerifyLoginWrongPassword() throws Exception {
        userQueries.registerUser("wrongpw", "password123", "Prefer Not to Say", null, null, makePrefs(true, true, false, false));

        Exception exception = assertThrows(Exception.class, () ->
                userQueries.verifyLogin("wrongpw", "wrongpassword"));

        assertEquals("Invalid password", exception.getMessage());
    }

    @Test
    @Order(36)
    @DisplayName("Verify login with non-existent username throws exception")
    void testVerifyLoginNonExistentUser() {
        Exception exception = assertThrows(Exception.class, () ->
                userQueries.verifyLogin("nonexistent", "password123"));

        assertEquals("User not found", exception.getMessage());
    }

    @Test
    @Order(37)
    @DisplayName("Verify login with empty username throws exception")
    void testVerifyLoginEmptyUsername() {
        Exception exception = assertThrows(Exception.class, () ->
                userQueries.verifyLogin("", "password123"));

        assertEquals("User not found", exception.getMessage());
    }

    @Test
    @Order(38)
    @DisplayName("Verify login with empty password throws exception")
    void testVerifyLoginEmptyPassword() throws Exception {
        userQueries.registerUser("emptypwlogin", "password123", "Prefer Not to Say", null, null, makePrefs(true, true, false, false));

        Exception exception = assertThrows(Exception.class, () ->
                userQueries.verifyLogin("emptypwlogin", ""));

        assertEquals("Invalid password", exception.getMessage());
    }

    @Test
    @Order(39)
    @DisplayName("Verify login is case-sensitive for username")
    void testVerifyLoginCaseSensitiveUsername() throws Exception {
        userQueries.registerUser("CaseSensitive", "password123", "Prefer Not to Say", null, null, makePrefs(true, true, false, false));

        Exception exception = assertThrows(Exception.class, () ->
                userQueries.verifyLogin("casesensitive", "password123"));

        assertEquals("User not found", exception.getMessage());
    }

    @Test
    @Order(40)
    @DisplayName("Verify login is case-sensitive for password")
    void testVerifyLoginCaseSensitivePassword() throws Exception {
        userQueries.registerUser("casepass", "Password123", "Prefer Not to Say", null, null, makePrefs(true, true, false, false));

        Exception exception = assertThrows(Exception.class, () ->
                userQueries.verifyLogin("casepass", "password123"));

        assertEquals("Invalid password", exception.getMessage());
    }

    @Test
    @Order(41)
    @DisplayName("Verify login with password that has leading/trailing spaces")
    void testVerifyLoginPasswordWithSpaces() throws Exception {
        userQueries.registerUser("spaceuser", "password123", "Prefer Not to Say", null, null, makePrefs(true, true, false, false));

        Exception exception = assertThrows(Exception.class, () ->
                userQueries.verifyLogin("spaceuser", " password123 "));

        assertEquals("Invalid password", exception.getMessage());
    }

    @Test
    @Order(42)
    @DisplayName("Verify login with similar but different password")
    void testVerifyLoginSimilarPassword() throws Exception {
        userQueries.registerUser("similar", "password123", "Prefer Not to Say", null, null, makePrefs(true, true, false, false));

        Exception exception = assertThrows(Exception.class, () ->
                userQueries.verifyLogin("similar", "password124"));

        assertEquals("Invalid password", exception.getMessage());
    }

    // ========================================================================
    // VERIFY LOGIN - SQL INJECTION TESTS
    // ========================================================================

    @Test
    @Order(43)
    @DisplayName("SQL injection in login username is prevented")
    void testVerifyLoginSqlInjectionUsername() {
        Exception exception = assertThrows(Exception.class, () ->
                userQueries.verifyLogin("' OR '1'='1", "password123"));

        assertEquals("User not found", exception.getMessage());
    }

    @Test
    @Order(44)
    @DisplayName("SQL injection in login password is prevented")
    void testVerifyLoginSqlInjectionPassword() throws Exception {
        userQueries.registerUser("sqlinject", "password123", "Prefer Not to Say", null, null, makePrefs(true, true, false, false));

        Exception exception = assertThrows(Exception.class, () ->
                userQueries.verifyLogin("sqlinject", "' OR '1'='1"));

        assertEquals("Invalid password", exception.getMessage());
    }

    // ========================================================================
    // VERIFY LOGIN - KEY ISOLATION TESTS
    // ========================================================================

    @Test
    @Order(45)
    @DisplayName("Different users get different encryption keys")
    void testDifferentUsersGetDifferentKeys() throws Exception {
        userQueries.registerUser("keyUserA", "password123", "Prefer Not to Say", null, null, makePrefs(true, true, false, false));
        userQueries.registerUser("keyUserB", "password123", "Prefer Not to Say", null, null, makePrefs(true, true, false, false));

        SecretKey keyA = userQueries.verifyLogin("keyUserA", "password123");
        SecretKey keyB = userQueries.verifyLogin("keyUserB", "password123");

        // Even with same password, different salts should produce different keys
        assertFalse(java.util.Arrays.equals(keyA.getEncoded(), keyB.getEncoded()));
    }

    @Test
    @Order(46)
    @DisplayName("One user's key cannot decrypt another user's data")
    void testCrossUserKeyDecryptionFails() throws Exception {
        userQueries.registerUser("encryptA", "passwordAAA", "Prefer Not to Say", null, null, makePrefs(true, true, false, false));
        userQueries.registerUser("encryptB", "passwordBBB", "Prefer Not to Say", null, null, makePrefs(true, true, false, false));

        SecretKey keyA = userQueries.verifyLogin("encryptA", "passwordAAA");
        SecretKey keyB = userQueries.verifyLogin("encryptB", "passwordBBB");

        String secret = "User A's secret data";
        byte[] encrypted = Encryption.encrypt(keyA, secret);

        // User B's key should not be able to decrypt User A's data
        assertThrows(Exception.class, () -> Encryption.decrypt(keyB, encrypted));
    }

    // ========================================================================
    // INTEGRATION TESTS
    // ========================================================================

    @Test
    @Order(47)
    @DisplayName("Full registration and login cycle")
    void testFullRegistrationAndLoginCycle() throws Exception {
        String username = "fullcycle";
        String password = "password123";
        Preferences prefs = makePrefs(true, false, true, false);

        // Register
        userQueries.registerUser(username, password, "Prefer Not to Say", null, null, prefs);

        // Verify user exists
        User user = db.getUser(username);
        assertNotNull(user);
        assertEquals(username, user.getUserName());

        // Verify preferences exist
        Preferences storedPrefs = db.getPreferences(user.getUserID());
        assertNotNull(storedPrefs);
        assertTrue(storedPrefs.generalTermsProperty().get());
        assertFalse(storedPrefs.isJournalProcessing());
        assertTrue(storedPrefs.journalDeletionProperty().get());

        // Login
        SecretKey key = userQueries.verifyLogin(username, password);
        assertNotNull(key);

        // Use key for encryption
        String message = "Encrypted journal entry";
        byte[] encrypted = Encryption.encrypt(key, message);
        String decrypted = Encryption.decrypt(key, encrypted);
        assertEquals(message, decrypted);
    }

    @Test
    @Order(48)
    @DisplayName("Register, login, and verify key consistency with journal encryption")
    void testRegisterLoginEncryptJournal() throws Exception {
        String username = "journaluser";
        String password = "securePass123";

        userQueries.registerUser(username, password, "Prefer Not to Say", null, null, makePrefs(true, true, true, false));

        // Login and get key
        SecretKey key = userQueries.verifyLogin(username, password);

        // Simulate journal entry encryption
        String content = "My private journal entry with sensitive content";
        String topics = "health,wellness,personal";

        byte[] encryptedContent = Encryption.encrypt(key, content);
        byte[] encryptedTopics = Encryption.encrypt(key, topics);

        // Store in database
        User user = db.getUser(username);
        db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
                user.getUserID(), "2024-01-01", encryptedContent, encryptedTopics);

        // Login again and verify decryption
        SecretKey key2 = userQueries.verifyLogin(username, password);
        var entries = db.getJournalEntriesByUserID(user.getUserID());
        assertEquals(1, entries.size());
        assertEquals(content, entries.get(0).getContent(key2));
        assertEquals(topics, entries.get(0).getTopics(key2));
    }

    @Test
    @Order(49)
    @DisplayName("Failed login doesn't affect subsequent successful login")
    void testFailedLoginDoesntAffectSubsequent() throws Exception {
        userQueries.registerUser("resilient", "password123", "Prefer Not to Say", null, null, makePrefs(true, true, false, false));

        // Failed login attempt
        assertThrows(Exception.class, () ->
                userQueries.verifyLogin("resilient", "wrongpassword"));

        // Successful login should still work
        SecretKey key = userQueries.verifyLogin("resilient", "password123");
        assertNotNull(key);
    }

    @Test
    @Order(50)
    @DisplayName("Multiple failed logins don't lock the account")
    void testMultipleFailedLoginsDontLock() throws Exception {
        userQueries.registerUser("notlocked", "password123", "Prefer Not to Say", null, null, makePrefs(true, true, false, false));

        for (int i = 0; i < 10; i++) {
            int finalI = i;
            assertThrows(Exception.class, () ->
                    userQueries.verifyLogin("notlocked", "wrong" + finalI));
        }

        // Should still be able to login
        SecretKey key = userQueries.verifyLogin("notlocked", "password123");
        assertNotNull(key);
    }
}