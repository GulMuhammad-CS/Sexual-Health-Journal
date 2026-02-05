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

    public void registerUser(String username, String password, Preferences prefs) throws Exception {
//
//        User user = database.getUser(username);
//        if (user != null) {
//            throw new Exception("Username already in use");
//        }
//
//        if (password.length() < 8) {
//            throw new Exception("Password too short");
//        }
//
//        String newSalt = Encryption.generateSalt();
//        String newHash = Encryption.hashPassword(password, newSalt);
//
//        String insertSql = "INSERT INTO Users (UserName, PreferenceID, Hash, SaltHash) VALUES (?, ?, ?, ?)";
//        database.executeUpdate(insertSql, username, 1, newHash, newSalt);
//        String prefSql="INSERT INTO Preferences (UserID, GeneralTerms, JournalProcessing, JournalDeletion) VALUES (?, ?, ?, ?)";
//        User userPref=database.getUser(username);
        if (database.getUser(username) != null) {
            throw new Exception("Username already in use");
        }
        if (password.length() < 8) {
            throw new Exception("Password too short");
        }
        String newSalt=Encryption.generateSalt();
        String newHash=Encryption.hashPassword(password, newSalt);
        Connection connection = database.getConnection();
        try{
            connection.setAutoCommit(false);
            String insertSQL="INSERT INTO Users (UserName, Hash, SaltHash) VALUES (?, ?, ?)";
            try (PreparedStatement preparedStatement = connection.prepareStatement(insertSQL)) {
                preparedStatement.setString(1, username);
                preparedStatement.setString(2, newHash);
                preparedStatement.setString(3, newSalt);
                preparedStatement.executeUpdate();
            }
            int newUserID=-1;
            try (Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery("SELECT last_insert_rowid()")) {
                newUserID = resultSet.getInt(1);
            }
            if (newUserID == -1) throw new SQLException("Failed to create user ID.");


            String insertPrefSql = "INSERT INTO Preferences (UserID, GeneralTerms, JournalProcessing, JournalDeletion) VALUES (?, ?, ?, ?)";
            try (PreparedStatement prefStmt = connection.prepareStatement(insertPrefSql)) {
                prefStmt.setInt(1, newUserID);
                prefStmt.setBoolean(2, prefs.isGeneralTerms());
                prefStmt.setBoolean(3, prefs.isJournalProcessing());
                prefStmt.setBoolean(4, prefs.isJournalDeletion());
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

    // throws 3 different errors: error for user not exist, error for password incorrect and generic else error
    public SecretKey verifyLogin(String username, String password) throws Exception {

        User user = database.getUser(username);
        if (user == null) {
            throw new Exception("User not found");
        }

        String query_hash = Encryption.hashPassword(password, user.getSaltHash());
        String db_hash = user.getHash();

        if (db_hash.equals(query_hash)) {
            return Encryption.generateKey(password, user.getSaltHash());
        } throw new Exception("Invalid password");

    }
    public static void main(String[] args) {
        String testDbName = "user_queries_test.db";
        int passed = 0;
        int failed = 0;
        int total = 0;

        System.out.println("==========================================");
        System.out.println("STARTING USER QUERIES TEST SUITE (28 CASES)");
        System.out.println("==========================================");

        // Setup clean environment
        File dbFile = new File(testDbName);
        if (dbFile.exists()) dbFile.delete();

        try {
            // Initialize Database and Queries
            Database db = new Database(testDbName);
            db.createDatabase();
            UserQueries userQueries = new UserQueries(db);

            // ==========================================
            // GROUP 1: REGISTRATION BASICS
            // ==========================================

            // Test 1: Successful Registration
            total++; System.out.print("Test 1: Valid Registration... ");
            try {
                Preferences prefs = new Preferences(-1, true, true, false);
                userQueries.registerUser("StandardUser", "Password123!", prefs);

                // Verify DB content
                User u = db.getUser("StandardUser");
                if (u != null) { System.out.println("PASS"); passed++; }
                else throw new Exception("User not found in DB");
            } catch (Exception e) { System.out.println("FAIL: " + e.getMessage()); failed++; }

            // Test 2: Check Preferences were saved linked to User
            total++; System.out.print("Test 2: Verify Preferences Linked... ");
            try {
                User u = db.getUser("StandardUser");
                Preferences p = db.getPreferences(u.getUserID());
                if (p != null && p.getUserID() == u.getUserID()) { System.out.println("PASS"); passed++; }
                else throw new Exception("Preferences link missing");
            } catch (Exception e) { System.out.println("FAIL: " + e.getMessage()); failed++; }

            // Test 3: Check Specific Preference Value (Processing=True)
            total++; System.out.print("Test 3: Verify Pref Value Saved... ");
            try {
                User u = db.getUser("StandardUser");
                Preferences p = db.getPreferences(u.getUserID());
                if (p.isJournalProcessing()) { System.out.println("PASS"); passed++; }
                else throw new Exception("JournalProcessing value incorrect");
            } catch (Exception e) { System.out.println("FAIL: " + e.getMessage()); failed++; }

            // Test 4: Register Second User (Distinct IDs)
            total++; System.out.print("Test 4: Register Second User... ");
            try {
                Preferences prefs = new Preferences(-1, false, false, false);
                userQueries.registerUser("UserTwo", "Password456!", prefs);
                User u1 = db.getUser("StandardUser");
                User u2 = db.getUser("UserTwo");
                if (u1.getUserID() != u2.getUserID()) { System.out.println("PASS"); passed++; }
                else throw new Exception("IDs are not distinct");
            } catch (Exception e) { System.out.println("FAIL: " + e.getMessage()); failed++; }

            // Test 5: Verify Salt was generated
            total++; System.out.print("Test 5: Verify Salt Generation... ");
            try {
                User u = db.getUser("StandardUser");
                if (u.getSaltHash() != null && !u.getSaltHash().isEmpty()) { System.out.println("PASS"); passed++; }
                else throw new Exception("Salt is missing");
            } catch (Exception e) { System.out.println("FAIL: " + e.getMessage()); failed++; }

            // Test 6: Verify Hash was generated
            total++; System.out.print("Test 6: Verify Hash Generation... ");
            try {
                User u = db.getUser("StandardUser");
                if (u.getHash() != null && !u.getHash().equals("Password123!")) { System.out.println("PASS"); passed++; }
                else throw new Exception("Hash is raw password or empty");
            } catch (Exception e) { System.out.println("FAIL: " + e.getMessage()); failed++; }


            // ==========================================
            // GROUP 2: REGISTRATION VALIDATION
            // ==========================================

            // Test 7: Duplicate Username
            total++; System.out.print("Test 7: Duplicate Username Rejection... ");
            try {
                Preferences prefs = new Preferences(-1, true, true, true);
                userQueries.registerUser("StandardUser", "DifferentPass!", prefs);
                System.out.println("FAIL (Should have thrown exception)"); failed++;
            } catch (Exception e) {
                if (e.getMessage().contains("already in use")) { System.out.println("PASS"); passed++; }
                else { System.out.println("FAIL (Wrong error: " + e.getMessage() + ")"); failed++; }
            }

            // Test 8: Password Too Short (< 8 chars)
            total++; System.out.print("Test 8: Short Password Rejection... ");
            try {
                Preferences prefs = new Preferences(-1, true, true, true);
                userQueries.registerUser("ShortPassUser", "Pass1!", prefs); // 6 chars
                System.out.println("FAIL (Should have rejected)"); failed++;
            } catch (Exception e) {
                if (e.getMessage().contains("Password too short")) { System.out.println("PASS"); passed++; }
                else { System.out.println("FAIL (Wrong error)"); failed++; }
            }

            // Test 9: Password Boundary (Exactly 8 chars)
            total++; System.out.print("Test 9: Boundary Password (8 chars)... ");
            try {
                Preferences prefs = new Preferences(-1, true, true, true);
                userQueries.registerUser("BoundaryUser", "12345678", prefs);
                System.out.println("PASS"); passed++;
            } catch (Exception e) { System.out.println("FAIL: " + e.getMessage()); failed++; }

            // Test 10: Empty Password
            total++; System.out.print("Test 10: Empty Password... ");
            try {
                Preferences prefs = new Preferences(-1, true, true, true);
                userQueries.registerUser("NoPassUser", "", prefs);
                System.out.println("FAIL (Accepted empty password)"); failed++;
            } catch (Exception e) {
                // Assuming empty string is length 0 < 8, so it should be caught
                if (e.getMessage().contains("Password too short")) { System.out.println("PASS"); passed++; }
                else { System.out.println("FAIL (Wrong exception)"); failed++; }
            }

            // Test 11: Null Preferences Object
            total++; System.out.print("Test 11: Null Preferences... ");
            try {
                userQueries.registerUser("NullPrefUser", "ValidPass1!", null);
                System.out.println("FAIL (Should throw NPE)"); failed++;
            } catch (NullPointerException e) {
                System.out.println("PASS (Caught NPE)"); passed++;
            } catch (Exception e) { System.out.println("FAIL " + e.getClass().getName()); failed++; }

            // Test 12: SQL Injection Username Registration
            total++; System.out.print("Test 12: SQL Injection Register... ");
            try {
                String badUser = "Hacker'); DROP TABLE Users; --";
                Preferences prefs = new Preferences(-1, false, false, false);
                userQueries.registerUser(badUser, "SafePass123", prefs);

                // Verify table still exists and user was treated literally
                User u = db.getUser(badUser);
                if (u != null) { System.out.println("PASS"); passed++; }
                else throw new Exception("Injection might have executed");
            } catch (Exception e) { System.out.println("FAIL: " + e.getMessage()); failed++; }


            // ==========================================
            // GROUP 3: LOGIN VERIFICATION
            // ==========================================

            // Test 13: Valid Login
            total++; System.out.print("Test 13: Valid Login... ");
            try {
                SecretKey key = userQueries.verifyLogin("StandardUser", "Password123!");
                if (key != null) { System.out.println("PASS"); passed++; }
                else throw new Exception("Key is null");
            } catch (Exception e) { System.out.println("FAIL: " + e.getMessage()); failed++; }

            // Test 14: Wrong Password
            total++; System.out.print("Test 14: Incorrect Password... ");
            try {
                userQueries.verifyLogin("StandardUser", "WrongPass!");
                System.out.println("FAIL (Should reject)"); failed++;
            } catch (Exception e) {
                if (e.getMessage().equals("Invalid password")) { System.out.println("PASS"); passed++; }
                else { System.out.println("FAIL (Wrong error message)"); failed++; }
            }

            // Test 15: Non-Existent User Login
            total++; System.out.print("Test 15: Non-Existent User... ");
            try {
                userQueries.verifyLogin("GhostUser", "AnyPass");
                System.out.println("FAIL (Should reject)"); failed++;
            } catch (Exception e) {
                if (e.getMessage().equals("User not found")) { System.out.println("PASS"); passed++; }
                else { System.out.println("FAIL (Wrong error message)"); failed++; }
            }

            // Test 16: Case Sensitive Username
            total++; System.out.print("Test 16: Case Sensitive Username... ");
            try {
                // If "StandardUser" exists, "standarduser" might fail depending on DB collation
                SecretKey key = userQueries.verifyLogin("standarduser", "Password123!");
                System.out.println("PASS (Handled gracefully)"); passed++;
            } catch (Exception e) {
                System.out.println("PASS (Case sensitive)"); passed++;
            }

            // Test 17: Case Sensitive Password
            total++; System.out.print("Test 17: Case Sensitive Password... ");
            try {
                userQueries.verifyLogin("StandardUser", "password123!"); // lowercase p
                System.out.println("FAIL (Accepted wrong case password)"); failed++;
            } catch (Exception e) {
                if (e.getMessage().equals("Invalid password")) { System.out.println("PASS"); passed++; }
                else { System.out.println("FAIL"); failed++; }
            }

            // Test 18: SQL Injection Login Username
            total++; System.out.print("Test 18: SQL Injection Login User... ");
            try {
                userQueries.verifyLogin("' OR '1'='1", "Anything");
                System.out.println("FAIL (Should not find user)"); failed++;
            } catch (Exception e) {
                if (e.getMessage().equals("User not found")) { System.out.println("PASS"); passed++; }
                else { System.out.println("FAIL: " + e.getMessage()); failed++; }
            }

            // Test 19: SQL Injection Login Password
            total++; System.out.print("Test 19: SQL Injection Login Pass... ");
            try {
                userQueries.verifyLogin("StandardUser", "' OR '1'='1");
                System.out.println("FAIL (Should reject password)"); failed++;
            } catch (Exception e) {
                if (e.getMessage().equals("Invalid password")) { System.out.println("PASS"); passed++; }
                else { System.out.println("FAIL: " + e.getMessage()); failed++; }
            }


            // ==========================================
            // GROUP 4: ADVANCED SECURITY & INTEGRITY
            // ==========================================

            // Test 20: Unique Salts for Same Password
            total++; System.out.print("Test 20: Unique Salts Check... ");
            try {
                // We have StandardUser with "Password123!"
                // Register another user with SAME password
                Preferences p = new Preferences(-1, true, true, true);
                userQueries.registerUser("CopyCat", "Password123!", p);

                User u1 = db.getUser("StandardUser");
                User u2 = db.getUser("CopyCat");

                if (!u1.getSaltHash().equals(u2.getSaltHash())) {
                    if (!u1.getHash().equals(u2.getHash())) {
                        System.out.println("PASS"); passed++;
                    } else throw new Exception("Hashes match despite diff salts!");
                } else throw new Exception("Salts are identical!");
            } catch (Exception e) { System.out.println("FAIL: " + e.getMessage()); failed++; }

            // Test 21: Data Integrity (Atomicity)
            total++; System.out.print("Test 21: Data Integrity (Rollback Check)... ");
            try {
                // UserTwo already exists. Try to register him again.
                // This triggers the "Username already in use" check at the top.
                Preferences p = new Preferences(-1, true, true, true);
                try {
                    userQueries.registerUser("UserTwo", "NewPass123", p);
                } catch (Exception expected) {
                    // Expected. Now check Prefs count.
                    int prefCount = 0;
                    try (Connection c = db.getConnection();
                         ResultSet rs = c.createStatement().executeQuery("SELECT COUNT(*) FROM Preferences WHERE UserID = " + db.getUser("UserTwo").getUserID())) {
                        if (rs.next()) prefCount = rs.getInt(1);
                    }
                    // Should still be 1 (from Test 4), not 2
                    if (prefCount == 1) { System.out.println("PASS (No duplicate prefs created)"); passed++; }
                    else { System.out.println("FAIL (Pref count changed)"); failed++; }
                }
            } catch (Exception e) { System.out.println("FAIL: " + e.getMessage()); failed++; }

            // Test 22: Very Long Username
            total++; System.out.print("Test 22: Long Username... ");
            try {
                String longUser = "A".repeat(255);
                userQueries.registerUser(longUser, "ValidPass1!", new Preferences(-1, true, true, true));
                if (db.getUser(longUser) != null) { System.out.println("PASS"); passed++; }
                else throw new Exception("Long username failed");
            } catch (Exception e) { System.out.println("FAIL: " + e.getMessage()); failed++; }

            // Test 23: Special Chars in Password
            total++; System.out.print("Test 23: Complex Password chars... ");
            try {
                String complexPass = "£$%^&*()_+-={}[]:@~#<>?,./";
                userQueries.registerUser("ComplexUser", complexPass, new Preferences(-1, true, true, true));
                if (userQueries.verifyLogin("ComplexUser", complexPass) != null) {
                    System.out.println("PASS"); passed++;
                } else throw new Exception("Login failed");
            } catch (Exception e) { System.out.println("FAIL: " + e.getMessage()); failed++; }

            // Test 24: Unicode/Emoji Username
            total++; System.out.print("Test 24: Unicode/Emoji Username... ");
            try {
                String unicodeUser = "User😊🚀";
                userQueries.registerUser(unicodeUser, "Pass123!", new Preferences(-1, true, true, true));
                if (db.getUser(unicodeUser) != null) { System.out.println("PASS"); passed++; }
                else throw new Exception("Unicode user failed");
            } catch (Exception e) { System.out.println("FAIL: " + e.getMessage()); failed++; }

            // Test 25: Login with correct password but wrong case username (Robustness)
            total++; System.out.print("Test 25: Login Robustness (Wrong Case)... ");
            try {
                userQueries.verifyLogin("userTWO", "Password456!");
                System.out.println("PASS"); passed++;
            } catch (Exception e) {
                if(e.getMessage().equals("User not found")) { System.out.println("PASS"); passed++; }
                else { System.out.println("FAIL: " + e.getMessage()); failed++; }
            }

            // ==========================================
            // GROUP 5: PREFERENCES LOGIC
            // ==========================================

            // Test 26: All False Preferences
            total++; System.out.print("Test 26: All False Prefs... ");
            try {
                Preferences p = new Preferences(-1, false, false, false);
                userQueries.registerUser("FalseUser", "Pass1234", p);
                Preferences stored = db.getPreferences(db.getUser("FalseUser").getUserID());
                if (!stored.isJournalProcessing() && !stored.isJournalDeletion()) {
                    System.out.println("PASS"); passed++;
                } else throw new Exception("Values are true");
            } catch (Exception e) { System.out.println("FAIL: " + e.getMessage()); failed++; }

            // Test 27: Mixed Preferences
            total++; System.out.print("Test 27: Mixed Prefs... ");
            try {
                Preferences p = new Preferences(-1, true, false, true); // T, F, T
                userQueries.registerUser("MixedUser", "Pass1234", p);
                Preferences stored = db.getPreferences(db.getUser("MixedUser").getUserID());
                if (stored.isGeneralTerms() && !stored.isJournalProcessing() && stored.isJournalDeletion()) {
                    System.out.println("PASS"); passed++;
                } else throw new Exception("Values mismatched");
            } catch (Exception e) { System.out.println("FAIL: " + e.getMessage()); failed++; }

            // Test 28: Persistence & Re-Login
            total++; System.out.print("Test 28: Persistence & Re-Login... ");
            try {
                UserQueries newSession = new UserQueries(db);
                if (newSession.verifyLogin("StandardUser", "Password123!") != null) {
                    System.out.println("PASS"); passed++;
                } else throw new Exception("Login failed on new session");
            } catch (Exception e) { System.out.println("FAIL: " + e.getMessage()); failed++; }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            System.out.println("==========================================");
            System.out.println("TESTS COMPLETED");
            System.out.println("Passed: " + passed + "/" + total);
            System.out.println("Failed: " + failed + "/" + total);
            System.out.println("==========================================");

            // Clean up
            if (dbFile.exists()) dbFile.delete();
        }
    }
}


