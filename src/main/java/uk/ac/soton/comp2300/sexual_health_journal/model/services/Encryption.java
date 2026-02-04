package uk.ac.soton.comp2300.sexual_health_journal.model.services;

import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.security.*;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.KeySpec;
import java.util.Base64;

public class Encryption {

    // public static byte[] iv;


    // Encryption method
    public static byte[] encrypt(SecretKey userKey, String data) throws Exception {
        byte[] dataInBytes = data.getBytes();
        Cipher encryptionCipher = Cipher.getInstance("AES/GCM/NoPadding");
        encryptionCipher.init(Cipher.ENCRYPT_MODE, userKey);
        byte[] encryptedBytes = encryptionCipher.doFinal(dataInBytes);
        byte[] iv = encryptionCipher.getIV();

        ByteBuffer byteBuffer = ByteBuffer.allocate(iv.length + encryptedBytes.length);
        byteBuffer.put(iv);
        byteBuffer.put(encryptedBytes);
        return byteBuffer.array();
    }

    // Decryption method
    public static String decrypt(SecretKey userKey, byte[] data) throws Exception {

        ByteBuffer byteBuffer = ByteBuffer.wrap(data);
        byte[] iv = new byte[12];
        byteBuffer.get(iv);

        byte[] ciphertext = new byte[byteBuffer.remaining()];
        byteBuffer.get(ciphertext);

        Cipher decryptionCipher = Cipher.getInstance("AES/GCM/NoPadding");
        GCMParameterSpec spec = new GCMParameterSpec(128, iv);
        decryptionCipher.init(Cipher.DECRYPT_MODE, userKey, spec);
        byte[] decryptedBytes = decryptionCipher.doFinal(ciphertext);
        return new String(decryptedBytes);
    }


    // Generates the encryption key
    public static SecretKey generateKey(String password, String salt) throws Exception {
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        KeySpec spec = new PBEKeySpec(password.toCharArray(), salt.getBytes(), 310000, 256);
        byte[] keyBytes = factory.generateSecret(spec).getEncoded();
        return new SecretKeySpec(keyBytes, "AES");
    }

    // Generates the hash of the password based on salt and password
    public static String hashPassword(String password, String salt) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] messageDigest = md.digest((password + salt).getBytes());
        BigInteger bigInt = new BigInteger(1, messageDigest);
        return bigInt.toString(16);
    }

    // ! Not in UML
    // Generates Salt
    public static String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        BigInteger bi = new BigInteger(1, salt);
        return bi.toString(16);
    }

    // Testing
    public static void main(String[] args) {
        try {
            // Test generateSalt
            System.out.println("=== Testing generateSalt ===");
            String salt1 = generateSalt();
            String salt2 = generateSalt();
            System.out.println("Salt 1: " + salt1);
            System.out.println("Salt 2: " + salt2);
            System.out.println("Salts are unique: " + !salt1.equals(salt2));

            // Test generateKey
            System.out.println("\n=== Testing generateKey ===");
            String password = "testPassword123";
            SecretKey key1 = generateKey(password, salt1);
            SecretKey key2 = generateKey(password, salt1);
            SecretKey key3 = generateKey(password, salt2);
            System.out.println("Key generated: " + (key1 != null));
            System.out.println("Same password + salt = same key: " + Base64.getEncoder().encodeToString(key1.getEncoded()).equals(Base64.getEncoder().encodeToString(key2.getEncoded())));
            System.out.println("Same password + different salt = different key: " + !Base64.getEncoder().encodeToString(key1.getEncoded()).equals(Base64.getEncoder().encodeToString(key3.getEncoded())));

            // Test hashPassword
            System.out.println("\n=== Testing hashPassword ===");
            String hash1 = hashPassword(password, salt1);
            String hash2 = hashPassword(password, salt1);
            String hash3 = hashPassword("differentPassword", salt1);
            System.out.println("Hash: " + hash1);
            System.out.println("Same input = same hash: " + hash1.equals(hash2));
            System.out.println("Different password = different hash: " + !hash1.equals(hash3));

            // Test encrypt and decrypt
            System.out.println("\n=== Testing encrypt/decrypt ===");
            String originalMessage = "Hello, this is a secret message!";
            SecretKey key = generateKey(password, salt1);

            byte[] encrypted = encrypt(key, originalMessage);
            System.out.println("Original: " + originalMessage);
            System.out.println("Encrypted (Base64): " + Base64.getEncoder().encodeToString(encrypted));

            String decrypted = decrypt(key, encrypted);
            System.out.println("Decrypted: " + decrypted);
            System.out.println("Decrypt matches original: " + originalMessage.equals(decrypted));

            // Test with empty string
            System.out.println("\n=== Testing empty string ===");
            byte[] encryptedEmpty = encrypt(key, "");
            String decryptedEmpty = decrypt(key, encryptedEmpty);
            System.out.println("Empty string encrypt/decrypt works: " + decryptedEmpty.equals(""));

            // Test with special characters
            System.out.println("\n=== Testing special characters ===");
            String specialChars = "Hello! @#$%^&*() 你好 émoji 🎉";
            byte[] encryptedSpecial = encrypt(key, specialChars);
            String decryptedSpecial = decrypt(key, encryptedSpecial);
            System.out.println("Special chars decrypt matches: " + specialChars.equals(decryptedSpecial));

            // Test wrong key fails
            System.out.println("\n=== Testing wrong key fails ===");
            SecretKey wrongKey = generateKey("wrongPassword", salt1);
            try {
                decrypt(wrongKey, encrypted);
                System.out.println("Wrong key test: FAILED (should have thrown exception)");
            } catch (Exception e) {
                System.out.println("Wrong key test: PASSED (threw exception as expected)");
            }

            System.out.println("\n=== All tests completed ===");

        } catch (Exception e) {
            System.out.println("Test failed with exception: " + e.getMessage());
            e.printStackTrace();
        }
    }

}
