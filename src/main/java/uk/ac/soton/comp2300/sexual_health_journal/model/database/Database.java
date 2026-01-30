package uk.ac.soton.comp2300.sexual_health_journal.model.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;


public class Database {
    private static final String url="jdbc:sqlite:journal_db.db";
    private static final Logger logger=Logger.getLogger(Database.class.getName());
    public static void createDatabase() throws SQLException{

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
        try (Connection connection = DriverManager.getConnection(url);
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
    public static Connection getConnection() throws SQLException{
        return DriverManager.getConnection(url);
    }
    //must be used for any insertion, or editing queries to prevent sql injection attacks, see example in test to see example input
    public static void executeUpdate(String sql, Object... args) throws SQLException{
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
    //can be used to fetch information
    public static void executeQuery(String query) throws SQLException{
        try (Connection connection = getConnection();
        Statement statement=connection.createStatement()){
            statement.execute(query);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }



//    public static void main(String[] args) {
//        System.out.println("--- Starting Database Test ---");
//
//        try {
//            // delete old db to start fresh (cleanup)
//            java.io.File dbFile = new java.io.File("journal_db");
//            if (dbFile.exists()) {
//                boolean deleted = dbFile.delete();
//                System.out.println("Old database file deleted: " + deleted);
//            }
//
//            // test creation
//            createDatabase();
//            if (dbFile.exists()) {
//                System.out.println("PASS: Database file created.");
//            } else {
//                System.err.println("FAIL: Database file missing.");
//            }
//
//            // test connection
//            try (Connection conn = getConnection()) {
//                if (conn.isValid(2)) {
//                    System.out.println("PASS: Connection established.");
//                }
//            }
//
//            // test insertion query execution
//            String testQuery = "INSERT INTO Preferences (PreferenceName) VALUES (?)";
//            String preference="testPref";
//            executeUpdate(testQuery,  preference);
//            System.out.println("PASS: executeQuery ran without error.");
//
//        } catch (Exception e) {
//            System.err.println("FAIL: Exception occurred.");
//            e.printStackTrace();
//        }
//
//        System.out.println("--- Test Finished ---");
//    }
}

