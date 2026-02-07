package uk.ac.soton.comp2300.sexual_health_journal.model.data;


// journalID primary key
// userID integer
// Date String
// Content byte[]
// Topics byte[]

import uk.ac.soton.comp2300.sexual_health_journal.model.services.Encryption;

import javax.crypto.SecretKey;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class JournalEntry {
    private int journalID;
    private int userID;
    private String date;
    private byte[] encContents;
    private byte[] encTopics;

    public JournalEntry (int userID, String date, String contents, List<String> topics, SecretKey key) throws Exception {
        this.userID = userID;
        this.date = date;
        updateContents(contents, key);
        updateTopics(formatTopics(topics), key);
    }

    public JournalEntry(int journalID, int userID, String date, byte[] contents, byte[] topics) {
        this.journalID = journalID;
        this.userID = userID;
        this.date = date;
        this.encContents = contents;
        this.encTopics = topics;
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

    public void setJournalID(int jid) {this.journalID = journalID;}
    public void setUserID(int uid) {this.userID = userID;}
    public void setDate(String d) {this.date = d;}
    public String getDummyDate(){return this.date;}
    public String getDummyContent(){return "This is a journal of a given dates contents";};
    public int getDummyID(){return this.journalID;}
    public void updateContents(String contents, SecretKey key) throws Exception {
        this.encContents = Encryption.encrypt(key,contents);
    }

    public void updateTopics(String topics, SecretKey key) throws Exception {
        this.encTopics = Encryption.encrypt(key,topics);
    }
}
