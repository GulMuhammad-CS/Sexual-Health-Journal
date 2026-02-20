package uk.ac.soton.comp2300.sexual_health_journal.model.data;

public class User {
    public static String currentUserName=null;
    public static int currentUserID=0;
    private int userID;
    private String userName;
    private String hash;
    private String saltHash;
    private boolean generalTerms;
    private boolean journalProcessing;
    private boolean journalDeletion;

    public User(int userID, String userName, String hash, String saltHash, boolean generalTerms, boolean journalProcessing, boolean journalDeletion) {
        this.userID = userID;
        this.userName = userName;
        this.hash = hash;
        this.saltHash = saltHash;
        this.generalTerms = generalTerms;
        this.journalProcessing = journalProcessing;
        this.journalDeletion = journalDeletion;
    }

    public User(int userID, String userName, String hash, String saltHash) {
        this.userID = userID;
        this.userName = userName;
        this.hash = hash;
        this.saltHash = saltHash;
    }

    public int getUserID() {
        return userID;
    }
    public String getUserName() {
        return userName;
    }
    public String getHash() {
        return hash;
    }
    public String getSaltHash() {
        return saltHash;
    }
    public String getCurrentUserName() {
        return currentUserName;
    }
    public int getCurrentUserID() {
        return currentUserID;
    }
    public boolean isGeneralTerms() {return generalTerms;}
    public boolean isJournalProcessing() {return journalProcessing;}
    public boolean isJournalDeletion() {return journalDeletion;}
    public void setCurrentUserName(String currentUserName) {
        User.currentUserName = currentUserName;
    }
    public void setHash(String hash) {
        this.hash = hash;
    }
    public void setSaltHash(String saltHash) {
        this.saltHash = saltHash;
    }
    public void setCurrentUserID(int currentUserID) {
        User.currentUserID = currentUserID;
    }
    public void setGeneralTerms(boolean generalTerms) { this.generalTerms = generalTerms;}
    public void setJournalProcessing(boolean journalProcessing) {  this.journalProcessing = journalProcessing;}
    public void setJournalDeletion(boolean journalDeletion) {this.journalDeletion = journalDeletion;}
    @Override
    public String toString() {
        return "User{"+
                "id="+userID+
                ", name='" + userName + '\'' +
                ", hash='" + hash + '\'' +
                ", salt='" + saltHash + '\'' +
                '}';
    }

}

