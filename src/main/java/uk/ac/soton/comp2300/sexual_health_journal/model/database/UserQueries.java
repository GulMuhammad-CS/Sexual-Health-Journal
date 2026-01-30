package uk.ac.soton.comp2300.sexual_health_journal.model.database;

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
        //  Does user exist?

        // If exists then fetch salt
       //String salt = "example";
        // Perform hash on salt
        //String hash = Encryption.hashPassword(password, salt);

        // fetch hash from userdb

        // compare hashes
        // If same then calculate Encryption Key and return that

        return null;
    }

}


