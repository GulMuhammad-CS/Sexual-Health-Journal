//package uk.ac.soton.comp2300.sexual_health_journal.model.services;
//import com.fasterxml.jackson.core.type.TypeReference;
//import uk.ac.soton.comp2300.sexual_health_journal.model.services.Encryption;
//import uk.ac.soton.comp2300.sexual_health_journal.model.services.TopicAnalysis;
//import com.fasterxml.jackson.databind.ObjectMapper;
//
//import javax.crypto.SecretKey;
//import java.util.Map;
//import java.util.HashMap;
//
//
//
//public class AnalysisConverter {
//    private static final ObjectMapper mapper = new ObjectMapper();
//    public static byte[] serializeAndEncrypt(Map<String, TopicAnalysis>map, SecretKey key){
//        try{
//            if (map==null || map.isEmpty())return null;
//            String json=mapper.writeValueAsString(map);
//            return Encryption.encrypt(key, json);
//
//        } catch (Exception e){
//            e.printStackTrace();
//            return null;
//        }
//    }
//    public static Map<String, TopicAnalysis> decryptAndDeserialize(byte[] data, SecretKey key){
//        try{
//            if (data==null || data.length==0)return new HashMap<>();
//            String json=Encryption.decrypt(key, data);
//            return mapper.readValue(json, new TypeReference<Map<String, TopicAnalysis>>(){});
//
//        } catch (Exception e){
//            e.printStackTrace();
//            return new HashMap<>();
//        }
//    }
//}
