package uk.ac.soton.comp2300.sexual_health_journal.model.services;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.crypto.SecretKey;
import java.util.Map;
import java.util.HashMap;

public class AnalysisConverter {
    private static final ObjectMapper mapper=new ObjectMapper();
    //Serializing Map to JSON string to encrypted bytes
    public static byte[] serializeAndEncrypt(Map<String, TopicAnalysis> map, SecretKey key) {
        try {
            if (map == null || map.isEmpty()) return null;

            // 1. Convert Map to JSON String
            String json = mapper.writeValueAsString(map);

            // 2. Encrypt the String (Reusing your existing Encryption util)
            return Encryption.encrypt(key, json);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    //deserializing from encrypted bytes to json string to map
    public static Map<String, TopicAnalysis> decryptAndDeserialize(byte[] data, SecretKey key) {
        try {
            if (data == null || data.length == 0) return new HashMap<>();

            //decrypting bytes to JSON string
            String json = Encryption.decrypt(key, data);

            //converting said string to Map
            return mapper.readValue(json, new TypeReference<Map<String, TopicAnalysis>>(){});

        } catch (Exception e) {
            e.printStackTrace();
            return new HashMap<>();
        }
    }

}
