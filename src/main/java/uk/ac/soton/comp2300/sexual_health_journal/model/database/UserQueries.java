package uk.ac.soton.comp2300.sexual_health_journal.model.database;

import uk.ac.soton.comp2300.sexual_health_journal.model.data.User;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.Encryption;

import javax.crypto.SecretKey;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.SQLException;

public class UserQueries {

    public static void registerUser(String username, String password) {

        
        // Need to create a new row for the new user with new userID and username
        // Need to generate a salt for the user and store it alongside


    }
    // throws 3 different errors: error for user not exist, error for password incorrect and generic else error
    public static SecretKey verifyLogin(String username, String password) throws Exception {

        User user = Database.getUser(username);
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
        try {
            // Setup: Create database tables
            System.out.println("=== Setting up database ===");
            Database.createDatabase();

            // Create a test user with known credentials
            String testUsername = "loginTestUser";
            String testPassword = "correctPassword123";
            String testSalt = Encryption.generateSalt();
            String testHash = Encryption.hashPassword(testPassword, testSalt);

            // Insert test user into database
            System.out.println("\n=== Inserting test user ===");
            String insertSql = "INSERT INTO Users (UserName, PreferenceID, Hash, SaltHash) VALUES (?, ?, ?, ?)";
            Database.executeUpdate(insertSql, testUsername, 1, testHash, testSalt);
            System.out.println("Test user created with username: " + testUsername);

            // Test 1: Successful login with correct credentials
            System.out.println("\n=== Test 1: Valid login ===");
            try {
                SecretKey key = verifyLogin(testUsername, testPassword);
                if (key != null) {
                    System.out.println("PASS: Login successful, SecretKey generated");
                    System.out.println("  Key algorithm: " + key.getAlgorithm());
                } else {
                    System.out.println("FAIL: Key was null");
                }
            } catch (Exception e) {
                System.out.println("FAIL: Unexpected exception - " + e.getMessage());
            }

            // Test 2: Login with incorrect password
            System.out.println("\n=== Test 2: Incorrect password ===");
            try {
                SecretKey key = verifyLogin(testUsername, "wrongPassword");
                System.out.println("FAIL: Should have thrown exception for wrong password");
            } catch (Exception e) {
                if (e.getMessage().equals("Invalid password")) {
                    System.out.println("PASS: Correctly threw 'Invalid password' exception");
                } else {
                    System.out.println("FAIL: Wrong exception message - " + e.getMessage());
                }
            }

            // Test 3: Login with non-existent user
            System.out.println("\n=== Test 3: Non-existent user ===");
            try {
                SecretKey key = verifyLogin("nonExistentUser", "anyPassword");
                System.out.println("FAIL: Should have thrown exception for non-existent user");
            } catch (Exception e) {
                if (e.getMessage().equals("User not found")) {
                    System.out.println("PASS: Correctly threw 'User not found' exception");
                } else {
                    System.out.println("FAIL: Wrong exception message - " + e.getMessage());
                }
            }

            // Test 4: Empty username
            System.out.println("\n=== Test 4: Empty username ===");
            try {
                SecretKey key = verifyLogin("", testPassword);
                System.out.println("FAIL: Should have thrown exception for empty username");
            } catch (Exception e) {
                if (e.getMessage().equals("User not found")) {
                    System.out.println("PASS: Correctly threw 'User not found' exception");
                } else {
                    System.out.println("FAIL: Wrong exception message - " + e.getMessage());
                }
            }

            // Test 5: Empty password
            System.out.println("\n=== Test 5: Empty password ===");
            try {
                SecretKey key = verifyLogin(testUsername, "");
                System.out.println("FAIL: Should have thrown exception for empty password");
            } catch (Exception e) {
                if (e.getMessage().equals("Invalid password")) {
                    System.out.println("PASS: Correctly threw 'Invalid password' exception");
                } else {
                    System.out.println("FAIL: Wrong exception message - " + e.getMessage());
                }
            }

            // Test 6: Case sensitivity of username
            System.out.println("\n=== Test 6: Case sensitivity (uppercase username) ===");
            try {
                SecretKey key = verifyLogin(testUsername.toUpperCase(), testPassword);
                System.out.println("INFO: Login succeeded - usernames are case-insensitive");
            } catch (Exception e) {
                if (e.getMessage().equals("User not found")) {
                    System.out.println("INFO: Login failed - usernames are case-sensitive");
                } else {
                    System.out.println("INFO: Exception - " + e.getMessage());
                }
            }

            // Test 7: Password with special characters
            System.out.println("\n=== Test 7: Password with special characters ===");
            String specialUsername = "specialCharUser";
            String specialPassword = "P@ssw0rd!#$%^&*()";
            String specialSalt = Encryption.generateSalt();
            String specialHash = Encryption.hashPassword(specialPassword, specialSalt);
            Database.executeUpdate(insertSql, specialUsername, 1, specialHash, specialSalt);

            try {
                SecretKey key = verifyLogin(specialUsername, specialPassword);
                if (key != null) {
                    System.out.println("PASS: Login with special characters successful");
                } else {
                    System.out.println("FAIL: Key was null");
                }
            } catch (Exception e) {
                System.out.println("FAIL: Exception - " + e.getMessage());
            }

            // Cleanup
            System.out.println("\n=== Cleanup ===");
            Database.executeUpdate("DELETE FROM Users WHERE UserName = ?", testUsername);
            Database.executeUpdate("DELETE FROM Users WHERE UserName = ?", specialUsername);
            System.out.println("Test users deleted");

            System.out.println("\n=== All tests completed ===");

        } catch (Exception e) {
            System.err.println("Test setup failed with exception: " + e.getMessage());
            e.printStackTrace();
        }
    }


}


