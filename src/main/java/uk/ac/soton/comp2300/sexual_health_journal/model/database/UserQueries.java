package uk.ac.soton.comp2300.sexual_health_journal.model.database;

import uk.ac.soton.comp2300.sexual_health_journal.model.data.Preferences;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.User;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.Encryption;
import java.io.File;
import javax.crypto.SecretKey;
import java.security.NoSuchAlgorithmException;
import java.sql.*;

public class UserQueries {

    private Database database;

    public UserQueries(Database database) {
        this.database = database;
    }

    // Registers a new user into the database, ensuring each user has a unique username.
    public void registerUser(String username, String password, String sex, Preferences prefs) throws Exception {

        if (database.getUser(username) != null) {
            throw new Exception("Username already in use");
        }
        if (password.length() < 8) {
            throw new Exception("Password too short");
        }

        String newSalt=Encryption.generateSalt();
        String newHash=Encryption.hashPassword(password, newSalt);
        Connection connection = database.getConnection();

        try  { // Adding to users and preferences within 1 connection instead of 2
            connection.setAutoCommit(false);
            String insertSQL="INSERT INTO Users (UserName, Hash, SaltHash, Sex) VALUES (?, ?, ?, ?)";
            try (PreparedStatement preparedStatement = connection.prepareStatement(insertSQL)) {
                preparedStatement.setString(1, username);
                preparedStatement.setString(2, newHash);
                preparedStatement.setString(3, newSalt);
                preparedStatement.setString(4, sex);
                preparedStatement.executeUpdate();
            }
            // Creates a faux userID to add to preference table
            int newUserID=-1;
            try (Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery("SELECT last_insert_rowid()")) {
                // Get userID of most recently added user

                newUserID = resultSet.getInt(1);
            }
            // Raises an error if the user can't be found
            if (newUserID == -1) throw new SQLException("Failed to create user ID.");


            String insertPrefSql = "INSERT INTO Preferences (UserID, GeneralTerms, JournalProcessing, JournalDeletion, HighContrastColour) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement prefStmt = connection.prepareStatement(insertPrefSql)) {
                prefStmt.setInt(1, newUserID);
                prefStmt.setBoolean(2, prefs.isGeneralTerms());
                prefStmt.setBoolean(3, prefs.isJournalProcessing());
                prefStmt.setBoolean(4, prefs.isJournalDeletion());
                prefStmt.setBoolean(5, false);
                prefStmt.executeUpdate();
            }
            connection.commit();
        } catch (SQLException ex) {
            connection.rollback();
            throw ex;
        } finally {
            connection.setAutoCommit(true);
            connection.close();
        }
    }

    // Method to verify if a username and password pair is correct, if correct it returns the encryption key for the user.
    // If not it returns 2 different exceptions, one for invalid password and another for Username being unknown.
    public SecretKey verifyLogin(String username, String password) throws Exception {

        User user = database.getUser(username);
        if (user == null) {
            throw new Exception("User not found");
        }

        String query_hash = Encryption.hashPassword(password, user.getSaltHash());
        String db_hash = user.getHash();

        if (db_hash.equals(query_hash)) {
            return Encryption.generateKey(password, user.getSaltHash());
        }
        throw new Exception("Invalid password");
    }
}


