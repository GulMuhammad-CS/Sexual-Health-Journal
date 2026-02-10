package uk.ac.soton.comp2300.sexual_health_journal.model.services;

import org.junit.jupiter.api.Test;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.Encryption;

import javax.crypto.SecretKey;

import static org.junit.jupiter.api.Assertions.*;

public class EncryptionTest {
    @Test
    public void testGenerateSaltReturnsValidString() {
        String salt = Encryption.generateSalt();

        assertNotNull(salt, "Salt should not be null");
        assertFalse(salt.isEmpty(), "Salt should not be empty");
        assertTrue(salt.length() > 10, "Salt should be of sufficient length");
    }

    @Test
    public void testGenerateSaltIsRandom() {
        String salt1 = Encryption.generateSalt();
        String salt2 = Encryption.generateSalt();

        assertNotEquals(salt1, salt2, "Two generated salts should not be identical");
    }

    @Test
    public void testHashingIsSame() throws Exception {
        String password = "mySuperSecretPassword";
        String salt = Encryption.generateSalt();

        String hash1 = Encryption.hashPassword(password, salt);
        String hash2 = Encryption.hashPassword(password, salt);

        assertEquals(hash1, hash2, "Hashing the same password with the same salt must produce the same hash");
    }

    @Test
    public void testHashingFailsWithWrongSalt() throws Exception {
        String password = "password123";
        String salt1 = Encryption.generateSalt();
        String salt2 = Encryption.generateSalt(); // Different salt

        String hash1 = Encryption.hashPassword(password, salt1);
        String hash2 = Encryption.hashPassword(password, salt2);

        assertNotEquals(hash1, hash2, "Different salts must produce different hashes");
    }

    @Test
    public void testHashingFailsWithWrongPassword() throws Exception {
        String salt = Encryption.generateSalt();

        String hash1 = Encryption.hashPassword("passwordA", salt);
        String hash2 = Encryption.hashPassword("passwordB", salt);

        assertNotEquals(hash1, hash2, "Different passwords must produce different hashes");
    }

    @Test
    public void testEncryptDecrypt() throws Exception {
        String originalMessage = "Hello, this is a secret message!";
        String password = "password123";
        String salt = Encryption.generateSalt();
        SecretKey key = Encryption.generateKey(password, salt);

        byte[] encrypted = Encryption.encrypt(key, originalMessage);
        String decrypted = Encryption.decrypt(key, encrypted);
        assertEquals(originalMessage, decrypted, "Decrypted message should match");
    }

    @Test
    public void emptyEncryptDecrypt() throws Exception {
        String password = "password123";
        String salt = Encryption.generateSalt();
        SecretKey key = Encryption.generateKey(password, salt);

        byte[] encryptedEmpty = Encryption.encrypt(key, "");
        String decryptedEmpty = Encryption.decrypt(key, encryptedEmpty);
        assertEquals("", decryptedEmpty, "Decrypted message should match");
    }

    @Test
    public void wrongPasswordFails() throws Exception {
        String password = "password123";
        String salt = Encryption.generateSalt();
        SecretKey key = Encryption.generateKey(password, salt);

        String originalMessage = "Hello, this is a secret message!";
        byte[] encrypted = Encryption.encrypt(key, originalMessage);

        SecretKey wrongKey = Encryption.generateKey("pass123", salt);
        assertThrows(Exception.class, () -> Encryption.decrypt(wrongKey, encrypted));

    }
}

