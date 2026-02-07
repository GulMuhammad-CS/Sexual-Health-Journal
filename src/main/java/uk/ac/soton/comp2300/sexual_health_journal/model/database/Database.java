package uk.ac.soton.comp2300.sexual_health_journal.model.database;

import uk.ac.soton.comp2300.sexual_health_journal.model.data.JournalEntry;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.Preferences;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.User;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.Encryption;

import javax.crypto.SecretKey;
import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;


public class Database {
    private final String connectionString;
    public static final String name="journal_db.db";
    private static final Logger logger=Logger.getLogger(Database.class.getName());
    static {
        Logger rootLogger = Logger.getLogger("");

        for (java.util.logging.Handler handler : rootLogger.getHandlers()) {
            rootLogger.removeHandler(handler);
        }


        java.util.logging.StreamHandler standardOutHandler =
                new java.util.logging.StreamHandler(System.out, new java.util.logging.SimpleFormatter()) {
                    @Override
                    public synchronized void publish(java.util.logging.LogRecord record) {
                        super.publish(record);
                        flush();
                    }
                };
        standardOutHandler.setLevel(Level.ALL);
        rootLogger.addHandler(standardOutHandler);
    }
    public Database(String dbPath) {
        this.connectionString="jdbc:sqlite:"+dbPath;
    }
    public void createDatabase() throws SQLException{

        String createUserTable="CREATE TABLE IF NOT EXISTS Users (" +
                "UserID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "UserName TEXT NOT NULL," +
                "Hash TEXT NOT NULL," +
                "SaltHash TEXT NOT NULL" +
                ");";
        String createPreferencesTable="CREATE TABLE IF NOT EXISTS Preferences(" +
                "UserID INTEGER PRIMARY KEY," +
                "GeneralTerms BOOLEAN NOT NULL," +
                "JournalProcessing BOOLEAN NOT NULL," +
                "JournalDeletion BOOLEAN NOT NULL," +
                "FOREIGN KEY(UserID) REFERENCES Users(UserID));";
        String createJournalTable="CREATE TABLE IF NOT EXISTS JournalEntries(" +
                "JournalID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "UserID INTEGER NOT NULL," +
                "Date TEXT NOT NULL," +
                "Content BLOB NOT NULL," +
                "Topics BLOB NOT NULL," +
                "FOREIGN KEY(UserID) REFERENCES Users(UserID)) ;";
        String createResourcesTable="CREATE TABLE IF NOT EXISTS Resources(" +
                "ResourceID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "Title TEXT NOT NULL," +
                "Summary TEXT NOT NULL," +
                "adviceInfo TEXT NOT NULL," +
                "Image TEXT NOT NULL," +
                "ScenarioInfo TEXT NOT NULL," +
                "url TEXT NOT NULL," +
                "relatedTopics TEXT NOT NULL);";
        try (Connection connection = getConnection();
        Statement statement=connection.createStatement()){
            statement.execute("PRAGMA foreign_keys=ON");
            statement.execute(createJournalTable);
            statement.execute(createUserTable);
            statement.execute(createPreferencesTable);
            statement.execute(createResourcesTable);
            logger.info("Database initialized successfully");
        }
        catch (SQLException e){
            logger.log(Level.SEVERE, "Database creation failed", e);
            throw e;
        }
    }
    public Connection getConnection() throws SQLException{
        Connection connection = DriverManager.getConnection(this.connectionString);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }
    //must be used for any insertion, or editing queries to prevent sql injection attacks, see example in test to see example input
    public void executeUpdate(String sql, Object... args) throws SQLException{
        try(Connection connection=getConnection();
        java.sql.PreparedStatement statement=connection.prepareStatement(sql)){
            for(int i=0;i<args.length;i++){
                statement.setObject(i+1,args[i]);
            }
            statement.executeUpdate();
            System.out.println("Database updated successfully"+sql);
        }
        catch (SQLException e){
            logger.log(Level.SEVERE, "Database update failed"+sql, e);
            throw e;
        }
    }

    public User getUser(String username) throws SQLException{
        String query="SELECT UserID, UserName, Hash, SaltHash FROM Users WHERE UserName= ?;";
        try (Connection connection=getConnection();
        PreparedStatement statement=connection.prepareStatement(query)){
            statement.setString(1, username);
            try (ResultSet resultSet=statement.executeQuery()){
                if(resultSet.next()){
                    return new User(
                            resultSet.getInt("UserID"),
                            resultSet.getString("UserName"),
                            resultSet.getString("Hash"),
                            resultSet.getString("SaltHash")
                    );
                } else {return null;}

            }

        }
    }

    public Preferences getPreferences(Integer userID) throws SQLException{
        String query="SELECT UserID, GeneralTerms, JournalProcessing, JournalDeletion FROM Preferences WHERE UserID= ?;";
        try (Connection connection=getConnection();
             PreparedStatement statement=connection.prepareStatement(query)){
            statement.setInt(1, userID);
            try (ResultSet resultSet=statement.executeQuery()){
                if(resultSet.next()){
                    boolean generalTermsRaw = resultSet.getBoolean("GeneralTerms");
                    boolean journalProcessingRaw = resultSet.getBoolean("JournalProcessing");
                    boolean journalDeletionRaw = resultSet.getBoolean("JournalDeletion");
                    return new Preferences(userID, generalTermsRaw, journalProcessingRaw, journalDeletionRaw);

                }else {return null;}
            }
        }
    }

    public JournalEntry getJournalEntry(int journalID) throws SQLException{
        String query="SELECT * FROM JournalEntries WHERE JournalID= ?;";
        try (Connection connection=getConnection();
        PreparedStatement statement=connection.prepareStatement(query)){
            statement.setInt(1, journalID);
            try (ResultSet resultSet=statement.executeQuery()){
                if(resultSet.next()){
                    return new JournalEntry(
                            resultSet.getInt("JournalID"),
                            resultSet.getInt("UserID"),
                            resultSet.getString("Date"),
                            resultSet.getBytes("Content"),
                            resultSet.getBytes("Topics")
                    );
                } else {return null;}
            }
        }
    }

    public JournalEntry getJournalEntryForDate(String query, int userID, String date) throws SQLException{
        try (Connection connection=getConnection();
             PreparedStatement statement=connection.prepareStatement(query)){
            statement.setInt(1, userID);
            statement.setString(2, date);
            try (ResultSet resultSet=statement.executeQuery()){
                if(resultSet.next()){
                    return new JournalEntry(
                            resultSet.getInt("JournalID"),
                            resultSet.getInt("UserID"),
                            resultSet.getString("Date"),
                            resultSet.getBytes("Content"),
                            resultSet.getBytes("Topics")
                    );
                } else {
                    return null;
                }
            }
        }
    }

    public List<JournalEntry> getJournalEntriesByUserID(int userID) throws SQLException {
        String query = "SELECT * FROM JournalEntries WHERE UserID = ? ORDER BY Date DESC;";
        List<JournalEntry> entries = new ArrayList<>();

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, userID);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    entries.add(new JournalEntry(
                            resultSet.getInt("JournalID"),
                            resultSet.getInt("UserID"),
                            resultSet.getString("Date"),
                            resultSet.getBytes("Content"),
                            resultSet.getBytes("Topics")
                    ));
                }
            }
        }
        return entries;
    }
    public static void main(String[] args) {
        int passed = 0;
        int failed = 0;

        String testDbPath = "test_database_final.db";
        Database db = null;

        // Test credentials
        String testPassword = "testPassword123";
        String testSalt = null;
        SecretKey testKey = null;

        try {
            // Setup
            System.out.println("=".repeat(60));
            System.out.println("DATABASE CLASS TESTS (FINAL VERSION)");
            System.out.println("=".repeat(60));

            // Clean up any existing test database
            File testDbFile = new File(testDbPath);
            if (testDbFile.exists()) {
                testDbFile.delete();
            }

            // ============================================================
            // CONSTRUCTOR & CREATE DATABASE TESTS
            // ============================================================
            System.out.println("\n" + "=".repeat(60));
            System.out.println("CONSTRUCTOR & CREATE DATABASE TESTS");
            System.out.println("=".repeat(60));

            // Test 1: Create Database instance
            System.out.println("\n--- Test 1: Create Database instance ---");
            try {
                db = new Database(testDbPath);
                System.out.println("PASS: Database instance created successfully");
                passed++;
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 2: createDatabase creates tables
            System.out.println("\n--- Test 2: createDatabase creates tables ---");
            try {
                db.createDatabase();
                try (Connection conn = db.getConnection();
                     Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(
                             "SELECT name FROM sqlite_master WHERE type='table' ORDER BY name")) {
                    int tableCount = 0;
                    while (rs.next()) {
                        tableCount++;
                    }
                    if (tableCount >= 4) {
                        System.out.println("PASS: Tables created successfully (found " + tableCount + " tables)");
                        passed++;
                    } else {
                        System.out.println("FAIL: Expected at least 4 tables, found " + tableCount);
                        failed++;
                    }
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 3: createDatabase is idempotent
            System.out.println("\n--- Test 3: createDatabase is idempotent ---");
            try {
                db.createDatabase();
                db.createDatabase();
                System.out.println("PASS: Calling createDatabase multiple times works");
                passed++;
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 4: All required tables exist
            System.out.println("\n--- Test 4: All required tables exist ---");
            try {
                String[] requiredTables = {"Users", "Preferences", "JournalEntries", "Resources"};
                boolean allExist = true;
                for (String tableName : requiredTables) {
                    try (Connection conn = db.getConnection();
                         Statement stmt = conn.createStatement();
                         ResultSet rs = stmt.executeQuery(
                                 "SELECT name FROM sqlite_master WHERE type='table' AND name='" + tableName + "'")) {
                        if (!rs.next()) {
                            System.out.println("  Missing table: " + tableName);
                            allExist = false;
                        }
                    }
                }
                if (allExist) {
                    System.out.println("PASS: All required tables exist");
                    passed++;
                } else {
                    System.out.println("FAIL: Some tables missing");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // ============================================================
            // GET CONNECTION TESTS
            // ============================================================
            System.out.println("\n" + "=".repeat(60));
            System.out.println("GET CONNECTION TESTS");
            System.out.println("=".repeat(60));

            // Test 5: getConnection returns valid connection
            System.out.println("\n--- Test 5: getConnection returns valid connection ---");
            try {
                Connection conn = db.getConnection();
                if (conn != null && !conn.isClosed()) {
                    System.out.println("PASS: Valid connection returned");
                    passed++;
                    conn.close();
                } else {
                    System.out.println("FAIL: Connection is null or closed");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 6: Multiple connections can be opened
            System.out.println("\n--- Test 6: Multiple connections can be opened ---");
            try {
                Connection conn1 = db.getConnection();
                Connection conn2 = db.getConnection();
                if (conn1 != null && conn2 != null && !conn1.isClosed() && !conn2.isClosed()) {
                    System.out.println("PASS: Multiple connections opened successfully");
                    passed++;
                } else {
                    System.out.println("FAIL: Could not open multiple connections");
                    failed++;
                }
                conn1.close();
                conn2.close();
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // ============================================================
            // EXECUTE UPDATE TESTS
            // ============================================================
            System.out.println("\n" + "=".repeat(60));
            System.out.println("EXECUTE UPDATE TESTS");
            System.out.println("=".repeat(60));

            // Test 7: Insert user with executeUpdate
            System.out.println("\n--- Test 7: Insert user with executeUpdate ---");
            try {
                String insertSql = "INSERT INTO Users (UserName, PreferenceID, Hash, SaltHash) VALUES (?, ?, ?, ?)";
                db.executeUpdate(insertSql, "testUser1", 1, "hashValue123", "saltValue456");
                System.out.println("PASS: User inserted successfully");
                passed++;
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 8: Insert with special characters
            System.out.println("\n--- Test 8: Insert with special characters ---");
            try {
                String insertSql = "INSERT INTO Users (UserName, PreferenceID, Hash, SaltHash) VALUES (?, ?, ?, ?)";
                db.executeUpdate(insertSql, "user'with\"special;chars", 1, "hash", "salt");
                System.out.println("PASS: Special characters handled correctly");
                passed++;
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 9: SQL injection is prevented
            System.out.println("\n--- Test 9: SQL injection is prevented ---");
            try {
                String maliciousInput = "'; DROP TABLE Users; --";
                db.executeUpdate("INSERT INTO Users (UserName, PreferenceID, Hash, SaltHash) VALUES (?, ?, ?, ?)",
                        maliciousInput, 1, "hash", "salt");
                try (Connection conn = db.getConnection();
                     Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(
                             "SELECT name FROM sqlite_master WHERE type='table' AND name='Users'")) {
                    if (rs.next()) {
                        System.out.println("PASS: SQL injection prevented, table still exists");
                        passed++;
                    } else {
                        System.out.println("FAIL: SQL injection succeeded, table dropped!");
                        failed++;
                    }
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 10: Invalid SQL throws exception
            System.out.println("\n--- Test 10: Invalid SQL throws exception ---");
            try {
                db.executeUpdate("INVALID SQL STATEMENT");
                System.out.println("FAIL: Should have thrown exception");
                failed++;
            } catch (SQLException e) {
                System.out.println("PASS: SQLException thrown for invalid SQL");
                passed++;
            } catch (Exception e) {
                System.out.println("FAIL: Wrong exception type - " + e.getClass().getName());
                failed++;
            }

            // ============================================================
            // GET USER TESTS
            // ============================================================
            System.out.println("\n" + "=".repeat(60));
            System.out.println("GET USER TESTS");
            System.out.println("=".repeat(60));

            // Test 11: Get existing user
            System.out.println("\n--- Test 11: Get existing user ---");
            try {
                User user = db.getUser("testUser1");
                if (user != null) {
                    System.out.println("PASS: User found");
                    passed++;
                } else {
                    System.out.println("FAIL: User not found");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 12: Verify user fields populated correctly
            System.out.println("\n--- Test 12: User fields populated correctly ---");
            try {
                User user = db.getUser("testUser1");
                boolean allFieldsCorrect = user != null
                        && user.getUserName().equals("testUser1")
                        && user.getHash().equals("hashValue123")
                        && user.getSaltHash().equals("saltValue456")
                        && user.getUserID() > 0;
                if (allFieldsCorrect) {
                    System.out.println("PASS: All user fields populated correctly");
                    passed++;
                } else {
                    System.out.println("FAIL: Some fields incorrect");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 13: Get non-existent user returns null
            System.out.println("\n--- Test 13: Non-existent user returns null ---");
            try {
                User user = db.getUser("nonExistentUser12345");
                if (user == null) {
                    System.out.println("PASS: Null returned for non-existent user");
                    passed++;
                } else {
                    System.out.println("FAIL: Should have returned null");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 14: Get user with empty string
            System.out.println("\n--- Test 14: Empty username returns null ---");
            try {
                User user = db.getUser("");
                if (user == null) {
                    System.out.println("PASS: Null returned for empty username");
                    passed++;
                } else {
                    System.out.println("FAIL: Should have returned null");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // ============================================================
            // GET JOURNAL ENTRY TESTS (with encryption)
            // ============================================================
            System.out.println("\n" + "=".repeat(60));
            System.out.println("GET JOURNAL ENTRY TESTS");
            System.out.println("=".repeat(60));

            // Setup encryption key
            testSalt = Encryption.generateSalt();
            testKey = Encryption.generateKey(testPassword, testSalt);

            // Create test user for journal entries
            String testHash = Encryption.hashPassword(testPassword, testSalt);
            db.executeUpdate("INSERT INTO Users (UserName, PreferenceID, Hash, SaltHash) VALUES (?, ?, ?, ?)",
                    "journalUser", 1, testHash, testSalt);
            User journalUser = db.getUser("journalUser");
            int journalUserID = journalUser.getUserID();

            // Insert test journal entry
            byte[] encContent = Encryption.encrypt(testKey, "Test journal content");
            byte[] encTopics = Encryption.encrypt(testKey, "health,wellness");
            db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
                    journalUserID, "2024-01-15", encContent, encTopics);

            // Test 15: Get existing journal entry
            System.out.println("\n--- Test 15: Get existing journal entry ---");
            try {
                JournalEntry entry = db.getJournalEntry(1);
                if (entry != null) {
                    System.out.println("PASS: Journal entry found");
                    passed++;
                } else {
                    System.out.println("FAIL: Journal entry not found");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 16: Verify journal entry fields
            System.out.println("\n--- Test 16: Journal entry fields correct ---");
            try {
                JournalEntry entry = db.getJournalEntry(1);
                boolean fieldsCorrect = entry != null
                        && entry.getJournalID() == 1
                        && entry.getUserID() == journalUserID
                        && entry.getDate().equals("2024-01-15");
                if (fieldsCorrect) {
                    System.out.println("PASS: All fields correct");
                    System.out.println("  JournalID: " + entry.getJournalID());
                    System.out.println("  UserID: " + entry.getUserID());
                    System.out.println("  Date: " + entry.getDate());
                    passed++;
                } else {
                    System.out.println("FAIL: Some fields incorrect");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 17: Decrypt journal entry content
            System.out.println("\n--- Test 17: Decrypt journal entry content ---");
            try {
                JournalEntry entry = db.getJournalEntry(1);
                String decryptedContent = entry.getContent(testKey);
                String decryptedTopics = entry.getTopics(testKey);
                if (decryptedContent.equals("Test journal content") && decryptedTopics.equals("health,wellness")) {
                    System.out.println("PASS: Content decrypted correctly");
                    System.out.println("  Content: " + decryptedContent);
                    System.out.println("  Topics: " + decryptedTopics);
                    passed++;
                } else {
                    System.out.println("FAIL: Decryption mismatch");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 18: Get non-existent journal entry returns null
            System.out.println("\n--- Test 18: Non-existent journal entry returns null ---");
            try {
                JournalEntry entry = db.getJournalEntry(99999);
                if (entry == null) {
                    System.out.println("PASS: Null returned for non-existent entry");
                    passed++;
                } else {
                    System.out.println("FAIL: Should have returned null");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 19: Get journal entry with negative ID
            System.out.println("\n--- Test 19: Negative ID returns null ---");
            try {
                JournalEntry entry = db.getJournalEntry(-1);
                if (entry == null) {
                    System.out.println("PASS: Null returned for negative ID");
                    passed++;
                } else {
                    System.out.println("FAIL: Should have returned null");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 20: Get journal entry with zero ID
            System.out.println("\n--- Test 20: Zero ID returns null ---");
            try {
                JournalEntry entry = db.getJournalEntry(0);
                if (entry == null) {
                    System.out.println("PASS: Null returned for zero ID");
                    passed++;
                } else {
                    System.out.println("FAIL: Should have returned null");
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // ============================================================
            // GET JOURNAL ENTRIES BY USER ID TESTS
            // ============================================================
            System.out.println("\n" + "=".repeat(60));
            System.out.println("GET JOURNAL ENTRIES BY USER ID TESTS");
            System.out.println("=".repeat(60));

            // Insert more journal entries for the user
            for (int i = 2; i <= 5; i++) {
                byte[] content = Encryption.encrypt(testKey, "Entry number " + i);
                byte[] topics = Encryption.encrypt(testKey, "topic" + i);
                db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
                        journalUserID, "2024-01-" + String.format("%02d", 15 + i), content, topics);
            }

            // Test 21: Get all entries for user
            System.out.println("\n--- Test 21: Get all entries for user ---");
            try {
                List<JournalEntry> entries = db.getJournalEntriesByUserID(journalUserID);
                if (entries != null && entries.size() == 5) {
                    System.out.println("PASS: Retrieved all 5 entries for user");
                    passed++;
                } else {
                    System.out.println("FAIL: Expected 5 entries, got " + (entries == null ? "null" : entries.size()));
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 22: Entries are ordered by date DESC
            System.out.println("\n--- Test 22: Entries ordered by date DESC ---");
            try {
                List<JournalEntry> entries = db.getJournalEntriesByUserID(journalUserID);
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

            // Test 23: All entries belong to correct user
            System.out.println("\n--- Test 23: All entries belong to correct user ---");
            try {
                List<JournalEntry> entries = db.getJournalEntriesByUserID(journalUserID);
                boolean allCorrectUser = true;
                for (JournalEntry entry : entries) {
                    if (entry.getUserID() != journalUserID) {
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

            // Test 24: Get entries for user with no entries returns empty list
            System.out.println("\n--- Test 24: User with no entries returns empty list ---");
            try {
                // Create user with no entries
                db.executeUpdate("INSERT INTO Users (UserName, PreferenceID, Hash, SaltHash) VALUES (?, ?, ?, ?)",
                        "noEntriesUser", 1, "hash", "salt");
                User noEntriesUser = db.getUser("noEntriesUser");

                List<JournalEntry> entries = db.getJournalEntriesByUserID(noEntriesUser.getUserID());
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

            // Test 25: Get entries for non-existent user returns empty list
            System.out.println("\n--- Test 25: Non-existent user returns empty list ---");
            try {
                List<JournalEntry> entries = db.getJournalEntriesByUserID(99999);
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

            // Test 26: Get entries for negative user ID returns empty list
            System.out.println("\n--- Test 26: Negative user ID returns empty list ---");
            try {
                List<JournalEntry> entries = db.getJournalEntriesByUserID(-1);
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

            // Test 27: Entries can be decrypted from list
            System.out.println("\n--- Test 27: Entries from list can be decrypted ---");
            try {
                List<JournalEntry> entries = db.getJournalEntriesByUserID(journalUserID);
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

            // Insert entries for user2
            for (int i = 1; i <= 3; i++) {
                byte[] content = Encryption.encrypt(user2Key, "User2 entry " + i);
                byte[] topics = Encryption.encrypt(user2Key, "user2topic" + i);
                db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
                        user2.getUserID(), "2024-02-" + String.format("%02d", i), content, topics);
            }

            // Test 28: Each user only sees their own entries
            System.out.println("\n--- Test 28: Each user only sees their own entries ---");
            try {
                List<JournalEntry> user1Entries = db.getJournalEntriesByUserID(journalUserID);
                List<JournalEntry> user2Entries = db.getJournalEntriesByUserID(user2.getUserID());

                boolean user1Correct = user1Entries.size() == 5;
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
                    failed++;
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
                failed++;
            }

            // Test 29: User cannot decrypt other user's entries
            System.out.println("\n--- Test 29: Cannot decrypt other user's entries ---");
            try {
                List<JournalEntry> user2Entries = db.getJournalEntriesByUserID(user2.getUserID());
                JournalEntry otherUserEntry = user2Entries.get(0);

                try {
                    String decrypted = otherUserEntry.getContent(testKey); // Using wrong key
                    if (!decrypted.equals("User2 entry 3") && !decrypted.equals("User2 entry 2") && !decrypted.equals("User2 entry 1")) {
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

            // Test 30: User can decrypt their own entries from list
            System.out.println("\n--- Test 30: User can decrypt own entries from list ---");
            try {
                List<JournalEntry> user2Entries = db.getJournalEntriesByUserID(user2.getUserID());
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
            // EDGE CASE TESTS
            // ============================================================
            System.out.println("\n" + "=".repeat(60));
            System.out.println("EDGE CASE TESTS");
            System.out.println("=".repeat(60));

            // Test 31: Unicode content in journal entries
            System.out.println("\n--- Test 31: Unicode content in entries ---");
            try {
                String unicodeContent = "日本語テスト 🎉 émoji тест العربية";
                byte[] encUnicode = Encryption.encrypt(testKey, unicodeContent);
                byte[] encTopics2 = Encryption.encrypt(testKey, "unicode");

                db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
                        journalUserID, "2024-03-01", encUnicode, encTopics2);

                List<JournalEntry> entries = db.getJournalEntriesByUserID(journalUserID);
                JournalEntry unicodeEntry = entries.get(0); // Should be first due to DESC order

                String decrypted = unicodeEntry.getContent(testKey);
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

            // Test 32: Large number of entries
            System.out.println("\n--- Test 32: Large number of entries ---");
            try {
                // Create user for bulk test
                db.executeUpdate("INSERT INTO Users (UserName, PreferenceID, Hash, SaltHash) VALUES (?, ?, ?, ?)",
                        "bulkUser", 1, "hash", "salt");
                User bulkUser = db.getUser("bulkUser");

                // Insert 50 entries
                for (int i = 1; i <= 50; i++) {
                    byte[] content = Encryption.encrypt(testKey, "Bulk entry " + i);
                    byte[] topics = Encryption.encrypt(testKey, "bulk");
                    db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
                            bulkUser.getUserID(), "2024-04-" + String.format("%02d", (i % 28) + 1), content, topics);
                }

                List<JournalEntry> entries = db.getJournalEntriesByUserID(bulkUser.getUserID());
                if (entries.size() == 50) {
                    System.out.println("PASS: Retrieved all 50 entries");
                    passed++;
                } else {
                    System.out.println("FAIL: Expected 50 entries, got " + entries.size());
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

