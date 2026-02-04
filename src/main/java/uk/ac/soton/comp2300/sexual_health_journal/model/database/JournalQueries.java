package uk.ac.soton.comp2300.sexual_health_journal.model.database;

import uk.ac.soton.comp2300.sexual_health_journal.model.data.JournalEntry;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.User;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.Encryption;

import javax.crypto.SecretKey;
import java.io.File;
import java.sql.SQLException;
import java.util.List;

public class JournalQueries {

    private Database database;

    public JournalQueries (Database database) {
        this.database = database;
    }

    public void saveEntry(JournalEntry journal) throws SQLException {
        String insertSql = "INSERT OR REPLACE INTO JournalEntries (JournalID, UserID, Date, Content, Topics) VALUES (?, ?, ?, ?, ?)";
        database.executeUpdate(insertSql, journal.getJournalID(), journal.getUserID(), journal.getDate(), journal.getencContents(), journal.getencTopics() );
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
                JournalEntry retrieved = journalQueries.getEntry(0);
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

                JournalEntry entry = new JournalEntry(1, testUserID, "2024-01-16", encContent, encTopics);
                journalQueries.saveEntry(entry);

                JournalEntry retrieved = journalQueries.getEntry(1);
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
                for (int i = 2; i <= 5; i++) {
                    byte[] encContent = Encryption.encrypt(testKey, "Entry number " + i);
                    byte[] encTopics = Encryption.encrypt(testKey, "topic" + i);
                    JournalEntry entry = new JournalEntry(i, testUserID, "2024-01-" + (15 + i), encContent, encTopics);
                    journalQueries.saveEntry(entry);
                }

                // Verify all entries exist
                boolean allExist = true;
                for (int i = 2; i <= 5; i++) {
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

            // Test 4: Save entry with UPDATE (INSERT OR REPLACE)
            System.out.println("\n--- Test 4: Update existing entry (INSERT OR REPLACE) ---");
            try {
                // First save
                byte[] encContent1 = Encryption.encrypt(testKey, "Original content");
                byte[] encTopics1 = Encryption.encrypt(testKey, "original");
                JournalEntry entry1 = new JournalEntry(100, testUserID, "2024-01-20", encContent1, encTopics1);
                journalQueries.saveEntry(entry1);

                // Update with same ID
                byte[] encContent2 = Encryption.encrypt(testKey, "Updated content");
                byte[] encTopics2 = Encryption.encrypt(testKey, "updated");
                JournalEntry entry2 = new JournalEntry(100, testUserID, "2024-01-21", encContent2, encTopics2);
                journalQueries.saveEntry(entry2);

                // Verify update
                JournalEntry retrieved = journalQueries.getEntry(100);
                String decrypted = retrieved.getContent(testKey);

                if (decrypted.equals("Updated content")) {
                    System.out.println("PASS: Entry updated successfully");
                    passed++;
                } else {
                    System.out.println("FAIL: Entry not updated, content: " + decrypted);
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 5: Save entry with special characters in content
            System.out.println("\n--- Test 5: Save entry with special characters ---");
            try {
                String specialContent = "Content with \"quotes\", 'apostrophes', <tags>, & symbols; -- SQL";
                byte[] encContent = Encryption.encrypt(testKey, specialContent);
                byte[] encTopics = Encryption.encrypt(testKey, "special");

                JournalEntry entry = new JournalEntry(101, testUserID, "2024-01-22", encContent, encTopics);
                journalQueries.saveEntry(entry);

                JournalEntry retrieved = journalQueries.getEntry(101);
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

            // Test 6: Save entry with Unicode content
            System.out.println("\n--- Test 6: Save entry with Unicode content ---");
            try {
                String unicodeContent = "日本語テスト 🎉 émoji тест العربية";
                byte[] encContent = Encryption.encrypt(testKey, unicodeContent);
                byte[] encTopics = Encryption.encrypt(testKey, "unicode");

                JournalEntry entry = new JournalEntry(102, testUserID, "2024-01-23", encContent, encTopics);
                journalQueries.saveEntry(entry);

                JournalEntry retrieved = journalQueries.getEntry(102);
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

            // Test 7: Save entry with long content
            System.out.println("\n--- Test 7: Save entry with long content ---");
            try {
                String longContent = "A".repeat(10000);
                byte[] encContent = Encryption.encrypt(testKey, longContent);
                byte[] encTopics = Encryption.encrypt(testKey, "long");

                JournalEntry entry = new JournalEntry(103, testUserID, "2024-01-24", encContent, encTopics);
                journalQueries.saveEntry(entry);

                JournalEntry retrieved = journalQueries.getEntry(103);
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

            // Test 11: Get entry verifies all fields
            System.out.println("\n--- Test 11: Get entry verifies all fields ---");
            try {
                JournalEntry retrieved = journalQueries.getEntry(100);
                boolean allFieldsCorrect = retrieved.getJournalID() == 100
                        && retrieved.getUserID() == testUserID
                        && retrieved.getDate().equals("2024-01-21");

                if (allFieldsCorrect) {
                    System.out.println("PASS: All fields correct");
                    passed++;
                } else {
                    System.out.println("FAIL: Some fields incorrect");
                    System.out.println("  JournalID: " + retrieved.getJournalID() + " (expected 100)");
                    System.out.println("  UserID: " + retrieved.getUserID() + " (expected " + testUserID + ")");
                    System.out.println("  Date: " + retrieved.getDate() + " (expected 2024-01-21)");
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

            // Test 12: Delete existing entry
            System.out.println("\n--- Test 12: Delete existing entry ---");
            try {
                // First verify entry exists
                JournalEntry before = journalQueries.getEntry(2);
                if (before == null) {
                    System.out.println("FAIL: Entry 2 doesn't exist before delete");
                    failed++;
                } else {
                    // Delete it
                    journalQueries.deleteEntry(2);

                    // Verify it's gone
                    try {
                        JournalEntry after = journalQueries.getEntry(2);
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

            // Test 13: Delete non-existent entry throws exception
            System.out.println("\n--- Test 13: Delete non-existent entry throws exception ---");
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

            // Test 14: Delete with negative ID throws exception
            System.out.println("\n--- Test 14: Delete with negative ID throws exception ---");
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

            // Test 15: Delete doesn't affect other entries
            System.out.println("\n--- Test 15: Delete doesn't affect other entries ---");
            try {
                // Verify entries 3, 4, 5 still exist before
                JournalEntry entry3Before = journalQueries.getEntry(3);
                JournalEntry entry5Before = journalQueries.getEntry(5);

                // Delete entry 4
                journalQueries.deleteEntry(4);

                // Verify entries 3 and 5 still exist
                JournalEntry entry3After = journalQueries.getEntry(3);
                JournalEntry entry5After = journalQueries.getEntry(5);

                if (entry3After != null && entry5After != null) {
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

            // Test 16: Delete then re-save with same ID
            System.out.println("\n--- Test 16: Delete then re-save with same ID ---");
            try {
                // Create and save entry with ID 200
                byte[] encContent1 = Encryption.encrypt(testKey, "Original entry 200");
                byte[] encTopics1 = Encryption.encrypt(testKey, "original");
                JournalEntry entry1 = new JournalEntry(200, testUserID, "2024-02-01", encContent1, encTopics1);
                journalQueries.saveEntry(entry1);

                // Delete it
                journalQueries.deleteEntry(200);

                // Re-save with same ID but different content
                byte[] encContent2 = Encryption.encrypt(testKey, "New entry 200");
                byte[] encTopics2 = Encryption.encrypt(testKey, "new");
                JournalEntry entry2 = new JournalEntry(200, testUserID, "2024-02-02", encContent2, encTopics2);
                journalQueries.saveEntry(entry2);

                // Verify new content
                JournalEntry retrieved = journalQueries.getEntry(200);
                String decrypted = retrieved.getContent(testKey);

                if (decrypted.equals("New entry 200")) {
                    System.out.println("PASS: Re-saved entry with correct content");
                    passed++;
                } else {
                    System.out.println("FAIL: Content mismatch: " + decrypted);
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

            // Test 17: Full CRUD cycle
            System.out.println("\n--- Test 17: Full CRUD cycle ---");
            try {
                // CREATE
                byte[] encContent = Encryption.encrypt(testKey, "CRUD test content");
                byte[] encTopics = Encryption.encrypt(testKey, "crud");
                JournalEntry entry = new JournalEntry(300, testUserID, "2024-03-01", encContent, encTopics);
                journalQueries.saveEntry(entry);

                // READ
                JournalEntry retrieved = journalQueries.getEntry(300);
                String content1 = retrieved.getContent(testKey);
                boolean createReadOk = content1.equals("CRUD test content");

                // UPDATE
                byte[] encContentUpdated = Encryption.encrypt(testKey, "CRUD updated content");
                JournalEntry updated = new JournalEntry(300, testUserID, "2024-03-02", encContentUpdated, encTopics);
                journalQueries.saveEntry(updated);

                JournalEntry retrievedUpdated = journalQueries.getEntry(300);
                String content2 = retrievedUpdated.getContent(testKey);
                boolean updateOk = content2.equals("CRUD updated content");

                // DELETE
                journalQueries.deleteEntry(300);
                boolean deleteOk = false;
                try {
                    journalQueries.getEntry(300);
                } catch (Exception e) {
                    deleteOk = e.getMessage().equals("Journal doesn't exist");
                }

                if (createReadOk && updateOk && deleteOk) {
                    System.out.println("PASS: Full CRUD cycle completed successfully");
                    passed++;
                } else {
                    System.out.println("FAIL: CRUD cycle failed");
                    System.out.println("  Create/Read: " + createReadOk);
                    System.out.println("  Update: " + updateOk);
                    System.out.println("  Delete: " + deleteOk);
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 18: Multiple users with separate entries
            System.out.println("\n--- Test 18: Multiple users with separate entries ---");
            try {
                // Create second user
                String user2Password = "user2Password";
                String user2Salt = Encryption.generateSalt();
                SecretKey user2Key = Encryption.generateKey(user2Password, user2Salt);
                String user2Hash = Encryption.hashPassword(user2Password, user2Salt);

                db.executeUpdate("INSERT INTO Users (UserName, PreferenceID, Hash, SaltHash) VALUES (?, ?, ?, ?)",
                        "testUser2", 1, user2Hash, user2Salt);
                User user2 = db.getUser("testUser2");

                // Save entry for user 1
                byte[] encContent1 = Encryption.encrypt(testKey, "User 1's private entry");
                byte[] encTopics1 = Encryption.encrypt(testKey, "user1");
                JournalEntry entry1 = new JournalEntry(400, testUserID, "2024-04-01", encContent1, encTopics1);
                journalQueries.saveEntry(entry1);

                // Save entry for user 2
                byte[] encContent2 = Encryption.encrypt(user2Key, "User 2's private entry");
                byte[] encTopics2 = Encryption.encrypt(user2Key, "user2");
                JournalEntry entry2 = new JournalEntry(401, user2.getUserID(), "2024-04-02", encContent2, encTopics2);
                journalQueries.saveEntry(entry2);

                // Verify each user's entry
                JournalEntry retrieved1 = journalQueries.getEntry(400);
                JournalEntry retrieved2 = journalQueries.getEntry(401);

                boolean user1Ok = retrieved1.getUserID() == testUserID
                        && retrieved1.getContent(testKey).equals("User 1's private entry");
                boolean user2Ok = retrieved2.getUserID() == user2.getUserID()
                        && retrieved2.getContent(user2Key).equals("User 2's private entry");

                if (user1Ok && user2Ok) {
                    System.out.println("PASS: Multiple users have separate entries");
                    passed++;
                } else {
                    System.out.println("FAIL: User entries mixed up");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 19: User cannot decrypt other user's entry
            System.out.println("\n--- Test 19: User cannot decrypt other user's entry ---");
            try {
                JournalEntry otherUserEntry = journalQueries.getEntry(401);

                try {
                    String decrypted = otherUserEntry.getContent(testKey); // Using wrong key
                    if (!decrypted.equals("User 2's private entry")) {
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

            // Test 20: Save entry with different date formats
            System.out.println("\n--- Test 20: Different date formats ---");
            try {
                byte[] encContent = Encryption.encrypt(testKey, "Date format test");
                byte[] encTopics = Encryption.encrypt(testKey, "date");

                // ISO format with time
                JournalEntry entry = new JournalEntry(500, testUserID, "2024-05-01T14:30:00", encContent, encTopics);
                journalQueries.saveEntry(entry);

                JournalEntry retrieved = journalQueries.getEntry(500);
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
