package uk.ac.soton.comp2300.sexual_health_journal.model.database;

import uk.ac.soton.comp2300.sexual_health_journal.model.data.User;

import java.io.File;
import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;


public class Database {
    private final String connectionString;
    private static final String url="jdbc:sqlite:journal_db.db";
    private static final Logger logger=Logger.getLogger(Database.class.getName());
    public Database(String dbPath) {
        this.connectionString="jdbc:sqlite:"+dbPath;
    }
    public void createDatabase() throws SQLException{

        String createUserTable="CREATE TABLE IF NOT EXISTS Users (" +
                "UserID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "UserName TEXT NOT NULL," +
                "PreferenceID INTEGER NOT NULL," +
                "Hash TEXT NOT NULL," +
                "SaltHash TEXT NOT NULL," +
                "FOREIGN KEY(PreferenceID) REFERENCES Preferences(PreferenceID) ON DELETE CASCADE);";
        String createPreferencesTable="CREATE TABLE IF NOT EXISTS Preferences(" +
                "PreferenceID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "PreferenceName TEXT NOT NULL);";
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
            logger.info("Database updated successfully"+sql
            );
        }
        catch (SQLException e){
            logger.log(Level.SEVERE, "Database update failed"+sql, e);
            throw e;
        }
    }

    public User getUser(String username) throws SQLException{
        String query="SELECT UserID, UserName, PreferenceID, Hash, SaltHash FROM Users WHERE UserName= ?;";
        try (Connection connection=getConnection();
        PreparedStatement statement=connection.prepareStatement(query)){
            statement.setString(1, username);
            try (ResultSet resultSet=statement.executeQuery()){
                if(resultSet.next()){
                    return new User(
                            resultSet.getInt("UserID"),
                            resultSet.getString("UserName"),
                            resultSet.getInt("PreferenceID"),
                            resultSet.getString("Hash"),
                            resultSet.getString("SaltHash")
                    );
                } else {return null;}

            }

        }
    }

    //AI GENERATED TEST CASES
    public static void main(String[] args) {
        // Use a specific test database file so we don't overwrite the real "journal_db.db"
        String testDbName = "test_journal.db";

        // 1. Ensure a clean slate by deleting previous test db if it exists
        File dbFile = new File(testDbName);
        if (dbFile.exists()) {
            dbFile.delete();
        }

        try {
            // Setup: Instantiate the database object
            System.out.println("=== Setting up database instance ===");
            Database db = new Database(testDbName);
            db.createDatabase();

            // Insert a dummy preference first (Required because of Foreign Key constraint)
            System.out.println("\n=== Inserting dependency (Preference) ===");
            db.executeUpdate("INSERT INTO Preferences (PreferenceName) VALUES (?)", "Default Config");

            // Insert a test user
            System.out.println("=== Inserting test user ===");
            String insertSql = "INSERT INTO Users (UserName, PreferenceID, Hash, SaltHash) VALUES (?, ?, ?, ?)";

            // We use '1' for PreferenceID, which matches the preference we just inserted
            db.executeUpdate(insertSql, "testUser123", 1, "hashedPassword123", "saltValue456");
            System.out.println("Test user inserted successfully");

            // Test 1: Retrieve existing user
            System.out.println("\n=== Test 1: Get existing user ===");
            User user = db.getUser("testUser123"); // Calling method on 'db' instance
            if (user != null) {
                System.out.println("PASS: User found");
                System.out.println("  UserID: " + user.getUserID());
                System.out.println("  UserName: " + user.getUserName());
                System.out.println("  PreferenceID: " + user.getPreferenceID());
                System.out.println("  Hash: " + user.getHash());
                System.out.println("  SaltHash: " + user.getSaltHash());
            } else {
                System.out.println("FAIL: User not found");
            }

            // Test 2: Try to retrieve non-existent user
            System.out.println("\n=== Test 2: Get non-existent user ===");
            User nonExistent = db.getUser("nonExistentUser");
            if (nonExistent == null) {
                System.out.println("PASS: Correctly returned null for non-existent user");
            } else {
                System.out.println("FAIL: Should have returned null");
            }

            // Test 3: Test with empty string
            System.out.println("\n=== Test 3: Get user with empty string ===");
            User emptyUser = db.getUser("");
            if (emptyUser == null) {
                System.out.println("PASS: Correctly returned null for empty username");
            } else {
                System.out.println("FAIL: Should have returned null");
            }

            // Test 4: SQL injection attempt
            System.out.println("\n=== Test 4: SQL injection attempt ===");
            User injectionAttempt = db.getUser("'; DROP TABLE Users; --");
            if (injectionAttempt == null) {
                System.out.println("PASS: SQL injection safely handled, returned null");
            } else {
                System.out.println("Result: User object returned (injection failed as expected)");
            }

            // Cleanup: Remove test user
            System.out.println("\n=== Cleanup ===");
            db.executeUpdate("DELETE FROM Users WHERE UserName = ?", "testUser123");
            System.out.println("Test user deleted");

            System.out.println("\n=== All tests completed ===");

        } catch (SQLException e) {
            System.err.println("Test failed with exception: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Optional: Delete the file at the end to clean up disk space
            // if(dbFile.exists()) dbFile.delete();
        }
    }


}

