package uk.ac.soton.comp2300.sexual_health_journal.model.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;


public class Database {
    private static final Logger logger=Logger.getLogger(Database.class.getName());
    public static void createDatabase() throws SQLException{

        String url="jdbc:sqlite:journal_db";
        String createUserTable="CREATE TABLE IF NOT EXISTS Users (" +
                "UserID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "UserName TEXT NOT NULL," +
                "Password TEXT NOT NULL," +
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
                "Content TEXT NOT NULL," +
                "Topics  TEXT NOT NULL," +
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


}
