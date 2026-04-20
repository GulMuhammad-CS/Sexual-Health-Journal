package uk.ac.soton.comp2300.sexual_health_journal.model.database;

import uk.ac.soton.comp2300.sexual_health_journal.model.data.*;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.Encryption;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.seedDatabase;

import javax.crypto.SecretKey;
import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;


public class Database {
    private final String connectionString;
    public static final String name = "journal_db.db";
    private static final Logger logger = Logger.getLogger(Database.class.getName());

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
        this.connectionString = "jdbc:sqlite:" + dbPath;
    }

    public void createDatabase() throws SQLException {

        String createUserTable = "CREATE TABLE IF NOT EXISTS Users (" +
                "UserID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "UserName TEXT NOT NULL," +
                "Hash TEXT NOT NULL," +
                "SaltHash TEXT NOT NULL," +
                "Sex TEXT NOT NULL," +
                "RelationshipStatus BLOB," +
                "GenderIdentity BLOB"+
                ");";
        String createPreferencesTable = "CREATE TABLE IF NOT EXISTS Preferences(" +
                "UserID INTEGER PRIMARY KEY," +
                "GeneralTerms BOOLEAN NOT NULL," +
                "JournalProcessing BOOLEAN NOT NULL," +
                "JournalDeletion BOOLEAN NOT NULL," +
                "HighContrastColour BOOLEAN," +
                "TopicRanking BLOB," +
                "FOREIGN KEY(UserID) REFERENCES Users(UserID));";
        String createJournalTable = "CREATE TABLE IF NOT EXISTS JournalEntries(" +
                "JournalID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "UserID INTEGER NOT NULL," +
                "Date TEXT NOT NULL," +
                "Content BLOB NOT NULL," +
                "Topics BLOB NOT NULL," +
                "Analysis BLOB,"+
                "MoodMeter INTEGER," +
                "FOREIGN KEY(UserID) REFERENCES Users(UserID)) ;";
        String createResourcesTable = "CREATE TABLE IF NOT EXISTS Resources(" +
                "ResourceID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "Title TEXT NOT NULL," +
                "Summary TEXT NOT NULL," +
                "adviceInfo TEXT NOT NULL," +
                "Image TEXT NOT NULL," +
                "ScenarioInfo TEXT NOT NULL," +
                "url TEXT NOT NULL," +
                "recommendedSex TEXT NOT NULL," +
                "resourceSentiment TEXT NOT NULL);";

        String createTopicsTable = "CREATE TABLE IF NOT EXISTS Topics(" +
                "TopicID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "Title TEXT NOT NULL UNIQUE);";
        String createBridgeTable = "CREATE TABLE IF NOT EXISTS Bridge(" +
                "ResourceID INTEGER REFERENCES Resources(ResourceID)," +
                "TopicID INTEGER REFERENCES Topics(TopicID)," +
                "PRIMARY KEY(ResourceID,TopicID));";

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys=ON");
            statement.execute(createJournalTable);
            statement.execute(createUserTable);
            statement.execute(createPreferencesTable);
            statement.execute(createResourcesTable);
            statement.execute(createTopicsTable);
            statement.execute(createBridgeTable);
            logger.info("Database initialized successfully");
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Database creation failed", e);
            throw e;
        }
    }

    // Connects to the database
    public Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(this.connectionString);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }

    // Helper function for update, deletion, insertion etc to help prevent SQL injection attacks
    public void executeUpdate(String sql, Object... args) throws SQLException {
        try (Connection connection = getConnection();
             java.sql.PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) {
                statement.setObject(i + 1, args[i]);
            }
            statement.executeUpdate();
            System.out.println("Database updated successfully" + sql);
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Database update failed" + sql, e);
            throw e;
        }
    }


    // Connects to the database and constructs a User object based on their username
    public User getUser(String username) throws SQLException {
        String query = "SELECT u.UserID, u.UserName, u.Hash, u.SaltHash, u.Sex, u.RelationshipStatus , u.GenderIdentity ," +
                "p.GeneralTerms, p.JournalProcessing, p.JournalDeletion, p.HighContrastColour, p.TopicRanking " +
                "FROM Users u " +
                "LEFT JOIN Preferences p ON u.UserID = p.UserID " +
                "WHERE u.UserName = ?";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, username);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    int userID = resultSet.getInt("UserID");
                    String userName = resultSet.getString("UserName");
                    String hash = resultSet.getString("Hash");
                    String saltHash = resultSet.getString("SaltHash");
                    String sex= resultSet.getString("Sex");
                    byte[] relationshipStatus = resultSet.getBytes("RelationshipStatus");
                    byte[] genderIdentity = resultSet.getBytes("GenderIdentity");
                    boolean generalTerms = resultSet.getBoolean("GeneralTerms");
                    boolean journalProcessing = resultSet.getBoolean("JournalProcessing");
                    boolean journalDeletion = resultSet.getBoolean("JournalDeletion");
                    boolean highContrastColour = resultSet.getBoolean("HighContrastColour");
                    byte[] topicRanking = resultSet.getBytes("TopicRanking");
                    Preferences preferences= new Preferences(generalTerms, journalProcessing, journalDeletion,  highContrastColour, topicRanking);
                    return new User(userID, userName, hash, saltHash, sex, preferences, relationshipStatus, genderIdentity);
                } else{
                    return null;
                }
            }

        }

    }

    // Connects to the database and returns a Preferences Object corresponding to the userID
    public Preferences getPreferences(Integer userID) throws SQLException {
        String query = "SELECT UserID, GeneralTerms, JournalProcessing, JournalDeletion, HighContrastColour, TopicRanking FROM Preferences WHERE UserID= ?;";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, userID);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    boolean generalTermsRaw = resultSet.getBoolean("GeneralTerms");
                    boolean journalProcessingRaw = resultSet.getBoolean("JournalProcessing");
                    boolean journalDeletionRaw = resultSet.getBoolean("JournalDeletion");
                    boolean highContrastColourRaw = resultSet.getBoolean("HighContrastColour");
                    byte[] topicRankingRaw = resultSet.getBytes("TopicRanking");
                    return new Preferences(userID, generalTermsRaw, journalProcessingRaw, journalDeletionRaw,  highContrastColourRaw, topicRankingRaw);

                } else {
                    return null;
                }
            }
        }
    }

    // Connects to the database and gets a Journal Entry corresponding to the journalID
    public JournalEntry getJournalEntry(int journalID) throws SQLException {
        String query = "SELECT * FROM JournalEntries WHERE JournalID= ?;";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, journalID);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new JournalEntry(
                            resultSet.getInt("JournalID"),
                            resultSet.getInt("UserID"),
                            resultSet.getString("Date"),
                            resultSet.getBytes("Content"),
                            resultSet.getBytes("Topics"),
                            resultSet.getBytes("Analysis"),
                            resultSet.getInt("MoodMeter")
                    );
                } else {
                    return null;
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }


    // Connects to the database and returns a Journal Entry Object for a userId and date
    public JournalEntry getJournalEntryForDate(String query, int userID, String date) throws SQLException {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, userID);
            statement.setString(2, date);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new JournalEntry(
                            resultSet.getInt("JournalID"),
                            resultSet.getInt("UserID"),
                            resultSet.getString("Date"),
                            resultSet.getBytes("Content"),
                            resultSet.getBytes("Topics"),
                            resultSet.getBytes("Analysis"),
                            resultSet.getInt("MoodMeter")
                    );
                } else {
                    return null;
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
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
                            resultSet.getBytes("Topics"),
                            resultSet.getBytes("Analysis"),
                            resultSet.getInt("MoodMeter")
                    ));
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        return entries;
    }

    // Connects to the database and removes a single journalEntry based on userID and date
    public void removeJournalEntry(int userID, String date) throws SQLException {
        String query = "DELETE FROM JournalEntries WHERE UserID = ? AND Date = ?;";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, userID);
            statement.setString(2, date);
            statement.execute();
        }
    }

    // Fetches all resources based on a Topic name
    public List<Resource> getResourcesForTopic(String topicName) throws SQLException {
        String query = "SELECT r.ResourceID, r.Title, r.Summary, r.adviceInfo, r.Image, r.ScenarioInfo, r.url, r.recommendedSex, r.resourceSentiment " +
                "FROM Resources r " +
                "JOIN Bridge b ON b.ResourceID = r.ResourceID " +
                "JOIN Topics t ON t.TopicID = b.TopicID " +
                "WHERE t.Title = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, topicName);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<Resource> resources = new ArrayList<>();
                while (resultSet.next()) {
                    resources.add(new Resource(
                            resultSet.getInt("ResourceID"),
                            resultSet.getString("Title"),
                            resultSet.getString("Summary"),
                            resultSet.getString("adviceInfo"),
                            resultSet.getString("Image"),
                            resultSet.getString("ScenarioInfo"),
                            resultSet.getString("url"),
                            resultSet.getString("recommendedSex"),
                            resultSet.getString("resourceSentiment")
                    ));
                }
                return resources;
            }
        }
    }

    // adds a resource to the database and links to a given list of topics given in the first parameter, creating the bridge entries as necessary. TOPICS HAVE TO EXIST FIRST
    public void addResource(List<String> topicNames, String title, String summary,
                            String adviceInfo, String image, String scenarioInfo, String url, String recommendedSex, String resourceSentiment) throws SQLException {

        String insertResource = "INSERT INTO Resources (Title, Summary, adviceInfo, Image, ScenarioInfo, url, recommendedSex, resourceSentiment) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String getTopicID = "SELECT TopicID FROM Topics WHERE Title = ?";
        String insertBridge = "INSERT INTO Bridge (ResourceID, TopicID) VALUES (?, ?)";

        try (Connection connection = getConnection()) {
            connection.setAutoCommit(false);
            try {
                // Step 1: Insert the resource
                int resourceID;
                try (PreparedStatement stmt = connection.prepareStatement(insertResource, Statement.RETURN_GENERATED_KEYS)) {
                    stmt.setString(1, title);
                    stmt.setString(2, summary);
                    stmt.setString(3, adviceInfo);
                    stmt.setString(4, image);
                    stmt.setString(5, scenarioInfo);
                    stmt.setString(6, url);
                    stmt.setString(7, recommendedSex);
                    stmt.setString(8, resourceSentiment);
                    stmt.executeUpdate();
                    ResultSet keys = stmt.getGeneratedKeys();
                    keys.next();
                    resourceID = keys.getInt(1);
                }

                // Step 2 & 3: For each topic, look up its ID and insert into Bridge
                for (String topicName : topicNames) {
                    int topicID;
                    try (PreparedStatement stmt = connection.prepareStatement(getTopicID)) {
                        stmt.setString(1, topicName);
                        ResultSet rs = stmt.executeQuery();
                        if (!rs.next()) throw new SQLException("Topic not found: " + topicName);
                        topicID = rs.getInt("TopicID");
                    }
                    try (PreparedStatement stmt = connection.prepareStatement(insertBridge)) {
                        stmt.setInt(1, resourceID);
                        stmt.setInt(2, topicID);
                        stmt.executeUpdate();
                    }
                }

                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    // adds a topic to the database
    public void addTopic(String topicName) throws SQLException {
        String insertTopic = "INSERT OR IGNORE INTO Topics (Title) VALUES (?)";
        executeUpdate(insertTopic, topicName);
    }

    // gets a topic object based on a topic name
    public Topic getTopic(String topicName) throws SQLException {
        String query = "SELECT TopicID, Title FROM Topics WHERE Title = ?";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, topicName);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new Topic(
                            resultSet.getInt("TopicID"),
                            resultSet.getString("Title")
                    );
                } else {
                    return null;
                }
            }
        }
    }

    // gets all topics
    public List<Topic> getAllTopics() throws SQLException {
        String query = "SELECT TopicID, Title FROM Topics";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            try (ResultSet resultSet = statement.executeQuery()) {
                List<Topic> topics = new ArrayList<>();
                while (resultSet.next()) {
                    topics.add(new Topic(
                            resultSet.getInt("TopicID"),
                            resultSet.getString("Title")
                    ));
                }
                return topics;
            }
        }
    }

    // Deletes Resources, Topics and Bridge data for cleaning
    public void clearDatabase() throws SQLException {
        // Order matters due to foreign key constraints - delete bridge first
        executeUpdate("DELETE FROM Bridge");
        executeUpdate("DELETE FROM Resources");
        executeUpdate("DELETE FROM Topics");
        // Reset autoincrement counters
        executeUpdate("DELETE FROM sqlite_sequence WHERE name='Resources'");
        executeUpdate("DELETE FROM sqlite_sequence WHERE name='Topics'");
    }//This is needed to populate the line chart
    public Map<String, Integer> getMoodPairs(int userID, String query) throws SQLException {
        Map<String, Integer> moodByDate = new LinkedHashMap<>();

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, userID);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    moodByDate.put(resultSet.getString("Date"), resultSet.getInt("MoodMeter"));
                }
            }
        }
        return moodByDate;
    }
}


