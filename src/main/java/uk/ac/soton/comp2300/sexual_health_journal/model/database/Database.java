package uk.ac.soton.comp2300.sexual_health_journal.model.database;

import uk.ac.soton.comp2300.sexual_health_journal.model.data.Preferences;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.User;

import java.io.File;
import java.sql.*;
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
                "SaltHash TEXT NOT NULL);";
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
        return DriverManager.getConnection(this.connectionString);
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

    //AI GENERATED TEST CASES
//    public static void main(String[] args) {
//        int passed = 0;
//        int failed = 0;
//
//        String testDbPath = "test_database.db";
//        Database db = null;
//
//        try {
//            // Setup
//            System.out.println("=".repeat(60));
//            System.out.println("DATABASE CLASS TESTS");
//            System.out.println("=".repeat(60));
//
//            // Clean up any existing test database
//            File testDbFile = new File(testDbPath);
//            if (testDbFile.exists()) {
//                testDbFile.delete();
//            }
//
//            // ============================================================
//            // CONSTRUCTOR TESTS
//            // ============================================================
//            System.out.println("\n" + "=".repeat(60));
//            System.out.println("CONSTRUCTOR TESTS");
//            System.out.println("=".repeat(60));
//
//            // Test 1: Create Database instance
//            System.out.println("\n--- Test 1: Create Database instance ---");
//            try {
//                db = new Database(testDbPath);
//                System.out.println("PASS: Database instance created successfully");
//                passed++;
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // Test 2: Create Database with different path
//            System.out.println("\n--- Test 2: Create Database with different path ---");
//            try {
//                Database db2 = new Database("another_test.db");
//                System.out.println("PASS: Database instance with different path created");
//                passed++;
//                // Cleanup
//                new File("another_test.db").delete();
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // ============================================================
//            // CREATE DATABASE TESTS
//            // ============================================================
//            System.out.println("\n" + "=".repeat(60));
//            System.out.println("CREATE DATABASE TESTS");
//            System.out.println("=".repeat(60));
//
//            // Test 3: createDatabase creates tables
//            System.out.println("\n--- Test 3: createDatabase creates tables ---");
//            try {
//                db.createDatabase();
//                // Verify tables exist by querying sqlite_master
//                try (Connection conn = db.getConnection();
//                     Statement stmt = conn.createStatement();
//                     ResultSet rs = stmt.executeQuery(
//                             "SELECT name FROM sqlite_master WHERE type='table' ORDER BY name")) {
//                    int tableCount = 0;
//                    while (rs.next()) {
//                        tableCount++;
//                    }
//                    if (tableCount >= 4) {
//                        System.out.println("PASS: Tables created successfully (found " + tableCount + " tables)");
//                        passed++;
//                    } else {
//                        System.out.println("FAIL: Expected at least 4 tables, found " + tableCount);
//                        failed++;
//                    }
//                }
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // Test 4: Users table has correct columns
//            System.out.println("\n--- Test 4: Users table has correct columns ---");
//            try {
//                try (Connection conn = db.getConnection();
//                     Statement stmt = conn.createStatement();
//                     ResultSet rs = stmt.executeQuery("PRAGMA table_info(Users)")) {
//                    boolean hasUserID = false, hasUserName = false, hasPreferenceID = false;
//                    boolean hasHash = false, hasSaltHash = false;
//                    while (rs.next()) {
//                        String colName = rs.getString("name");
//                        switch (colName) {
//                            case "UserID" -> hasUserID = true;
//                            case "UserName" -> hasUserName = true;
//                            case "PreferenceID" -> hasPreferenceID = true;
//                            case "Hash" -> hasHash = true;
//                            case "SaltHash" -> hasSaltHash = true;
//                        }
//                    }
//                    if (hasUserID && hasUserName && hasPreferenceID && hasHash && hasSaltHash) {
//                        System.out.println("PASS: Users table has all required columns");
//                        passed++;
//                    } else {
//                        System.out.println("FAIL: Users table missing columns");
//                        failed++;
//                    }
//                }
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // Test 5: JournalEntries table exists
//            System.out.println("\n--- Test 5: JournalEntries table exists ---");
//            try {
//                try (Connection conn = db.getConnection();
//                     Statement stmt = conn.createStatement();
//                     ResultSet rs = stmt.executeQuery(
//                             "SELECT name FROM sqlite_master WHERE type='table' AND name='JournalEntries'")) {
//                    if (rs.next()) {
//                        System.out.println("PASS: JournalEntries table exists");
//                        passed++;
//                    } else {
//                        System.out.println("FAIL: JournalEntries table not found");
//                        failed++;
//                    }
//                }
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // Test 6: Resources table exists
//            System.out.println("\n--- Test 6: Resources table exists ---");
//            try {
//                try (Connection conn = db.getConnection();
//                     Statement stmt = conn.createStatement();
//                     ResultSet rs = stmt.executeQuery(
//                             "SELECT name FROM sqlite_master WHERE type='table' AND name='Resources'")) {
//                    if (rs.next()) {
//                        System.out.println("PASS: Resources table exists");
//                        passed++;
//                    } else {
//                        System.out.println("FAIL: Resources table not found");
//                        failed++;
//                    }
//                }
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // Test 7: Preferences table exists
//            System.out.println("\n--- Test 7: Preferences table exists ---");
//            try {
//                try (Connection conn = db.getConnection();
//                     Statement stmt = conn.createStatement();
//                     ResultSet rs = stmt.executeQuery(
//                             "SELECT name FROM sqlite_master WHERE type='table' AND name='Preferences'")) {
//                    if (rs.next()) {
//                        System.out.println("PASS: Preferences table exists");
//                        passed++;
//                    } else {
//                        System.out.println("FAIL: Preferences table not found");
//                        failed++;
//                    }
//                }
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // Test 8: Calling createDatabase twice doesn't fail (IF NOT EXISTS)
//            System.out.println("\n--- Test 8: createDatabase is idempotent ---");
//            try {
//                db.createDatabase();
//                db.createDatabase();
//                System.out.println("PASS: Calling createDatabase multiple times works");
//                passed++;
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // ============================================================
//            // GET CONNECTION TESTS
//            // ============================================================
//            System.out.println("\n" + "=".repeat(60));
//            System.out.println("GET CONNECTION TESTS");
//            System.out.println("=".repeat(60));
//
//            // Test 9: getConnection returns valid connection
//            System.out.println("\n--- Test 9: getConnection returns valid connection ---");
//            try {
//                Connection conn = db.getConnection();
//                if (conn != null && !conn.isClosed()) {
//                    System.out.println("PASS: Valid connection returned");
//                    passed++;
//                    conn.close();
//                } else {
//                    System.out.println("FAIL: Connection is null or closed");
//                    failed++;
//                }
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // Test 10: Multiple connections can be opened
//            System.out.println("\n--- Test 10: Multiple connections can be opened ---");
//            try {
//                Connection conn1 = db.getConnection();
//                Connection conn2 = db.getConnection();
//                if (conn1 != null && conn2 != null && !conn1.isClosed() && !conn2.isClosed()) {
//                    System.out.println("PASS: Multiple connections opened successfully");
//                    passed++;
//                } else {
//                    System.out.println("FAIL: Could not open multiple connections");
//                    failed++;
//                }
//                conn1.close();
//                conn2.close();
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // ============================================================
//            // EXECUTE UPDATE TESTS
//            // ============================================================
//            System.out.println("\n" + "=".repeat(60));
//            System.out.println("EXECUTE UPDATE TESTS");
//            System.out.println("=".repeat(60));
//
//            // Test 11: Insert user with executeUpdate
//            System.out.println("\n--- Test 11: Insert user with executeUpdate ---");
//            try {
//                String insertSql = "INSERT INTO Users (UserName, PreferenceID, Hash, SaltHash) VALUES (?, ?, ?, ?)";
//                db.executeUpdate(insertSql, "testUser1", 1, "hashValue123", "saltValue456");
//                System.out.println("PASS: User inserted successfully");
//                passed++;
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // Test 12: Insert with special characters
//            System.out.println("\n--- Test 12: Insert with special characters ---");
//            try {
//                String insertSql = "INSERT INTO Users (UserName, PreferenceID, Hash, SaltHash) VALUES (?, ?, ?, ?)";
//                db.executeUpdate(insertSql, "user'with\"special;chars", 1, "hash", "salt");
//                System.out.println("PASS: Special characters handled correctly");
//                passed++;
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // Test 13: Update existing record
//            System.out.println("\n--- Test 13: Update existing record ---");
//            try {
//                String updateSql = "UPDATE Users SET Hash = ? WHERE UserName = ?";
//                db.executeUpdate(updateSql, "newHashValue", "testUser1");
//                User user = db.getUser("testUser1");
//                if (user != null && user.getHash().equals("newHashValue")) {
//                    System.out.println("PASS: Record updated successfully");
//                    passed++;
//                } else {
//                    System.out.println("FAIL: Update did not apply");
//                    failed++;
//                }
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // Test 14: Delete record
//            System.out.println("\n--- Test 14: Delete record ---");
//            try {
//                // Insert a user to delete
//                db.executeUpdate("INSERT INTO Users (UserName, PreferenceID, Hash, SaltHash) VALUES (?, ?, ?, ?)",
//                        "toDelete", 1, "hash", "salt");
//                // Delete the user
//                db.executeUpdate("DELETE FROM Users WHERE UserName = ?", "toDelete");
//                User user = db.getUser("toDelete");
//                if (user == null) {
//                    System.out.println("PASS: Record deleted successfully");
//                    passed++;
//                } else {
//                    System.out.println("FAIL: Record still exists");
//                    failed++;
//                }
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // Test 15: executeUpdate with no parameters
//            System.out.println("\n--- Test 15: executeUpdate with no parameters ---");
//            try {
//                db.executeUpdate("DELETE FROM Users WHERE UserName = 'nonexistent'");
//                System.out.println("PASS: executeUpdate with no params works");
//                passed++;
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // Test 16: executeUpdate with invalid SQL throws exception
//            System.out.println("\n--- Test 16: Invalid SQL throws exception ---");
//            try {
//                db.executeUpdate("INVALID SQL STATEMENT");
//                System.out.println("FAIL: Should have thrown exception");
//                failed++;
//            } catch (SQLException e) {
//                System.out.println("PASS: SQLException thrown for invalid SQL");
//                passed++;
//            } catch (Exception e) {
//                System.out.println("FAIL: Wrong exception type - " + e.getClass().getName());
//                failed++;
//            }
//
//            // Test 17: SQL injection is prevented
//            System.out.println("\n--- Test 17: SQL injection is prevented ---");
//            try {
//                String maliciousInput = "'; DROP TABLE Users; --";
//                db.executeUpdate("INSERT INTO Users (UserName, PreferenceID, Hash, SaltHash) VALUES (?, ?, ?, ?)",
//                        maliciousInput, 1, "hash", "salt");
//                // Verify Users table still exists
//                try (Connection conn = db.getConnection();
//                     Statement stmt = conn.createStatement();
//                     ResultSet rs = stmt.executeQuery(
//                             "SELECT name FROM sqlite_master WHERE type='table' AND name='Users'")) {
//                    if (rs.next()) {
//                        System.out.println("PASS: SQL injection prevented, table still exists");
//                        passed++;
//                    } else {
//                        System.out.println("FAIL: SQL injection succeeded, table dropped!");
//                        failed++;
//                    }
//                }
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // ============================================================
//            // GET USER TESTS
//            // ============================================================
//            System.out.println("\n" + "=".repeat(60));
//            System.out.println("GET USER TESTS");
//            System.out.println("=".repeat(60));
//
//            // Clean up and insert fresh test user
//            db.executeUpdate("DELETE FROM Users WHERE UserName LIKE 'getUser%'");
//            db.executeUpdate("INSERT INTO Users (UserName, PreferenceID, Hash, SaltHash) VALUES (?, ?, ?, ?)",
//                    "getUserTest", 2, "testHash123", "testSalt456");
//
//            // Test 18: Get existing user
//            System.out.println("\n--- Test 18: Get existing user ---");
//            try {
//                User user = db.getUser("getUserTest");
//                if (user != null) {
//                    System.out.println("PASS: User found");
//                    passed++;
//                } else {
//                    System.out.println("FAIL: User not found");
//                    failed++;
//                }
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // Test 19: Verify all user fields are populated correctly
//            System.out.println("\n--- Test 19: User fields populated correctly ---");
//            try {
//                User user = db.getUser("getUserTest");
//                boolean allFieldsCorrect = user != null
//                        && user.getUserName().equals("getUserTest")
//                        && user.getPreferenceID() == 2
//                        && user.getHash().equals("testHash123")
//                        && user.getSaltHash().equals("testSalt456")
//                        && user.getUserID() > 0;
//                if (allFieldsCorrect) {
//                    System.out.println("PASS: All user fields populated correctly");
//                    System.out.println("  UserID: " + user.getUserID());
//                    System.out.println("  UserName: " + user.getUserName());
//                    System.out.println("  PreferenceID: " + user.getPreferenceID());
//                    System.out.println("  Hash: " + user.getHash());
//                    System.out.println("  SaltHash: " + user.getSaltHash());
//                    passed++;
//                } else {
//                    System.out.println("FAIL: Some fields incorrect");
//                    failed++;
//                }
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // Test 20: Get non-existent user returns null
//            System.out.println("\n--- Test 20: Non-existent user returns null ---");
//            try {
//                User user = db.getUser("nonExistentUser12345");
//                if (user == null) {
//                    System.out.println("PASS: Null returned for non-existent user");
//                    passed++;
//                } else {
//                    System.out.println("FAIL: Should have returned null");
//                    failed++;
//                }
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // Test 21: Get user with empty string
//            System.out.println("\n--- Test 21: Empty username returns null ---");
//            try {
//                User user = db.getUser("");
//                if (user == null) {
//                    System.out.println("PASS: Null returned for empty username");
//                    passed++;
//                } else {
//                    System.out.println("FAIL: Should have returned null");
//                    failed++;
//                }
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // Test 22: Get user with special characters in name
//            System.out.println("\n--- Test 22: Get user with special characters ---");
//            try {
//                User user = db.getUser("user'with\"special;chars");
//                if (user != null && user.getUserName().equals("user'with\"special;chars")) {
//                    System.out.println("PASS: User with special characters retrieved");
//                    passed++;
//                } else {
//                    System.out.println("FAIL: Could not retrieve user with special characters");
//                    failed++;
//                }
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // Test 23: SQL injection in getUser is prevented
//            System.out.println("\n--- Test 23: SQL injection in getUser prevented ---");
//            try {
//                User user = db.getUser("' OR '1'='1");
//                // This should return null, not all users
//                if (user == null) {
//                    System.out.println("PASS: SQL injection prevented");
//                    passed++;
//                } else {
//                    System.out.println("FAIL: SQL injection might have worked");
//                    failed++;
//                }
//            } catch (Exception e) {
//                System.out.println("PASS: SQL injection safely handled with exception");
//                passed++;
//            }
//
//            // Test 24: Case sensitivity of username lookup
//            System.out.println("\n--- Test 24: Username case sensitivity ---");
//            try {
//                User user = db.getUser("GETUSERTEST");
//                if (user == null) {
//                    System.out.println("INFO: Username lookup is case-sensitive");
//                    passed++;
//                } else {
//                    System.out.println("INFO: Username lookup is case-insensitive");
//                    passed++;
//                }
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // Test 25: UserID is auto-incremented
//            System.out.println("\n--- Test 25: UserID auto-increment ---");
//            try {
//                db.executeUpdate("INSERT INTO Users (UserName, PreferenceID, Hash, SaltHash) VALUES (?, ?, ?, ?)",
//                        "autoIncUser1", 1, "hash", "salt");
//                db.executeUpdate("INSERT INTO Users (UserName, PreferenceID, Hash, SaltHash) VALUES (?, ?, ?, ?)",
//                        "autoIncUser2", 1, "hash", "salt");
//                User user1 = db.getUser("autoIncUser1");
//                User user2 = db.getUser("autoIncUser2");
//                if (user1 != null && user2 != null && user2.getUserID() > user1.getUserID()) {
//                    System.out.println("PASS: UserID auto-increments correctly");
//                    System.out.println("  User1 ID: " + user1.getUserID() + ", User2 ID: " + user2.getUserID());
//                    passed++;
//                } else {
//                    System.out.println("FAIL: UserID not auto-incrementing");
//                    failed++;
//                }
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // ============================================================
//            // EDGE CASE TESTS
//            // ============================================================
//            System.out.println("\n" + "=".repeat(60));
//            System.out.println("EDGE CASE TESTS");
//            System.out.println("=".repeat(60));
//
//            // Test 26: Very long username
//            System.out.println("\n--- Test 26: Very long username ---");
//            try {
//                String longUsername = "a".repeat(1000);
//                db.executeUpdate("INSERT INTO Users (UserName, PreferenceID, Hash, SaltHash) VALUES (?, ?, ?, ?)",
//                        longUsername, 1, "hash", "salt");
//                User user = db.getUser(longUsername);
//                if (user != null && user.getUserName().equals(longUsername)) {
//                    System.out.println("PASS: Long username handled correctly");
//                    passed++;
//                } else {
//                    System.out.println("FAIL: Long username not handled");
//                    failed++;
//                }
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // Test 27: Unicode characters in username
//            System.out.println("\n--- Test 27: Unicode characters in username ---");
//            try {
//                String unicodeUsername = "用户名🎉émoji";
//                db.executeUpdate("INSERT INTO Users (UserName, PreferenceID, Hash, SaltHash) VALUES (?, ?, ?, ?)",
//                        unicodeUsername, 1, "hash", "salt");
//                User user = db.getUser(unicodeUsername);
//                if (user != null && user.getUserName().equals(unicodeUsername)) {
//                    System.out.println("PASS: Unicode username handled correctly");
//                    passed++;
//                } else {
//                    System.out.println("FAIL: Unicode username not handled");
//                    failed++;
//                }
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // Test 28: Null-like string username
//            System.out.println("\n--- Test 28: 'null' string as username ---");
//            try {
//                db.executeUpdate("INSERT INTO Users (UserName, PreferenceID, Hash, SaltHash) VALUES (?, ?, ?, ?)",
//                        "null", 1, "hash", "salt");
//                User user = db.getUser("null");
//                if (user != null && user.getUserName().equals("null")) {
//                    System.out.println("PASS: 'null' string handled as valid username");
//                    passed++;
//                } else {
//                    System.out.println("FAIL: 'null' string not handled correctly");
//                    failed++;
//                }
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // Cleanup
//            System.out.println("\n" + "=".repeat(60));
//            System.out.println("CLEANUP");
//            System.out.println("=".repeat(60));
//            testDbFile = new File(testDbPath);
//            if (testDbFile.exists()) {
//                testDbFile.delete();
//                System.out.println("Test database file deleted");
//            }
//
//            // Summary
//            System.out.println("\n" + "=".repeat(60));
//            System.out.println("TEST SUMMARY");
//            System.out.println("=".repeat(60));
//            System.out.println("Passed: " + passed);
//            System.out.println("Failed: " + failed);
//            System.out.println("Total:  " + (passed + failed));
//            if (failed == 0) {
//                System.out.println("\n✓ ALL TESTS PASSED!");
//            } else {
//                System.out.println("\n✗ SOME TESTS FAILED");
//            }
//
//        } catch (Exception e) {
//            System.err.println("Test setup failed: " + e.getMessage());
//            e.printStackTrace();
//
//            // Cleanup on failure
//            File testDbFile = new File(testDbPath);
//            if (testDbFile.exists()) {
//                testDbFile.delete();
//            }
//        }
//    }


}

