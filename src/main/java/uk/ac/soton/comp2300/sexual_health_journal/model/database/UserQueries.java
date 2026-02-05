package uk.ac.soton.comp2300.sexual_health_journal.model.database;

import uk.ac.soton.comp2300.sexual_health_journal.model.data.Preferences;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.User;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.Encryption;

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


    // AI Generated Tests
//    public static void main(String[] args) {
//        int passed = 0;
//        int failed = 0;
//
//        Database db = null;
//        UserQueries userQueries = null;
//
//        try {
//            // Setup: Create database instance and UserQueries
//            System.out.println("=".repeat(60));
//            System.out.println("SETUP: Initializing database");
//            System.out.println("=".repeat(60));
//
//            db = new Database(Database.name);
//            db.createDatabase();
//            userQueries = new UserQueries(db);
//
//            // Clean up any leftover test data
//            cleanupTestUsers(db);
//
//            // ============================================================
//            // REGISTER USER TESTS
//            // ============================================================
//            System.out.println("\n" + "=".repeat(60));
//            System.out.println("REGISTER USER TESTS");
//            System.out.println("=".repeat(60));
//
//            // Test 1: Successful registration
//            System.out.println("\n--- Test 1: Successful registration ---");
//            try {
//                userQueries.registerUser("newUser1", "validPassword123");
//                User user = db.getUser("newUser1");
//                if (user != null && user.getUserName().equals("newUser1")) {
//                    System.out.println("PASS: User registered successfully");
//                    passed++;
//                } else {
//                    System.out.println("FAIL: User not found in database after registration");
//                    failed++;
//                }
//            } catch (Exception e) {
//                System.out.println("FAIL: Unexpected exception - " + e.getMessage());
//                failed++;
//            }
//
//            // Test 2: Registration stores correct hash (can login after)
//            System.out.println("\n--- Test 2: Registered user can login ---");
//            try {
//                userQueries.registerUser("newUser2", "mySecurePassword");
//                SecretKey key = userQueries.verifyLogin("newUser2", "mySecurePassword");
//                if (key != null) {
//                    System.out.println("PASS: Registered user can login with correct password");
//                    passed++;
//                } else {
//                    System.out.println("FAIL: Login returned null key");
//                    failed++;
//                }
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // Test 3: Duplicate username
//            System.out.println("\n--- Test 3: Duplicate username rejected ---");
//            try {
//                userQueries.registerUser("duplicateUser", "password123");
//                userQueries.registerUser("duplicateUser", "differentPassword123");
//                System.out.println("FAIL: Should have thrown exception for duplicate username");
//                failed++;
//            } catch (Exception e) {
//                if (e.getMessage().equals("Username already in use")) {
//                    System.out.println("PASS: Correctly rejected duplicate username");
//                    passed++;
//                } else {
//                    System.out.println("FAIL: Wrong exception - " + e.getMessage());
//                    failed++;
//                }
//            }
//
//            // Test 4: Password too short (7 characters)
//            System.out.println("\n--- Test 4: Password too short (7 chars) ---");
//            try {
//                userQueries.registerUser("shortPwdUser", "1234567");
//                System.out.println("FAIL: Should have rejected 7-character password");
//                failed++;
//            } catch (Exception e) {
//                if (e.getMessage().equals("Password too short")) {
//                    System.out.println("PASS: Correctly rejected short password");
//                    passed++;
//                } else {
//                    System.out.println("FAIL: Wrong exception - " + e.getMessage());
//                    failed++;
//                }
//            }
//
//            // Test 5: Password exactly 8 characters (boundary)
//            System.out.println("\n--- Test 5: Password exactly 8 chars (boundary) ---");
//            try {
//                userQueries.registerUser("exactPwdUser", "12345678");
//                User user = db.getUser("exactPwdUser");
//                if (user != null) {
//                    System.out.println("PASS: 8-character password accepted");
//                    passed++;
//                } else {
//                    System.out.println("FAIL: User not created");
//                    failed++;
//                }
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // Test 6: Empty password
//            System.out.println("\n--- Test 6: Empty password ---");
//            try {
//                userQueries.registerUser("emptyPwdUser", "");
//                System.out.println("FAIL: Should have rejected empty password");
//                failed++;
//            } catch (Exception e) {
//                if (e.getMessage().equals("Password too short")) {
//                    System.out.println("PASS: Correctly rejected empty password");
//                    passed++;
//                } else {
//                    System.out.println("FAIL: Wrong exception - " + e.getMessage());
//                    failed++;
//                }
//            }
//
//            // Test 7: Password with special characters
//            System.out.println("\n--- Test 7: Password with special characters ---");
//            try {
//                userQueries.registerUser("specialPwdUser", "P@$$w0rd!#%^&*()");
//                SecretKey key = userQueries.verifyLogin("specialPwdUser", "P@$$w0rd!#%^&*()");
//                if (key != null) {
//                    System.out.println("PASS: Special character password works");
//                    passed++;
//                } else {
//                    System.out.println("FAIL: Login failed");
//                    failed++;
//                }
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // Test 8: Password with unicode characters
//            System.out.println("\n--- Test 8: Password with unicode characters ---");
//            try {
//                userQueries.registerUser("unicodePwdUser", "пароль密码🔐");
//                SecretKey key = userQueries.verifyLogin("unicodePwdUser", "пароль密码🔐");
//                if (key != null) {
//                    System.out.println("PASS: Unicode password works");
//                    passed++;
//                } else {
//                    System.out.println("FAIL: Login failed");
//                    failed++;
//                }
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // Test 9: Username with spaces
//            System.out.println("\n--- Test 9: Username with spaces ---");
//            try {
//                userQueries.registerUser("user with spaces", "validPassword123");
//                User user = db.getUser("user with spaces");
//                if (user != null) {
//                    System.out.println("PASS: Username with spaces accepted");
//                    passed++;
//                } else {
//                    System.out.println("FAIL: User not found");
//                    failed++;
//                }
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // Test 10: Very long password
//            System.out.println("\n--- Test 10: Very long password (500 chars) ---");
//            try {
//                String longPassword = "a".repeat(500);
//                userQueries.registerUser("longPwdUser", longPassword);
//                SecretKey key = userQueries.verifyLogin("longPwdUser", longPassword);
//                if (key != null) {
//                    System.out.println("PASS: Long password works");
//                    passed++;
//                } else {
//                    System.out.println("FAIL: Login failed");
//                    failed++;
//                }
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // Test 11: Each user gets unique salt
//            System.out.println("\n--- Test 11: Each user gets unique salt ---");
//            try {
//                userQueries.registerUser("saltUser1", "samePassword123");
//                userQueries.registerUser("saltUser2", "samePassword123");
//                User user1 = db.getUser("saltUser1");
//                User user2 = db.getUser("saltUser2");
//                if (!user1.getSaltHash().equals(user2.getSaltHash())) {
//                    System.out.println("PASS: Different users have different salts");
//                    passed++;
//                } else {
//                    System.out.println("FAIL: Users have same salt (security issue!)");
//                    failed++;
//                }
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // Test 12: Same password produces different hashes (due to salt)
//            System.out.println("\n--- Test 12: Same password produces different hashes ---");
//            try {
//                User user1 = db.getUser("saltUser1");
//                User user2 = db.getUser("saltUser2");
//                if (!user1.getHash().equals(user2.getHash())) {
//                    System.out.println("PASS: Same password produces different hashes");
//                    passed++;
//                } else {
//                    System.out.println("FAIL: Same password produced identical hashes");
//                    failed++;
//                }
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // ============================================================
//            // VERIFY LOGIN TESTS
//            // ============================================================
//            System.out.println("\n" + "=".repeat(60));
//            System.out.println("VERIFY LOGIN TESTS");
//            System.out.println("=".repeat(60));
//
//            // Setup a known user for login tests
//            userQueries.registerUser("loginTestUser", "correctPassword123");
//
//            // Test 13: Successful login
//            System.out.println("\n--- Test 13: Successful login ---");
//            try {
//                SecretKey key = userQueries.verifyLogin("loginTestUser", "correctPassword123");
//                if (key != null) {
//                    System.out.println("PASS: Login successful, key generated");
//                    System.out.println("  Key algorithm: " + key.getAlgorithm());
//                    passed++;
//                } else {
//                    System.out.println("FAIL: Key was null");
//                    failed++;
//                }
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // Test 14: Consistent key generation
//            System.out.println("\n--- Test 14: Same credentials produce same key ---");
//            try {
//                SecretKey key1 = userQueries.verifyLogin("loginTestUser", "correctPassword123");
//                SecretKey key2 = userQueries.verifyLogin("loginTestUser", "correctPassword123");
//                if (java.util.Arrays.equals(key1.getEncoded(), key2.getEncoded())) {
//                    System.out.println("PASS: Same credentials produce same key");
//                    passed++;
//                } else {
//                    System.out.println("FAIL: Keys differ for same credentials");
//                    failed++;
//                }
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // Test 15: Wrong password
//            System.out.println("\n--- Test 15: Wrong password ---");
//            try {
//                userQueries.verifyLogin("loginTestUser", "wrongPassword");
//                System.out.println("FAIL: Should have thrown exception");
//                failed++;
//            } catch (Exception e) {
//                if (e.getMessage().equals("Invalid password")) {
//                    System.out.println("PASS: Correctly rejected wrong password");
//                    passed++;
//                } else {
//                    System.out.println("FAIL: Wrong exception - " + e.getMessage());
//                    failed++;
//                }
//            }
//
//            // Test 16: Non-existent user
//            System.out.println("\n--- Test 16: Non-existent user ---");
//            try {
//                userQueries.verifyLogin("nonExistentUser", "anyPassword123");
//                System.out.println("FAIL: Should have thrown exception");
//                failed++;
//            } catch (Exception e) {
//                if (e.getMessage().equals("User not found")) {
//                    System.out.println("PASS: Correctly rejected non-existent user");
//                    passed++;
//                } else {
//                    System.out.println("FAIL: Wrong exception - " + e.getMessage());
//                    failed++;
//                }
//            }
//
//            // Test 17: Empty username
//            System.out.println("\n--- Test 17: Empty username ---");
//            try {
//                userQueries.verifyLogin("", "somePassword123");
//                System.out.println("FAIL: Should have thrown exception");
//                failed++;
//            } catch (Exception e) {
//                if (e.getMessage().equals("User not found")) {
//                    System.out.println("PASS: Empty username rejected");
//                    passed++;
//                } else {
//                    System.out.println("FAIL: Wrong exception - " + e.getMessage());
//                    failed++;
//                }
//            }
//
//            // Test 18: Empty password
//            System.out.println("\n--- Test 18: Empty password ---");
//            try {
//                userQueries.verifyLogin("loginTestUser", "");
//                System.out.println("FAIL: Should have thrown exception");
//                failed++;
//            } catch (Exception e) {
//                if (e.getMessage().equals("Invalid password")) {
//                    System.out.println("PASS: Empty password rejected");
//                    passed++;
//                } else {
//                    System.out.println("FAIL: Wrong exception - " + e.getMessage());
//                    failed++;
//                }
//            }
//
//            // Test 19: Case sensitivity - username
//            System.out.println("\n--- Test 19: Username case sensitivity ---");
//            try {
//                userQueries.verifyLogin("LOGINTESTUSER", "correctPassword123");
//                System.out.println("INFO: Usernames are case-insensitive");
//                passed++;
//            } catch (Exception e) {
//                if (e.getMessage().equals("User not found")) {
//                    System.out.println("INFO: Usernames are case-sensitive");
//                    passed++;
//                } else {
//                    System.out.println("FAIL: Unexpected exception - " + e.getMessage());
//                    failed++;
//                }
//            }
//
//            // Test 20: Case sensitivity - password
//            System.out.println("\n--- Test 20: Password case sensitivity ---");
//            try {
//                userQueries.verifyLogin("loginTestUser", "CORRECTPASSWORD123");
//                System.out.println("FAIL: Passwords should be case-sensitive!");
//                failed++;
//            } catch (Exception e) {
//                if (e.getMessage().equals("Invalid password")) {
//                    System.out.println("PASS: Passwords are case-sensitive");
//                    passed++;
//                } else {
//                    System.out.println("FAIL: Wrong exception - " + e.getMessage());
//                    failed++;
//                }
//            }
//
//            // Test 21: Password with leading/trailing whitespace
//            System.out.println("\n--- Test 21: Password with extra whitespace ---");
//            try {
//                userQueries.verifyLogin("loginTestUser", " correctPassword123 ");
//                System.out.println("INFO: Whitespace not significant in passwords");
//                passed++;
//            } catch (Exception e) {
//                if (e.getMessage().equals("Invalid password")) {
//                    System.out.println("PASS: Whitespace is significant in passwords");
//                    passed++;
//                } else {
//                    System.out.println("FAIL: Wrong exception - " + e.getMessage());
//                    failed++;
//                }
//            }
//
//            // Test 22: SQL injection attempt in username
//            System.out.println("\n--- Test 22: SQL injection in username ---");
//            try {
//                userQueries.verifyLogin("'; DROP TABLE Users; --", "password123");
//                System.out.println("PASS: SQL injection safely handled (user not found)");
//                passed++;
//            } catch (Exception e) {
//                if (e.getMessage().equals("User not found")) {
//                    System.out.println("PASS: SQL injection safely handled");
//                    passed++;
//                } else {
//                    System.out.println("INFO: Exception - " + e.getMessage());
//                    passed++;
//                }
//            }
//
//            // Test 23: SQL injection attempt in password
//            System.out.println("\n--- Test 23: SQL injection in password ---");
//            try {
//                userQueries.verifyLogin("loginTestUser", "' OR '1'='1");
//                System.out.println("FAIL: SQL injection might have worked!");
//                failed++;
//            } catch (Exception e) {
//                if (e.getMessage().equals("Invalid password")) {
//                    System.out.println("PASS: SQL injection in password safely handled");
//                    passed++;
//                } else {
//                    System.out.println("INFO: Exception - " + e.getMessage());
//                    passed++;
//                }
//            }
//
//            // ============================================================
//            // INTEGRATION TESTS
//            // ============================================================
//            System.out.println("\n" + "=".repeat(60));
//            System.out.println("INTEGRATION TESTS");
//            System.out.println("=".repeat(60));
//
//            // Test 24: Full registration and login flow
//            System.out.println("\n--- Test 24: Full registration -> login flow ---");
//            try {
//                String username = "flowTestUser";
//                String password = "flowTestPassword123";
//
//                userQueries.registerUser(username, password);
//                SecretKey key = userQueries.verifyLogin(username, password);
//
//                if (key != null) {
//                    System.out.println("PASS: Complete flow works");
//                    passed++;
//                } else {
//                    System.out.println("FAIL: Key was null");
//                    failed++;
//                }
//            } catch (Exception e) {
//                System.out.println("FAIL: Exception - " + e.getMessage());
//                failed++;
//            }
//
//            // Test 25: Cannot login with different user's password
//            System.out.println("\n--- Test 25: Cannot use another user's password ---");
//            try {
//                userQueries.registerUser("userA", "passwordForA");
//                userQueries.registerUser("userB", "passwordForB");
//
//                userQueries.verifyLogin("userA", "passwordForB");
//                System.out.println("FAIL: Should not login with wrong user's password");
//                failed++;
//            } catch (Exception e) {
//                if (e.getMessage().equals("Invalid password")) {
//                    System.out.println("PASS: Cannot use another user's password");
//                    passed++;
//                } else {
//                    System.out.println("FAIL: Wrong exception - " + e.getMessage());
//                    failed++;
//                }
//            }
//
//            // Cleanup
//            System.out.println("\n" + "=".repeat(60));
//            System.out.println("CLEANUP");
//            System.out.println("=".repeat(60));
//            cleanupTestUsers(db);
//            System.out.println("Test users deleted");
//
//            // Summary
//            System.out.println("\n" + "=".repeat(60));
//            System.out.println("TEST SUMMARY");
//            System.out.println("=".repeat(60));
//            System.out.println("Passed: " + passed);
//            System.out.println("Failed: " + failed);
//            System.out.println("Total:  " + (passed + failed));
//            if (failed == 0) {
//                System.out.println("\n✓ ALL TESTS PASSED!");
//            } else {
//                System.out.println("\n✗ SOME TESTS FAILED");
//            }
//
//        } catch (Exception e) {
//            System.err.println("Test setup failed: " + e.getMessage());
//            e.printStackTrace();
//        }
//    }
//
//    private static void cleanupTestUsers(Database db) {
//        String[] testUsers = {
//                "newUser1", "newUser2", "duplicateUser", "shortPwdUser",
//                "exactPwdUser", "emptyPwdUser", "specialPwdUser", "unicodePwdUser",
//                "user with spaces", "longPwdUser", "saltUser1", "saltUser2",
//                "loginTestUser", "flowTestUser", "userA", "userB"
//        };
//
//        for (String username : testUsers) {
//            try {
//                db.executeUpdate("DELETE FROM Users WHERE UserName = ?", username);
//            } catch (SQLException e) {
//                // Ignore - user might not exist
//            }
//        }
//    }
}


