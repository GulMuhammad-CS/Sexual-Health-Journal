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

    public void removeJournalEntry(int userid, String date) throws Exception {
        database.removeJournalEntry(userid, date);
    }

    public static void main(String[] args) {
        int passed = 0;
        int failed = 0;

        String testDbPath = "test_remove_entry.db";
        Database db = null;
        JournalQueries journalQueries = null;

        // Test credentials
        String testPassword = "testPassword123";
        String testSalt = null;
        SecretKey testKey = null;

        try {
            // Setup
            System.out.println("=".repeat(60));
            System.out.println("REMOVE JOURNAL ENTRY BY USER ID AND DATE TESTS");
            System.out.println("=".repeat(60));

            // Clean up any existing test database
            File testDbFile = new File(testDbPath);
            if (testDbFile.exists()) {
                testDbFile.delete();
            }

            db = new Database(testDbPath);
            db.createDatabase();
            journalQueries = new JournalQueries(db);

            // Generate encryption key
            testSalt = Encryption.generateSalt();
            testKey = Encryption.generateKey(testPassword, testSalt);

            // Create test user
            String testHash = Encryption.hashPassword(testPassword, testSalt);
            db.executeUpdate("INSERT INTO Users (UserName, Hash, SaltHash) VALUES (?, ?, ?)",
                    "removeTestUser", testHash, testSalt);
            User removeTestUser = db.getUser("removeTestUser");
            int removeTestUserID = removeTestUser.getUserID();

            System.out.println("Setup complete:");
            System.out.println("  Test UserID: " + removeTestUserID);

            // Test 1: Remove existing entry by userid and date
            System.out.println("\n--- Test 1: Remove existing entry by userid and date ---");
            try {
                // Create an entry
                byte[] content = Encryption.encrypt(testKey, "Entry to remove");
                byte[] topics = Encryption.encrypt(testKey, "remove");
                JournalEntry entry = new JournalEntry(0, removeTestUserID, "2024-09-15", content, topics);
                journalQueries.saveEntry(entry);

                // Verify it exists
                List<JournalEntry> beforeRemove = journalQueries.getAllEntries(removeTestUserID);
                boolean existsBefore = false;
                for (JournalEntry e : beforeRemove) {
                    if (e.getDate().equals("2024-09-15")) {
                        existsBefore = true;
                        break;
                    }
                }

                if (!existsBefore) {
                    System.out.println("FAIL: Entry was not created");
                    failed++;
                } else {
                    // Remove it
                    journalQueries.removeJournalEntry(removeTestUserID, "2024-09-15");

                    // Verify it's gone
                    List<JournalEntry> afterRemove = journalQueries.getAllEntries(removeTestUserID);
                    boolean existsAfter = false;
                    for (JournalEntry e : afterRemove) {
                        if (e.getDate().equals("2024-09-15")) {
                            existsAfter = true;
                            break;
                        }
                    }

                    if (!existsAfter) {
                        System.out.println("PASS: Entry removed successfully");
                        passed++;
                    } else {
                        System.out.println("FAIL: Entry still exists after remove");
                        failed++;
                    }
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 2: Remove doesn't affect other entries for same user
            System.out.println("\n--- Test 2: Remove doesn't affect other entries ---");
            try {
                // Create multiple entries with different dates
                byte[] content1 = Encryption.encrypt(testKey, "Entry date 1");
                byte[] topics1 = Encryption.encrypt(testKey, "test");
                JournalEntry entry1 = new JournalEntry(0, removeTestUserID, "2024-10-01", content1, topics1);
                journalQueries.saveEntry(entry1);

                byte[] content2 = Encryption.encrypt(testKey, "Entry date 2");
                byte[] topics2 = Encryption.encrypt(testKey, "test");
                JournalEntry entry2 = new JournalEntry(0, removeTestUserID, "2024-10-02", content2, topics2);
                journalQueries.saveEntry(entry2);

                byte[] content3 = Encryption.encrypt(testKey, "Entry date 3");
                byte[] topics3 = Encryption.encrypt(testKey, "test");
                JournalEntry entry3 = new JournalEntry(0, removeTestUserID, "2024-10-03", content3, topics3);
                journalQueries.saveEntry(entry3);

                // Remove middle entry
                journalQueries.removeJournalEntry(removeTestUserID, "2024-10-02");

                // Verify other entries still exist
                List<JournalEntry> remaining = journalQueries.getAllEntries(removeTestUserID);
                boolean has10_01 = false;
                boolean has10_02 = false;
                boolean has10_03 = false;

                for (JournalEntry e : remaining) {
                    if (e.getDate().equals("2024-10-01")) has10_01 = true;
                    if (e.getDate().equals("2024-10-02")) has10_02 = true;
                    if (e.getDate().equals("2024-10-03")) has10_03 = true;
                }

                if (has10_01 && !has10_02 && has10_03) {
                    System.out.println("PASS: Only target entry removed, others unaffected");
                    passed++;
                } else {
                    System.out.println("FAIL: Wrong entries affected");
                    System.out.println("  2024-10-01 exists: " + has10_01 + " (expected true)");
                    System.out.println("  2024-10-02 exists: " + has10_02 + " (expected false)");
                    System.out.println("  2024-10-03 exists: " + has10_03 + " (expected true)");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 3: Remove doesn't affect other user's entries with same date
            System.out.println("\n--- Test 3: Remove doesn't affect other user's entries ---");
            try {
                // Create another user
                db.executeUpdate("INSERT INTO Users (UserName, Hash, SaltHash) VALUES (?, ?, ?)",
                        "otherRemoveUser", "hash", "salt");
                User otherUser = db.getUser("otherRemoveUser");

                // Create entry for other user with same date
                byte[] otherContent = Encryption.encrypt(testKey, "Other user's entry");
                byte[] otherTopics = Encryption.encrypt(testKey, "other");
                JournalEntry otherEntry = new JournalEntry(0, otherUser.getUserID(), "2024-10-01", otherContent, otherTopics);
                journalQueries.saveEntry(otherEntry);

                // Remove entry for removeTestUser with date 2024-10-01
                journalQueries.removeJournalEntry(removeTestUserID, "2024-10-01");

                // Verify other user's entry still exists
                List<JournalEntry> otherUserEntries = journalQueries.getAllEntries(otherUser.getUserID());
                boolean otherEntryExists = false;
                for (JournalEntry e : otherUserEntries) {
                    if (e.getDate().equals("2024-10-01")) {
                        otherEntryExists = true;
                        break;
                    }
                }

                if (otherEntryExists) {
                    System.out.println("PASS: Other user's entry with same date unaffected");
                    passed++;
                } else {
                    System.out.println("FAIL: Other user's entry was removed");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 4: Remove non-existent entry (no matching date)
            System.out.println("\n--- Test 4: Remove non-existent entry (no matching date) ---");
            try {
                List<JournalEntry> beforeRemove = journalQueries.getAllEntries(removeTestUserID);
                int countBefore = beforeRemove.size();

                // Try to remove entry with date that doesn't exist
                journalQueries.removeJournalEntry(removeTestUserID, "1999-01-01");

                List<JournalEntry> afterRemove = journalQueries.getAllEntries(removeTestUserID);
                int countAfter = afterRemove.size();

                if (countBefore == countAfter) {
                    System.out.println("PASS: No entries removed when date doesn't match");
                    passed++;
                } else {
                    System.out.println("FAIL: Entry count changed unexpectedly");
                    System.out.println("  Before: " + countBefore + ", After: " + countAfter);
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("INFO: Exception thrown for non-existent date - " + e.getMessage());
                passed++;
            }

            // Test 5: Remove with non-existent user ID
            System.out.println("\n--- Test 5: Remove with non-existent user ID ---");
            try {
                List<JournalEntry> beforeRemove = journalQueries.getAllEntries(removeTestUserID);
                int countBefore = beforeRemove.size();

                // Try to remove entry for non-existent user
                journalQueries.removeJournalEntry(99999, "2024-10-03");

                List<JournalEntry> afterRemove = journalQueries.getAllEntries(removeTestUserID);
                int countAfter = afterRemove.size();

                if (countBefore == countAfter) {
                    System.out.println("PASS: No entries removed for non-existent user");
                    passed++;
                } else {
                    System.out.println("FAIL: Entry count changed unexpectedly");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("INFO: Exception thrown for non-existent user - " + e.getMessage());
                passed++;
            }

            // Test 6: Remove with ISO date format including time
            System.out.println("\n--- Test 6: Remove with ISO date format including time ---");
            try {
                // Create entry with time in date
                byte[] content = Encryption.encrypt(testKey, "Entry with time");
                byte[] topics = Encryption.encrypt(testKey, "time");
                JournalEntry entry = new JournalEntry(0, removeTestUserID, "2024-11-15T14:30:00", content, topics);
                journalQueries.saveEntry(entry);

                // Verify it exists
                List<JournalEntry> beforeRemove = journalQueries.getAllEntries(removeTestUserID);
                boolean existsBefore = false;
                for (JournalEntry e : beforeRemove) {
                    if (e.getDate().equals("2024-11-15T14:30:00")) {
                        existsBefore = true;
                        break;
                    }
                }

                if (existsBefore) {
                    // Remove it using exact date string
                    journalQueries.removeJournalEntry(removeTestUserID, "2024-11-15T14:30:00");

                    // Verify it's gone
                    List<JournalEntry> afterRemove = journalQueries.getAllEntries(removeTestUserID);
                    boolean existsAfter = false;
                    for (JournalEntry e : afterRemove) {
                        if (e.getDate().equals("2024-11-15T14:30:00")) {
                            existsAfter = true;
                            break;
                        }
                    }

                    if (!existsAfter) {
                        System.out.println("PASS: Entry with ISO date+time removed successfully");
                        passed++;
                    } else {
                        System.out.println("FAIL: Entry still exists");
                        failed++;
                    }
                } else {
                    System.out.println("FAIL: Entry was not created");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 7: Remove with negative user ID
            System.out.println("\n--- Test 7: Remove with negative user ID ---");
            try {
                List<JournalEntry> beforeRemove = journalQueries.getAllEntries(removeTestUserID);
                int countBefore = beforeRemove.size();

                journalQueries.removeJournalEntry(-1, "2024-10-03");

                List<JournalEntry> afterRemove = journalQueries.getAllEntries(removeTestUserID);
                int countAfter = afterRemove.size();

                if (countBefore == countAfter) {
                    System.out.println("PASS: Negative user ID handled safely");
                    passed++;
                } else {
                    System.out.println("FAIL: Entries affected by negative user ID");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("INFO: Exception thrown for negative user ID - " + e.getMessage());
                passed++;
            }

            // Test 8: Remove with empty date string
            System.out.println("\n--- Test 8: Remove with empty date string ---");
            try {
                List<JournalEntry> beforeRemove = journalQueries.getAllEntries(removeTestUserID);
                int countBefore = beforeRemove.size();

                journalQueries.removeJournalEntry(removeTestUserID, "");

                List<JournalEntry> afterRemove = journalQueries.getAllEntries(removeTestUserID);
                int countAfter = afterRemove.size();

                if (countBefore == countAfter) {
                    System.out.println("PASS: Empty date string handled safely");
                    passed++;
                } else {
                    System.out.println("FAIL: Entries affected by empty date");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("INFO: Exception thrown for empty date - " + e.getMessage());
                passed++;
            }

            // Test 9: SQL injection prevention in date parameter
            System.out.println("\n--- Test 9: SQL injection prevention in date parameter ---");
            try {
                List<JournalEntry> beforeRemove = journalQueries.getAllEntries(removeTestUserID);
                int countBefore = beforeRemove.size();

                // Attempt SQL injection through date parameter
                journalQueries.removeJournalEntry(removeTestUserID, "2024-10-03'; DROP TABLE JournalEntries; --");

                // Verify table still exists and entries unchanged
                List<JournalEntry> afterRemove = journalQueries.getAllEntries(removeTestUserID);
                int countAfter = afterRemove.size();

                if (countBefore == countAfter) {
                    System.out.println("PASS: SQL injection prevented, entries unchanged");
                    passed++;
                } else {
                    System.out.println("FAIL: Entry count changed - possible SQL injection");
                    failed++;
                }
            } catch (Exception e) {
                // Check if table still exists
                try {
                    List<JournalEntry> checkEntries = journalQueries.getAllEntries(removeTestUserID);
                    System.out.println("PASS: SQL injection prevented, table still exists");
                    passed++;
                } catch (Exception e2) {
                    System.out.println("FAIL: Table may have been dropped - " + e2.getMessage());
                    failed++;
                }
            }

// Test 10: SQL injection prevention in userid parameter
            System.out.println("\n--- Test 10: SQL injection prevention via malicious entry ---");
            try {
                // Create entry with potentially malicious date string
                byte[] content = Encryption.encrypt(testKey, "Injection test entry");
                byte[] topics = Encryption.encrypt(testKey, "injection");
                String maliciousDate = "2024-12-01'; DELETE FROM JournalEntries WHERE '1'='1";
                JournalEntry entry = new JournalEntry(0, removeTestUserID, maliciousDate, content, topics);
                journalQueries.saveEntry(entry);

                // Try to remove using the malicious date
                journalQueries.removeJournalEntry(removeTestUserID, maliciousDate);

                // Verify other entries still exist
                List<JournalEntry> remaining = journalQueries.getAllEntries(removeTestUserID);

                if (remaining.size() > 0) {
                    System.out.println("PASS: SQL injection prevented, other entries still exist");
                    System.out.println("  Remaining entries: " + remaining.size());
                    passed++;
                } else {
                    System.out.println("FAIL: All entries deleted - possible SQL injection");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("PASS: SQL injection attempt handled safely - " + e.getMessage());
                passed++;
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
