package uk.ac.soton.comp2300.sexual_health_journal.model.data;


// journalID primary key
// userID integer
// Date String
// Content byte[]
// Topics byte[]

// Temporary solution:
// processingData Map<String, TopicAnalysis>

import uk.ac.soton.comp2300.sexual_health_journal.model.services.AnalysisConverter;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.Encryption;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.TopicAnalysis;

import javax.crypto.SecretKey;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class JournalEntry {
    private int journalID;
    private int userID;
    private String date;
    private byte[] encContents;
    private byte[] encTopics;
    private byte[] encAnalysis;
    private int mood;
    //transient variable to ensure only the correct variable is directly saved
    private transient Map<String, TopicAnalysis> analysisMap;
    // TODO: Currently has unencrypted processing data - figure out how to store this!
    private Map<String, TopicAnalysis> processingData;

    public JournalEntry (int userID, String date, String contents, List<String> topics, SecretKey key) throws Exception {
        this.userID = userID;
        this.date = date;
        updateContents(contents, key);
        updateTopics(formatTopics(topics), key);
    }

    public JournalEntry(int journalID, int userID, String date, byte[] contents, byte[] topics, byte[] analysis) throws Exception {
        this.journalID = journalID;
        this.userID = userID;
        this.date = date;
        this.encContents = contents;
        this.encTopics = topics;
        this.encAnalysis = analysis;
    }
    public JournalEntry (int userID, String date, String contents, List<String> topics, SecretKey key, int mood) throws Exception {
        this.userID = userID;
        this.date = date;
        updateContents(contents, key);
        updateTopics(formatTopics(topics), key);
        this.mood = mood;
    }
    public JournalEntry(int journalID, int userID, String date, byte[] contents, byte[] topics, byte[] analysis, int mood) throws Exception {
        this.journalID = journalID;
        this.userID = userID;
        this.date = date;
        this.encContents = contents;
        this.encTopics = topics;
        this.encAnalysis = analysis;
        this.mood = mood;
    }


    public int getJournalID() {return this.journalID;}
    public int getUserID() {return userID;}
    public String getDate() {return date;}

    public String getContent(SecretKey key) throws Exception {
        return Encryption.decrypt(key, this.encContents);
    }

    public String formatTopics (List<String> topics) {
        if (topics == null || topics.isEmpty()) {
            return "";
        }
        return String.join(",", topics);
    }
    public byte[] getencContents() {return this.encContents;}

    public byte[] getencTopics() {return this.encTopics;}

    public String getTopics(SecretKey key) throws Exception {
        return Encryption.decrypt(key, this.encTopics);
    }
    //only setting analysisMap if it's null, and simply returning it otherwise
    public Map<String, TopicAnalysis> getAnalysisMap(SecretKey key) {
        if (this.analysisMap == null) {
            this.analysisMap = AnalysisConverter.decryptAndDeserialize(this.encAnalysis, key);
        }
        return this.analysisMap;
    }
    public byte[] getencAnalysis() {return encAnalysis;}
    public int getMood() {return this.mood;}
    public void setJournalID(int jid) {this.journalID = journalID;}
    public void setUserID(int uid) {this.userID = userID;}
    public void setDate(String d) {this.date = d;}
    public void updateContents(String contents, SecretKey key) throws Exception {
        this.encContents = Encryption.encrypt(key,contents);
    }
    public void setAnalysisMap(Map<String, TopicAnalysis> map,  SecretKey key) {
        this.analysisMap = map;
        this.encAnalysis=AnalysisConverter.serializeAndEncrypt(map, key);
    }
    public void setEncAnalysis(byte[] encAnalysis){
        this.encAnalysis=encAnalysis;
    }
    public void setMood(int mood) {this.mood = mood;}
    public void updateTopics(String topics, SecretKey key) throws Exception {
        this.encTopics = Encryption.encrypt(key,topics);
    }

//    public void updateProcessingData(Map<String, TopicAnalysis> data) {
//        this.processingData = data;
//    }
}
