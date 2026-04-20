package uk.ac.soton.comp2300.sexual_health_journal.model.database;

import uk.ac.soton.comp2300.sexual_health_journal.model.data.Preferences;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.User;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.Encryption;
import uk.ac.soton.comp2300.sexual_health_journal.view.UIView;

import java.io.File;
import javax.crypto.SecretKey;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.util.Base64;

public class UserQueries {

    private Database database;

    public UserQueries(Database database) {
        this.database = database;
    }

    // Registers a new user into the database, ensuring each user has a unique username.
    public void registerUser(String username, String password, String sex, String relationshipStatus, String genderIdentity, Preferences prefs) throws Exception {

        if (database.getUser(username) != null) {
            throw new Exception("Username already in use");
        }
        if (password.length() < 8) {
            throw new Exception("Password too short");
        }

        String newSalt = Encryption.generateSalt();
        String newHash = Encryption.hashPassword(password, newSalt);
        Connection connection = database.getConnection();

        try {
            connection.setAutoCommit(false);
            // Insert user without encrypted fields initially
            String insertSQL = "INSERT INTO Users (UserName, Hash, SaltHash, Sex) VALUES (?, ?, ?, ?)";

            try (PreparedStatement preparedStatement = connection.prepareStatement(insertSQL)) {
                preparedStatement.setString(1, username);
                preparedStatement.setString(2, newHash);
                preparedStatement.setString(3, newSalt);
                preparedStatement.setString(4, sex);
                preparedStatement.executeUpdate();
            }

            int newUserID = -1;
            try (Statement statement = connection.createStatement();
                 ResultSet resultSet = statement.executeQuery("SELECT last_insert_rowid()")) {

                if (resultSet.next()) {
                    newUserID = resultSet.getInt(1);
                }
            }

            if (newUserID == -1) throw new SQLException("Failed to create user ID.");

            SecretKey userKey = Encryption.generateKey(password, newSalt);
            byte[] encryptedRelStatus = null;
            if (relationshipStatus != null) {
                encryptedRelStatus = Encryption.encrypt(userKey, relationshipStatus);
            } else {
                encryptedRelStatus = null;
            }
            byte[] encryptedGenderId = null;
            if (genderIdentity != null) {
                encryptedGenderId = Encryption.encrypt(userKey, genderIdentity);
            } else {
                encryptedGenderId = null;
            }

            String updateSQL = "UPDATE Users SET RelationshipStatus = ?, GenderIdentity = ? WHERE UserID = ?";
            try (PreparedStatement updateStmt = connection.prepareStatement(updateSQL)) {
                if (encryptedRelStatus != null) {
                    updateStmt.setBytes(1, encryptedRelStatus);
                } else {
                    updateStmt.setNull(1, Types.BLOB);
                }

                if (encryptedGenderId != null) {
                    updateStmt.setBytes(2, encryptedGenderId);
                } else {
                    updateStmt.setNull(2, Types.BLOB);
                }
                updateStmt.setInt(3, newUserID);
                updateStmt.executeUpdate();
            }

            String insertPrefSql = "INSERT INTO Preferences (UserID, GeneralTerms, JournalProcessing, JournalDeletion, HighContrastColour, TopicRanking) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement prefStmt = connection.prepareStatement(insertPrefSql)) {
                prefStmt.setInt(1, newUserID);
                prefStmt.setBoolean(2, prefs.isGeneralTerms());
                prefStmt.setBoolean(3, prefs.isJournalProcessing());
                prefStmt.setBoolean(4, prefs.isJournalDeletion());
                prefStmt.setBoolean(5, prefs.isHighContrastColour());
                prefStmt.setNull(6, Types.BLOB);
                prefStmt.executeUpdate();
            }

            connection.commit();

        } catch (Exception ex) {
            connection.rollback();
            throw ex;
        } finally {
            connection.setAutoCommit(true);
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        }
    }

    // Method to verify if a username and password pair is correct, if correct it returns the encryption key for the user.
    // If not it returns 2 different exceptions, one for invalid password and another for Username being unknown.
    public SecretKey verifyLogin(String username, String password) throws Exception {

        User user = database.getUser(username);
        if (user == null) {
            throw new Exception("Incorrect username or password");
        }

        String query_hash = Encryption.hashPassword(password, user.getSaltHash());
        String db_hash = user.getHash();

        if (db_hash.equals(query_hash)) {
            return Encryption.generateKey(password, user.getSaltHash());
        }
        throw new Exception("Incorrect username or password ");
    }
}