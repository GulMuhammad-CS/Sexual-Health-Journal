package uk.ac.soton.comp2300.sexual_health_journal.model.data;

public class User {
    public static String currentUserName=null;
    public static int currentUserID=0;
    public static String currentKey=null;
    private int userID;
    private String userName;
    private int preferenceID;
    private String hash;
    private String saltHash;
    public User(int userID, String userName, int preferenceID, String hash, String saltHash) {
        this.userID = userID;
        this.userName = userName;
        this.preferenceID = preferenceID;
        this.hash = hash;
        this.saltHash = saltHash;
    }
    public int getUserID() {
        return userID;
    }
    public String getUserName() {
        return userName;
    }
    public int getPreferenceID() {
        return preferenceID;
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
    public void setCurrentUserName(String currentUserName) {
        User.currentUserName = currentUserName;
    }
    public void setpreferenceID(int preferenceID) {
        this.preferenceID = preferenceID;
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
    public String getCurrentUserKey() {
        return currentKey;
    }
    public void setCurrentUserKey(String currentUserKey) {
        User.currentKey = currentUserKey;
    }
    @Override
    public String toString() {
        return "User{"+
                "id="+userID+
                ", name='" + userName + '\'' +
                ", preferenceID=" + preferenceID +
                ", hash='" + hash + '\'' +
                ", salt='" + saltHash + '\'' +
                '}';
    }
}
