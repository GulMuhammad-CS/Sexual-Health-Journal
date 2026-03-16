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

    // Encryption method - takes the users Secret Key and data, and encrypts it, returning a byte array
    public static byte[] encrypt(SecretKey userKey, String data) throws Exception {
        if (data == null || data.trim().isEmpty()) {
            return null;
        }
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

    // Decryption method - takes a byte array of the encrypted data returns a String of the decrypted contents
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


    // Generates the encryption key based on the users plaintext password and salt
    public static SecretKey generateKey(String password, String salt) throws Exception {
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        KeySpec spec = new PBEKeySpec(password.toCharArray(), salt.getBytes(), 310000, 256);
        byte[] keyBytes = factory.generateSecret(spec).getEncoded();
        return new SecretKeySpec(keyBytes, "AES");
    }

    // Generates the hash of the password using an additional salt
    public static String hashPassword(String password, String salt) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] messageDigest = md.digest((password + salt).getBytes());
        BigInteger bigInt = new BigInteger(1, messageDigest);
        return bigInt.toString(16);
    }

    // Generates Salt
    public static String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        BigInteger bi = new BigInteger(1, salt);
        return bi.toString(16);
    }
}
