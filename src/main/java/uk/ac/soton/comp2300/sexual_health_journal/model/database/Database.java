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
    //AI GENERATED TESTS
    public static void main(String[] args) {
        String testDbName = "test_suite_run.db";
        int passed = 0;
        int failed = 0;

        System.out.println("==========================================");
        System.out.println("STARTING DATABASE TEST SUITE (25 CASES)");
        System.out.println("==========================================");

        // clean start
        File dbFile = new File(testDbName);
        if (dbFile.exists()) dbFile.delete();

        Database db = null;

        try {
            // --- GROUP 1: SETUP & INITIALIZATION ---

            // Test 1: Constructor
            System.out.print("Test 1: Constructor initialization... ");
            try {
                db = new Database(testDbName);
                System.out.println("PASS");
                passed++;
            } catch (Exception e) { System.out.println("FAIL"); failed++; e.printStackTrace(); }

            // Test 2: Create Database (Schema)
            System.out.print("Test 2: Creating tables (Schema)... ");
            try {
                db.createDatabase();
                // Verify by trying to query a system table
                db.getConnection().createStatement().execute("SELECT * FROM Users");
                System.out.println("PASS");
                passed++;
            } catch (Exception e) { System.out.println("FAIL"); failed++; e.printStackTrace(); }

            // Test 3: Idempotency (Running createDatabase twice shouldn't crash)
            System.out.print("Test 3: Re-running createDatabase (Idempotency)... ");
            try {
                db.createDatabase();
                System.out.println("PASS");
                passed++;
            } catch (Exception e) { System.out.println("FAIL"); failed++; e.printStackTrace(); }

            // Test 4: Get Connection
            System.out.print("Test 4: Testing getConnection()... ");
            try (Connection conn = db.getConnection()) {
                if (conn != null && !conn.isClosed()) {
                    System.out.println("PASS");
                    passed++;
                } else throw new SQLException("Connection closed");
            } catch (Exception e) { System.out.println("FAIL"); failed++; e.printStackTrace(); }


            // --- GROUP 2: USER OPERATIONS ---

            // Test 5: Insert Valid User
            System.out.print("Test 5: Insert valid user... ");
            try {
                db.executeUpdate("INSERT INTO Users (UserName, Hash, SaltHash) VALUES (?, ?, ?)",
                        "TestUser1", "hash1", "salt1");
                System.out.println("PASS");
                passed++;
            } catch (Exception e) { System.out.println("FAIL"); failed++; e.printStackTrace(); }

            // Test 6: Get User (Select)
            System.out.print("Test 6: Retrieve existing user... ");
            try {
                User u = db.getUser("TestUser1");
                if (u != null && u.getUserName().equals("TestUser1")) {
                    System.out.println("PASS");
                    passed++;
                } else throw new Exception("User not found or mismatch");
            } catch (Exception e) { System.out.println("FAIL"); failed++; e.printStackTrace(); }

            // Test 7: Get Non-Existent User
            System.out.print("Test 7: Retrieve non-existent user... ");
            try {
                User u = db.getUser("GhostUser");
                if (u == null) {
                    System.out.println("PASS");
                    passed++;
                } else throw new Exception("Should return null");
            } catch (Exception e) { System.out.println("FAIL"); failed++; e.printStackTrace(); }

            // Test 8: SQL Injection on getUser
            System.out.print("Test 8: SQL Injection protection (getUser)... ");
            try {
                User u = db.getUser("' OR '1'='1");
                if (u == null) {
                    System.out.println("PASS");
                    passed++;
                } else throw new Exception("Injection succeeded!");
            } catch (Exception e) { System.out.println("FAIL"); failed++; e.printStackTrace(); }

            // Test 9: Insert User with NULL (Should Fail due to NOT NULL constraint)
            System.out.print("Test 9: Insert User with NULL fields (Constraint Check)... ");
            try {
                db.executeUpdate("INSERT INTO Users (UserName, Hash, SaltHash) VALUES (?, ?, ?)",
                        null, "hash", "salt");
                System.out.println("FAIL (Expected Exception)"); failed++;
            } catch (SQLException e) {
                System.out.println("PASS (Caught expected error)"); passed++;
            } catch (Exception e) { System.out.println("FAIL (Wrong exception)"); failed++; }


            // --- GROUP 3: PREFERENCES (FK Constraints) ---

            // Test 10: Insert Preference for Existing User
            System.out.print("Test 10: Insert Preferences for TestUser1... ");
            try {
                // Need ID first
                User u = db.getUser("TestUser1");
                db.executeUpdate("INSERT INTO Preferences (UserID, GeneralTerms, JournalProcessing, JournalDeletion) VALUES (?, ?, ?, ?)",
                        u.getUserID(), true, false, true);
                System.out.println("PASS");
                passed++;
            } catch (Exception e) { System.out.println("FAIL"); failed++; e.printStackTrace(); }

            // Test 11: Get Preferences
            System.out.print("Test 11: Retrieve Preferences... ");
            try {
                User u = db.getUser("TestUser1");
                Preferences p = db.getPreferences(u.getUserID());
                if (p != null && p.isGeneralTerms()) {
                    System.out.println("PASS");
                    passed++;
                } else throw new Exception("Prefs null or incorrect");
            } catch (Exception e) { System.out.println("FAIL"); failed++; e.printStackTrace(); }

            // Test 12: Insert Preference for Non-Existent User (FK Violation)
            System.out.print("Test 12: Insert Prefs for Ghost User (FK Constraint)... ");
            try {
                db.executeUpdate("INSERT INTO Preferences (UserID, GeneralTerms, JournalProcessing, JournalDeletion) VALUES (?, ?, ?, ?)",
                        9999, true, true, true);
                System.out.println("FAIL (Should have thrown FK error)"); failed++;
            } catch (SQLException e) {
                // SQLite error code 19 is Constraint Violation
                System.out.println("PASS (Caught FK violation)"); passed++;
            } catch (Exception e) { System.out.println("FAIL " + e.getMessage()); failed++; }

            // Test 13: Update Preferences
            System.out.print("Test 13: Update existing preferences... ");
            try {
                User u = db.getUser("TestUser1");
                db.executeUpdate("UPDATE Preferences SET GeneralTerms = ? WHERE UserID = ?", false, u.getUserID());
                Preferences p = db.getPreferences(u.getUserID());
                if (!p.isGeneralTerms()) {
                    System.out.println("PASS");
                    passed++;
                } else throw new Exception("Update failed");
            } catch (Exception e) { System.out.println("FAIL"); failed++; e.printStackTrace(); }

            // Test 14: Duplicate Preference ID (UserID is Primary Key in Prefs)
            System.out.print("Test 14: Insert Duplicate Preference Row (PK Constraint)... ");
            try {
                User u = db.getUser("TestUser1");
                db.executeUpdate("INSERT INTO Preferences (UserID, GeneralTerms, JournalProcessing, JournalDeletion) VALUES (?, ?, ?, ?)",
                        u.getUserID(), true, true, true);
                System.out.println("FAIL (Allowed duplicate PK)"); failed++;
            } catch (SQLException e) {
                System.out.println("PASS (Caught Unique constraint violation)"); passed++;
            } catch (Exception e) { System.out.println("FAIL"); failed++; }


            // --- GROUP 4: JOURNAL & RESOURCES ---

            // Test 15: Insert Journal Entry
            System.out.print("Test 15: Insert Journal Entry... ");
            try {
                User u = db.getUser("TestUser1");
                db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
                        u.getUserID(), "2026-02-05", "Today was good", "Happy");
                System.out.println("PASS");
                passed++;
            } catch (Exception e) { System.out.println("FAIL"); failed++; e.printStackTrace(); }

            // Test 16: Insert Journal with Invalid UserID (FK Check)
            System.out.print("Test 16: Insert Journal for invalid user... ");
            try {
                db.executeUpdate("INSERT INTO JournalEntries (UserID, Date, Content, Topics) VALUES (?, ?, ?, ?)",
                        9999, "2026-02-05", "Text", "Topic");
                System.out.println("FAIL (FK ignored)"); failed++;
            } catch (SQLException e) {
                System.out.println("PASS (Caught FK violation)"); passed++;
            } catch (Exception e) { System.out.println("FAIL"); failed++; }

            // Test 17: Insert Resource
            System.out.print("Test 17: Insert Resource... ");
            try {
                db.executeUpdate("INSERT INTO Resources (Title, Summary, adviceInfo, Image, ScenarioInfo, url, relatedTopics) VALUES (?,?,?,?,?,?,?)",
                        "Test Title", "Sum", "Adv", "Img", "Scen", "URL", "Topic");
                System.out.println("PASS");
                passed++;
            } catch (Exception e) { System.out.println("FAIL"); failed++; e.printStackTrace(); }


            // --- GROUP 5: ADVANCED & EDGE CASES ---

            // Test 18: Special Characters in Username
            System.out.print("Test 18: Special Characters in Input... ");
            try {
                db.executeUpdate("INSERT INTO Users (UserName, Hash, SaltHash) VALUES (?, ?, ?)",
                        "User@!#$%^&*", "h", "s");
                User u = db.getUser("User@!#$%^&*");
                if (u != null) { System.out.println("PASS"); passed++; }
                else throw new Exception("Failed to retrieve special chars");
            } catch (Exception e) { System.out.println("FAIL"); failed++; e.printStackTrace(); }

            // Test 19: Long Text Handling
            System.out.print("Test 19: Large Text Insertion... ");
            try {
                String longText = "A".repeat(5000);
                db.executeUpdate("INSERT INTO Users (UserName, Hash, SaltHash) VALUES (?, ?, ?)",
                        "LongUser", longText, "s");
                System.out.println("PASS");
                passed++;
            } catch (Exception e) { System.out.println("FAIL"); failed++; e.printStackTrace(); }

            // Test 20: SQL Injection in update values
            System.out.print("Test 20: SQL Injection in INSERT values... ");
            try {
                // Attempt to close quote and comment out rest
                String badInput = "Test'); DROP TABLE Users; --";
                db.executeUpdate("INSERT INTO Users (UserName, Hash, SaltHash) VALUES (?, ?, ?)",
                        badInput, "h", "s");
                // If table still exists, we are good
                db.getUser("TestUser1");
                System.out.println("PASS");
                passed++;
            } catch (Exception e) { System.out.println("FAIL (Table might be dropped)"); failed++; }

            // Test 21: Delete User checks FK on Preferences (Should FAIL without Cascade)
            // Your schema does NOT have ON DELETE CASCADE for Preferences
            System.out.print("Test 21: Delete User with existing Prefs (Constraint)... ");
            try {
                User u = db.getUser("TestUser1");
                db.executeUpdate("DELETE FROM Users WHERE UserID = ?", u.getUserID());
                System.out.println("FAIL (Should have stopped deletion due to existing child)"); failed++;
            } catch (SQLException e) {
                System.out.println("PASS (Caught FK constraint preventing delete)"); passed++;
            } catch (Exception e) { System.out.println("FAIL"); failed++; }

            // Test 22: Delete Journal Entries manually
            System.out.print("Test 22: Delete Journal Entries... ");
            try {
                User u = db.getUser("TestUser1");
                db.executeUpdate("DELETE FROM JournalEntries WHERE UserID = ?", u.getUserID());
                System.out.println("PASS");
                passed++;
            } catch (Exception e) { System.out.println("FAIL"); failed++; e.printStackTrace(); }

            // Test 23: Delete Preferences manually
            System.out.print("Test 23: Delete Preferences... ");
            try {
                User u = db.getUser("TestUser1");
                db.executeUpdate("DELETE FROM Preferences WHERE UserID = ?", u.getUserID());
                System.out.println("PASS");
                passed++;
            } catch (Exception e) { System.out.println("FAIL"); failed++; e.printStackTrace(); }

            // Test 24: Delete User (Now safe to delete because children are gone)
            System.out.print("Test 24: Delete User (Clean)... ");
            try {
                User u = db.getUser("TestUser1");
                db.executeUpdate("DELETE FROM Users WHERE UserID = ?", u.getUserID());
                if (db.getUser("TestUser1") == null) {
                    System.out.println("PASS");
                    passed++;
                } else throw new Exception("User still exists");
            } catch (Exception e) { System.out.println("FAIL"); failed++; e.printStackTrace(); }

            // Test 25: Get Preferences for deleted user
            System.out.print("Test 25: Get Prefs for deleted user... ");
            try {
                // We deleted TestUser1, logic suggests his ID is invalid now
                // But we need to guess the old ID. Assuming it was 1.
                Preferences p = db.getPreferences(1);
                if (p == null) {
                    System.out.println("PASS");
                    passed++;
                } else throw new Exception("Found ghost preferences");
            } catch (Exception e) { System.out.println("FAIL"); failed++; e.printStackTrace(); }


            // --- SUMMARY ---
            System.out.println("==========================================");
            System.out.println("TESTS COMPLETED");
            System.out.println("Passed: " + passed + "/25");
            System.out.println("Failed: " + failed + "/25");
            System.out.println("==========================================");

        } catch (Exception e) {
            System.err.println("CRITICAL TEST SUITE FAILURE");
            e.printStackTrace();
        } finally {
            //Cleanup file
            if (dbFile.exists()) dbFile.delete();
        }
    }
}

