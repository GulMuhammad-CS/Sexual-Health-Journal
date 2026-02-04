package uk.ac.soton.comp2300.sexual_health_journal.model.database;

import uk.ac.soton.comp2300.sexual_health_journal.model.data.JournalEntry;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.User;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.Encryption;

import javax.crypto.SecretKey;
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
            System.out.println("Database updated successfully"+sql);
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

    //AI GENERATED TEST CASES

}

