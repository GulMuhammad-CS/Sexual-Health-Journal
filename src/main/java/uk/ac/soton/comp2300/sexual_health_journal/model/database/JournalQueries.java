package uk.ac.soton.comp2300.sexual_health_journal.model.database;

import uk.ac.soton.comp2300.sexual_health_journal.model.data.JournalEntry;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.User;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.Encryption;

import javax.crypto.SecretKey;
import java.io.File;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class JournalQueries {

    private Database database;

    public JournalQueries (Database database) {
        this.database = database;
    }

    public void saveEntry(JournalEntry journal) throws SQLException {
        String insertSql = "INSERT OR REPLACE INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)";
        database.executeUpdate(insertSql, journal.getUserID(), journal.getDate(), journal.getencContents(), journal.getencTopics() );
    }

    public JournalEntry getEntry(int id) throws Exception {
        JournalEntry journalEntry = database.getJournalEntry(id);
        if (journalEntry == null) {
            throw new Exception("Journal doesn't exist");
        }
        return journalEntry;
    }

    public void deleteEntry(int id) throws Exception {
        JournalEntry journalEntry = getEntry(id);
        if (journalEntry == null) {
            throw new Exception("Journal doesn't exist");
        }

        String sqlStatement =  "DELETE FROM JournalEntries WHERE JournalID = ?";
        database.executeUpdate(sqlStatement, id);
    }

    public List<JournalEntry> getAllEntries(int userid) throws Exception {
        return database.getJournalEntriesByUserID(userid);
    }

    public boolean journalEntryForDate(int userid, String date) throws Exception {
        String sqlStatement =  "SELECT * FROM JournalEntries WHERE UserID = ? AND Date = ?";
        return database.getJournalEntryForDate(sqlStatement, userid, date) != null;
    }


    public static void main(String[] args) {
        int passed = 0;
        int failed = 0;

        String testDbPath = "test_journal_queries.db";
        Database db = null;
        JournalQueries journalQueries = null;

        // Test credentials
        String testPassword = "testPassword123";
        String testSalt = null;
        SecretKey testKey = null;
        int testUserID = 0;

        try {
            // Setup
            System.out.println("=".repeat(60));
            System.out.println("JOURNAL QUERIES TESTS");
            System.out.println("=".repeat(60));

            // Clean up any existing test database
            File testDbFile = new File(testDbPath);
            if (testDbFile.exists()) {
                testDbFile.delete();
            }

            db = new Database(testDbPath);
            db.createDatabase();
            journalQueries = new JournalQueries(db);

            // Generate salt and encryption key
            testSalt = Encryption.generateSalt();
            testKey = Encryption.generateKey(testPassword, testSalt);

            // Insert a test user
            String testHash = Encryption.hashPassword(testPassword, testSalt);
            db.executeUpdate("INSERT INTO Users (UserName, PreferenceID, Hash, SaltHash) VALUES (?, ?, ?, ?)",
                    "testUser", 1, testHash, testSalt);
            User testUser = db.getUser("testUser");
            testUserID = testUser.getUserID();

            System.out.println("Setup complete:");
            System.out.println("  Test UserID: " + testUserID);
            System.out.println("  Encryption key generated successfully");

            // ============================================================
            // SAVE ENTRY TESTS
            // ============================================================
            System.out.println("\n" + "=".repeat(60));
            System.out.println("SAVE ENTRY TESTS");
            System.out.println("=".repeat(60));

            // Test 1: Save a new journal entry
            System.out.println("\n--- Test 1: Save a new journal entry ---");
            try {
                byte[] encContent = Encryption.encrypt(testKey, "My first journal entry");
                byte[] encTopics = Encryption.encrypt(testKey, "health,wellness");

                JournalEntry entry = new JournalEntry(0, testUserID, "2024-01-15", encContent, encTopics);
                journalQueries.saveEntry(entry);

                // Verify it was saved
                JournalEntry retrieved = journalQueries.getEntry(1);
                if (retrieved != null) {
                    System.out.println("PASS: Journal entry saved successfully");
                    passed++;
                } else {
                    System.out.println("FAIL: Entry not found after save");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 2: Save entry and verify content is correct
            System.out.println("\n--- Test 2: Saved entry content is correct ---");
            try {
                byte[] encContent = Encryption.encrypt(testKey, "Content to verify");
                byte[] encTopics = Encryption.encrypt(testKey, "verification");

                JournalEntry entry = new JournalEntry(0, testUserID, "2024-01-16", encContent, encTopics);
                journalQueries.saveEntry(entry);

                JournalEntry retrieved = journalQueries.getEntry(2);
                String decryptedContent = retrieved.getContent(testKey);
                String decryptedTopics = retrieved.getTopics(testKey);

                if (decryptedContent.equals("Content to verify") && decryptedTopics.equals("verification")) {
                    System.out.println("PASS: Content and topics match");
                    passed++;
                } else {
                    System.out.println("FAIL: Content mismatch");
                    System.out.println("  Content: " + decryptedContent);
                    System.out.println("  Topics: " + decryptedTopics);
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 3: Save multiple entries
            System.out.println("\n--- Test 3: Save multiple entries ---");
            try {
                for (int i = 3; i <= 6; i++) {
                    byte[] encContent = Encryption.encrypt(testKey, "Entry number " + i);
                    byte[] encTopics = Encryption.encrypt(testKey, "topic" + i);
                    JournalEntry entry = new JournalEntry(0, testUserID, "2024-01-" + String.format("%02d", 15 + i), encContent, encTopics);
                    journalQueries.saveEntry(entry);
                }

                // Verify all entries exist
                boolean allExist = true;
                for (int i = 3; i <= 6; i++) {
                    try {
                        JournalEntry retrieved = journalQueries.getEntry(i);
                        if (retrieved == null) {
                            allExist = false;
                            break;
                        }
                    } catch (Exception e) {
                        allExist = false;
                        break;
                    }
                }

                if (allExist) {
                    System.out.println("PASS: All multiple entries saved successfully");
                    passed++;
                } else {
                    System.out.println("FAIL: Some entries not found");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 4: Save entry with special characters
            System.out.println("\n--- Test 4: Save entry with special characters ---");
            try {
                String specialContent = "Content with \"quotes\", 'apostrophes', <tags>, & symbols; -- SQL";
                byte[] encContent = Encryption.encrypt(testKey, specialContent);
                byte[] encTopics = Encryption.encrypt(testKey, "special");

                JournalEntry entry = new JournalEntry(0, testUserID, "2024-01-22", encContent, encTopics);
                journalQueries.saveEntry(entry);

                JournalEntry retrieved = journalQueries.getEntry(7);
                String decrypted = retrieved.getContent(testKey);

                if (decrypted.equals(specialContent)) {
                    System.out.println("PASS: Special characters preserved");
                    passed++;
                } else {
                    System.out.println("FAIL: Special characters corrupted");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 5: Save entry with Unicode content
            System.out.println("\n--- Test 5: Save entry with Unicode content ---");
            try {
                String unicodeContent = "日本語テスト 🎉 émoji тест العربية";
                byte[] encContent = Encryption.encrypt(testKey, unicodeContent);
                byte[] encTopics = Encryption.encrypt(testKey, "unicode");

                JournalEntry entry = new JournalEntry(0, testUserID, "2024-01-23", encContent, encTopics);
                journalQueries.saveEntry(entry);

                JournalEntry retrieved = journalQueries.getEntry(8);
                String decrypted = retrieved.getContent(testKey);

                if (decrypted.equals(unicodeContent)) {
                    System.out.println("PASS: Unicode content preserved");
                    passed++;
                } else {
                    System.out.println("FAIL: Unicode content corrupted");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 6: Save entry with long content
            System.out.println("\n--- Test 6: Save entry with long content ---");
            try {
                String longContent = "A".repeat(10000);
                byte[] encContent = Encryption.encrypt(testKey, longContent);
                byte[] encTopics = Encryption.encrypt(testKey, "long");

                JournalEntry entry = new JournalEntry(0, testUserID, "2024-01-24", encContent, encTopics);
                journalQueries.saveEntry(entry);

                JournalEntry retrieved = journalQueries.getEntry(9);
                String decrypted = retrieved.getContent(testKey);

                if (decrypted.equals(longContent)) {
                    System.out.println("PASS: Long content (10000 chars) handled correctly");
                    passed++;
                } else {
                    System.out.println("FAIL: Long content corrupted");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 7: Save entry with newlines and formatting
            System.out.println("\n--- Test 7: Save entry with newlines ---");
            try {
                String formattedContent = "Line 1\nLine 2\n\tIndented\r\nWindows line";
                byte[] encContent = Encryption.encrypt(testKey, formattedContent);
                byte[] encTopics = Encryption.encrypt(testKey, "formatted");

                JournalEntry entry = new JournalEntry(0, testUserID, "2024-01-25", encContent, encTopics);
                journalQueries.saveEntry(entry);

                JournalEntry retrieved = journalQueries.getEntry(10);
                String decrypted = retrieved.getContent(testKey);

                if (decrypted.equals(formattedContent)) {
                    System.out.println("PASS: Newlines and formatting preserved");
                    passed++;
                } else {
                    System.out.println("FAIL: Formatting corrupted");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // ============================================================
            // GET ENTRY TESTS
            // ============================================================
            System.out.println("\n" + "=".repeat(60));
            System.out.println("GET ENTRY TESTS");
            System.out.println("=".repeat(60));

            // Test 8: Get existing entry
            System.out.println("\n--- Test 8: Get existing entry ---");
            try {
                JournalEntry retrieved = journalQueries.getEntry(1);
                if (retrieved != null && retrieved.getJournalID() == 1) {
                    System.out.println("PASS: Entry retrieved successfully");
                    System.out.println("  JournalID: " + retrieved.getJournalID());
                    System.out.println("  UserID: " + retrieved.getUserID());
                    System.out.println("  Date: " + retrieved.getDate());
                    passed++;
                } else {
                    System.out.println("FAIL: Entry not retrieved correctly");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 9: Get non-existent entry throws exception
            System.out.println("\n--- Test 9: Get non-existent entry throws exception ---");
            try {
                JournalEntry retrieved = journalQueries.getEntry(99999);
                System.out.println("FAIL: Should have thrown exception");
                failed++;
            } catch (Exception e) {
                if (e.getMessage().equals("Journal doesn't exist")) {
                    System.out.println("PASS: Correctly threw 'Journal doesn't exist' exception");
                    passed++;
                } else {
                    System.out.println("FAIL: Wrong exception message - " + e.getMessage());
                    failed++;
                }
            }

            // Test 10: Get entry with negative ID throws exception
            System.out.println("\n--- Test 10: Get entry with negative ID ---");
            try {
                JournalEntry retrieved = journalQueries.getEntry(-1);
                System.out.println("FAIL: Should have thrown exception");
                failed++;
            } catch (Exception e) {
                if (e.getMessage().equals("Journal doesn't exist")) {
                    System.out.println("PASS: Correctly threw exception for negative ID");
                    passed++;
                } else {
                    System.out.println("PASS: Exception thrown (acceptable) - " + e.getMessage());
                    passed++;
                }
            }

            // Test 11: Get entry with zero ID throws exception
            System.out.println("\n--- Test 11: Get entry with zero ID ---");
            try {
                JournalEntry retrieved = journalQueries.getEntry(0);
                System.out.println("FAIL: Should have thrown exception");
                failed++;
            } catch (Exception e) {
                if (e.getMessage().equals("Journal doesn't exist")) {
                    System.out.println("PASS: Correctly threw exception for zero ID");
                    passed++;
                } else {
                    System.out.println("PASS: Exception thrown (acceptable) - " + e.getMessage());
                    passed++;
                }
            }

            // Test 12: Get entry verifies all fields
            System.out.println("\n--- Test 12: Get entry verifies all fields ---");
            try {
                JournalEntry retrieved = journalQueries.getEntry(1);
                boolean allFieldsCorrect = retrieved.getJournalID() == 1
                        && retrieved.getUserID() == testUserID
                        && retrieved.getDate().equals("2024-01-15");

                if (allFieldsCorrect) {
                    System.out.println("PASS: All fields correct");
                    passed++;
                } else {
                    System.out.println("FAIL: Some fields incorrect");
                    System.out.println("  JournalID: " + retrieved.getJournalID() + " (expected 1)");
                    System.out.println("  UserID: " + retrieved.getUserID() + " (expected " + testUserID + ")");
                    System.out.println("  Date: " + retrieved.getDate() + " (expected 2024-01-15)");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // ============================================================
            // DELETE ENTRY TESTS
            // ============================================================
            System.out.println("\n" + "=".repeat(60));
            System.out.println("DELETE ENTRY TESTS");
            System.out.println("=".repeat(60));

            // Test 13: Delete existing entry
            System.out.println("\n--- Test 13: Delete existing entry ---");
            try {
                // First verify entry exists
                JournalEntry before = journalQueries.getEntry(3);
                if (before == null) {
                    System.out.println("FAIL: Entry 3 doesn't exist before delete");
                    failed++;
                } else {
                    // Delete it
                    journalQueries.deleteEntry(3);

                    // Verify it's gone
                    try {
                        JournalEntry after = journalQueries.getEntry(3);
                        System.out.println("FAIL: Entry still exists after delete");
                        failed++;
                    } catch (Exception e) {
                        if (e.getMessage().equals("Journal doesn't exist")) {
                            System.out.println("PASS: Entry deleted successfully");
                            passed++;
                        } else {
                            System.out.println("FAIL: Unexpected exception - " + e.getMessage());
                            failed++;
                        }
                    }
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception during delete - " + e.getMessage());
                failed++;
            }

            // Test 14: Delete non-existent entry throws exception
            System.out.println("\n--- Test 14: Delete non-existent entry throws exception ---");
            try {
                journalQueries.deleteEntry(99999);
                System.out.println("FAIL: Should have thrown exception");
                failed++;
            } catch (Exception e) {
                if (e.getMessage().equals("Journal doesn't exist")) {
                    System.out.println("PASS: Correctly threw 'Journal doesn't exist' exception");
                    passed++;
                } else {
                    System.out.println("FAIL: Wrong exception message - " + e.getMessage());
                    failed++;
                }
            }

            // Test 15: Delete with negative ID throws exception
            System.out.println("\n--- Test 15: Delete with negative ID throws exception ---");
            try {
                journalQueries.deleteEntry(-1);
                System.out.println("FAIL: Should have thrown exception");
                failed++;
            } catch (Exception e) {
                if (e.getMessage().equals("Journal doesn't exist")) {
                    System.out.println("PASS: Correctly threw exception for negative ID");
                    passed++;
                } else {
                    System.out.println("PASS: Exception thrown (acceptable) - " + e.getMessage());
                    passed++;
                }
            }

            // Test 16: Delete doesn't affect other entries
            System.out.println("\n--- Test 16: Delete doesn't affect other entries ---");
            try {
                // Verify entries 4, 5, 6 still exist before
                JournalEntry entry4Before = journalQueries.getEntry(4);
                JournalEntry entry6Before = journalQueries.getEntry(6);

                // Delete entry 5
                journalQueries.deleteEntry(5);

                // Verify entries 4 and 6 still exist
                JournalEntry entry4After = journalQueries.getEntry(4);
                JournalEntry entry6After = journalQueries.getEntry(6);

                if (entry4After != null && entry6After != null) {
                    System.out.println("PASS: Other entries not affected by delete");
                    passed++;
                } else {
                    System.out.println("FAIL: Other entries affected by delete");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // ============================================================
            // GET ALL ENTRIES TESTS
            // ============================================================
            System.out.println("\n" + "=".repeat(60));
            System.out.println("GET ALL ENTRIES TESTS");
            System.out.println("=".repeat(60));

            // Test 17: Get all entries for user
            System.out.println("\n--- Test 17: Get all entries for user ---");
            try {
                List<JournalEntry> entries = journalQueries.getAllEntries(testUserID);
                // We have entries 1, 2, 4, 6, 7, 8, 9, 10 (deleted 3 and 5)
                if (entries != null && entries.size() == 8) {
                    System.out.println("PASS: Retrieved all 8 entries for user");
                    passed++;
                } else {
                    System.out.println("FAIL: Expected 8 entries, got " + (entries == null ? "null" : entries.size()));
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 18: Get all entries returns ordered by date DESC
            System.out.println("\n--- Test 18: Entries ordered by date DESC ---");
            try {
                List<JournalEntry> entries = journalQueries.getAllEntries(testUserID);
                boolean orderedCorrectly = true;
                for (int i = 0; i < entries.size() - 1; i++) {
                    String date1 = entries.get(i).getDate();
                    String date2 = entries.get(i + 1).getDate();
                    if (date1.compareTo(date2) < 0) {
                        orderedCorrectly = false;
                        break;
                    }
                }
                if (orderedCorrectly) {
                    System.out.println("PASS: Entries ordered by date DESC");
                    for (JournalEntry entry : entries) {
                        System.out.println("  Date: " + entry.getDate());
                    }
                    passed++;
                } else {
                    System.out.println("FAIL: Entries not ordered correctly");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 19: All entries belong to correct user
            System.out.println("\n--- Test 19: All entries belong to correct user ---");
            try {
                List<JournalEntry> entries = journalQueries.getAllEntries(testUserID);
                boolean allCorrectUser = true;
                for (JournalEntry entry : entries) {
                    if (entry.getUserID() != testUserID) {
                        allCorrectUser = false;
                        break;
                    }
                }
                if (allCorrectUser) {
                    System.out.println("PASS: All entries belong to correct user");
                    passed++;
                } else {
                    System.out.println("FAIL: Some entries have wrong UserID");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 20: Get all entries for user with no entries returns empty list
            System.out.println("\n--- Test 20: User with no entries returns empty list ---");
            try {
                // Create user with no entries
                db.executeUpdate("INSERT INTO Users (UserName, PreferenceID, Hash, SaltHash) VALUES (?, ?, ?, ?)",
                        "noEntriesUser", 1, "hash", "salt");
                User noEntriesUser = db.getUser("noEntriesUser");

                List<JournalEntry> entries = journalQueries.getAllEntries(noEntriesUser.getUserID());
                if (entries != null && entries.isEmpty()) {
                    System.out.println("PASS: Empty list returned for user with no entries");
                    passed++;
                } else {
                    System.out.println("FAIL: Expected empty list, got " + (entries == null ? "null" : entries.size() + " entries"));
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 21: Get all entries for non-existent user returns empty list
            System.out.println("\n--- Test 21: Non-existent user returns empty list ---");
            try {
                List<JournalEntry> entries = journalQueries.getAllEntries(99999);
                if (entries != null && entries.isEmpty()) {
                    System.out.println("PASS: Empty list returned for non-existent user");
                    passed++;
                } else {
                    System.out.println("FAIL: Expected empty list");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 22: Get all entries for negative user ID returns empty list
            System.out.println("\n--- Test 22: Negative user ID returns empty list ---");
            try {
                List<JournalEntry> entries = journalQueries.getAllEntries(-1);
                if (entries != null && entries.isEmpty()) {
                    System.out.println("PASS: Empty list returned for negative user ID");
                    passed++;
                } else {
                    System.out.println("FAIL: Expected empty list");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 23: All entries from getAllEntries can be decrypted
            System.out.println("\n--- Test 23: Entries from list can be decrypted ---");
            try {
                List<JournalEntry> entries = journalQueries.getAllEntries(testUserID);
                boolean allDecryptable = true;
                for (JournalEntry entry : entries) {
                    try {
                        String content = entry.getContent(testKey);
                        String topics = entry.getTopics(testKey);
                        if (content == null || topics == null) {
                            allDecryptable = false;
                            break;
                        }
                    } catch (Exception e) {
                        allDecryptable = false;
                        break;
                    }
                }
                if (allDecryptable) {
                    System.out.println("PASS: All entries can be decrypted");
                    passed++;
                } else {
                    System.out.println("FAIL: Some entries could not be decrypted");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // ============================================================
            // MULTI-USER TESTS
            // ============================================================
            System.out.println("\n" + "=".repeat(60));
            System.out.println("MULTI-USER TESTS");
            System.out.println("=".repeat(60));

            // Create second user with entries
            String user2Password = "user2Password";
            String user2Salt = Encryption.generateSalt();
            SecretKey user2Key = Encryption.generateKey(user2Password, user2Salt);
            String user2Hash = Encryption.hashPassword(user2Password, user2Salt);

            db.executeUpdate("INSERT INTO Users (UserName, PreferenceID, Hash, SaltHash) VALUES (?, ?, ?, ?)",
                    "user2", 1, user2Hash, user2Salt);
            User user2 = db.getUser("user2");

            // Save entries for user2
            for (int i = 1; i <= 3; i++) {
                byte[] content = Encryption.encrypt(user2Key, "User2 entry " + i);
                byte[] topics = Encryption.encrypt(user2Key, "user2topic" + i);
                JournalEntry entry = new JournalEntry(0, user2.getUserID(), "2024-02-" + String.format("%02d", i), content, topics);
                journalQueries.saveEntry(entry);
            }

            // Test 24: Each user only sees their own entries
            System.out.println("\n--- Test 24: Each user only sees their own entries ---");
            try {
                List<JournalEntry> user1Entries = journalQueries.getAllEntries(testUserID);
                List<JournalEntry> user2Entries = journalQueries.getAllEntries(user2.getUserID());

                boolean user1Correct = user1Entries.size() == 8;
                boolean user2Correct = user2Entries.size() == 3;

                // Verify no cross-contamination
                boolean noOverlap = true;
                for (JournalEntry e1 : user1Entries) {
                    for (JournalEntry e2 : user2Entries) {
                        if (e1.getJournalID() == e2.getJournalID()) {
                            noOverlap = false;
                            break;
                        }
                    }
                }

                if (user1Correct && user2Correct && noOverlap) {
                    System.out.println("PASS: Users see only their own entries");
                    System.out.println("  User1 entries: " + user1Entries.size());
                    System.out.println("  User2 entries: " + user2Entries.size());
                    passed++;
                } else {
                    System.out.println("FAIL: Entry isolation issue");
                    System.out.println("  User1 entries: " + user1Entries.size() + " (expected 8)");
                    System.out.println("  User2 entries: " + user2Entries.size() + " (expected 3)");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 25: User cannot decrypt other user's entries
            System.out.println("\n--- Test 25: Cannot decrypt other user's entries ---");
            try {
                List<JournalEntry> user2Entries = journalQueries.getAllEntries(user2.getUserID());
                JournalEntry otherUserEntry = user2Entries.get(0);

                try {
                    String decrypted = otherUserEntry.getContent(testKey); // Using wrong key
                    if (!decrypted.startsWith("User2 entry")) {
                        System.out.println("PASS: Cannot decrypt other user's entry with wrong key");
                        passed++;
                    } else {
                        System.out.println("FAIL: Decrypted other user's entry!");
                        failed++;
                    }
                } catch (Exception e) {
                    System.out.println("PASS: Exception when decrypting with wrong key");
                    passed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 26: User can decrypt their own entries
            System.out.println("\n--- Test 26: User can decrypt own entries ---");
            try {
                List<JournalEntry> user2Entries = journalQueries.getAllEntries(user2.getUserID());
                JournalEntry entry = user2Entries.get(0);
                String decrypted = entry.getContent(user2Key);

                if (decrypted.startsWith("User2 entry")) {
                    System.out.println("PASS: User can decrypt own entries");
                    System.out.println("  Decrypted: " + decrypted);
                    passed++;
                } else {
                    System.out.println("FAIL: Decryption produced wrong content");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // ============================================================
            // INTEGRATION TESTS
            // ============================================================
            System.out.println("\n" + "=".repeat(60));
            System.out.println("INTEGRATION TESTS");
            System.out.println("=".repeat(60));

            // Test 27: Full CRUD cycle
            System.out.println("\n--- Test 27: Full CRUD cycle ---");
            try {
                // CREATE
                byte[] encContent = Encryption.encrypt(testKey, "CRUD test content");
                byte[] encTopics = Encryption.encrypt(testKey, "crud");
                JournalEntry entry = new JournalEntry(0, testUserID, "2024-03-01", encContent, encTopics);
                journalQueries.saveEntry(entry);

                // Get the ID of the newly created entry
                List<JournalEntry> allEntries = journalQueries.getAllEntries(testUserID);
                int newEntryId = allEntries.get(0).getJournalID(); // First because ordered by date DESC

                // READ
                JournalEntry retrieved = journalQueries.getEntry(newEntryId);
                String content1 = retrieved.getContent(testKey);
                boolean createReadOk = content1.equals("CRUD test content");

                // DELETE
                journalQueries.deleteEntry(newEntryId);
                boolean deleteOk = false;
                try {
                    journalQueries.getEntry(newEntryId);
                } catch (Exception e) {
                    deleteOk = e.getMessage().equals("Journal doesn't exist");
                }

                if (createReadOk && deleteOk) {
                    System.out.println("PASS: Full CRUD cycle completed successfully");
                    passed++;
                } else {
                    System.out.println("FAIL: CRUD cycle failed");
                    System.out.println("  Create/Read: " + createReadOk);
                    System.out.println("  Delete: " + deleteOk);
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 28: Save and getAllEntries consistency
            System.out.println("\n--- Test 28: Save and getAllEntries consistency ---");
            try {
                // Create new user for clean test
                db.executeUpdate("INSERT INTO Users (UserName, PreferenceID, Hash, SaltHash) VALUES (?, ?, ?, ?)",
                        "consistencyUser", 1, "hash", "salt");
                User consistencyUser = db.getUser("consistencyUser");

                // Save 5 entries
                for (int i = 1; i <= 5; i++) {
                    byte[] content = Encryption.encrypt(testKey, "Consistency entry " + i);
                    byte[] topics = Encryption.encrypt(testKey, "consistency");
                    JournalEntry entry = new JournalEntry(0, consistencyUser.getUserID(),
                            "2024-04-" + String.format("%02d", i), content, topics);
                    journalQueries.saveEntry(entry);
                }

                // Verify count
                List<JournalEntry> entries = journalQueries.getAllEntries(consistencyUser.getUserID());
                if (entries.size() == 5) {
                    System.out.println("PASS: Save and getAllEntries are consistent");
                    passed++;
                } else {
                    System.out.println("FAIL: Expected 5 entries, got " + entries.size());
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 29: Delete and getAllEntries consistency
            System.out.println("\n--- Test 29: Delete and getAllEntries consistency ---");
            try {
                User consistencyUser = db.getUser("consistencyUser");
                List<JournalEntry> beforeEntries = journalQueries.getAllEntries(consistencyUser.getUserID());
                int countBefore = beforeEntries.size();

                // Delete first entry
                int idToDelete = beforeEntries.get(0).getJournalID();
                journalQueries.deleteEntry(idToDelete);

                // Verify count decreased
                List<JournalEntry> afterEntries = journalQueries.getAllEntries(consistencyUser.getUserID());
                if (afterEntries.size() == countBefore - 1) {
                    System.out.println("PASS: Delete and getAllEntries are consistent");
                    passed++;
                } else {
                    System.out.println("FAIL: Expected " + (countBefore - 1) + " entries, got " + afterEntries.size());
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 30: Different date formats preserved
            System.out.println("\n--- Test 30: Different date formats preserved ---");
            try {
                byte[] encContent = Encryption.encrypt(testKey, "Date format test");
                byte[] encTopics = Encryption.encrypt(testKey, "date");

                // ISO format with time
                JournalEntry entry = new JournalEntry(0, testUserID, "2024-05-01T14:30:00", encContent, encTopics);
                journalQueries.saveEntry(entry);

                List<JournalEntry> entries = journalQueries.getAllEntries(testUserID);
                JournalEntry retrieved = entries.get(0); // Should be first due to latest date

                if (retrieved.getDate().equals("2024-05-01T14:30:00")) {
                    System.out.println("PASS: ISO date format with time preserved");
                    passed++;
                } else {
                    System.out.println("FAIL: Date format not preserved: " + retrieved.getDate());
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Cleanup
            System.out.println("\n" + "=".repeat(60));
            System.out.println("CLEANUP");
            System.out.println("=".repeat(60));
            File testDbFile2 = new File(testDbPath);
            if (testDbFile2.exists()) {
                testDbFile2.delete();
                System.out.println("Test database file deleted");
            }

            // Summary
            System.out.println("\n" + "=".repeat(60));
            System.out.println("TEST SUMMARY");
            System.out.println("=".repeat(60));
            System.out.println("Passed: " + passed);
            System.out.println("Failed: " + failed);
            System.out.println("Total:  " + (passed + failed));
            if (failed == 0) {
                System.out.println("\n✓ ALL TESTS PASSED!");
            } else {
                System.out.println("\n✗ SOME TESTS FAILED");
            }

        } catch (Exception e) {
            System.err.println("Test setup failed: " + e.getMessage());
            e.printStackTrace();

            // Cleanup on failure
            File testDbFile = new File(testDbPath);
            if (testDbFile.exists()) {
                testDbFile.delete();
            }
        }
    }
}
