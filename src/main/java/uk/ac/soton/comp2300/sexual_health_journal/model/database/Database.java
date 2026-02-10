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

    // This is a reformatting logger to output logs to std.out instead of std.err for neater logging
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

    // Connects to the database
    public Connection getConnection() throws SQLException{
        Connection connection = DriverManager.getConnection(this.connectionString);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }

    // Helper function for update, deletion, insertion etc to help prevent SQL injection attacks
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


    // Connects to the database and constructs a User object based on their username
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

    // Connects to the database and returns a Preferences Object corresponding to the userID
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

    // Connects to the database and gets a Journal Entry corresponding to the journalID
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


    // Connects to the database and returns a Journal Entry Object for a userId and date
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

    // Connects to the database and returns a list of Journal Objects corresponding to the userId.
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

    // Connects to the database and removes a single journalEntry based on userID and date
    public void removeJournalEntry(int userID, String date) throws SQLException {
        String query = "DELETE FROM JournalEntries WHERE UserID = ? AND Date = ?;";
        try (Connection connection=getConnection();
             PreparedStatement statement=connection.prepareStatement(query)){
            statement.setInt(1, userID);
            statement.setString(2, date);
            statement.execute();
            }
        }
    }


