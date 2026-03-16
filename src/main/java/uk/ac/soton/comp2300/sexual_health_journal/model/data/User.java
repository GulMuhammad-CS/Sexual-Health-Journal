package uk.ac.soton.comp2300.sexual_health_journal.model.data;

public class User {
    public static String currentUserName=null;
    public static int currentUserID=0;
    private int userID;
    private String userName;
    private String hash;
    private String saltHash;
    private String sex;
    private Preferences preferences;
    private String relationshipStatus;
    private String genderIdentity;

    public User(int userID, String userName, String hash, String saltHash, String sex,Preferences preferences, String relationshipStatus,  String genderIdentity) {
        this.userID = userID;
        this.userName = userName;
        this.hash = hash;
        this.saltHash = saltHash;
        this.preferences = preferences;
        this.sex=sex;
        this.relationshipStatus=relationshipStatus;
        this.genderIdentity=genderIdentity;
    }

    public User(int userID, String userName, String hash, String saltHash, String sex, String relationshipStatus, String genderIdentity) {
        this.userID = userID;
        this.userName = userName;
        this.hash = hash;
        this.saltHash = saltHash;
        this.sex=sex;
        this.relationshipStatus=relationshipStatus;
        this.genderIdentity=genderIdentity;
    }
    public User(int userID, String userName, String hash, String saltHash, String sex,Preferences preferences) {
        this.userID = userID;
        this.userName = userName;
        this.hash = hash;
        this.saltHash = saltHash;
        this.preferences = preferences;
        this.sex=sex;
    }

    public User(int userID, String userName, String hash, String saltHash, String sex) {
        this.userID = userID;
        this.userName = userName;
        this.hash = hash;
        this.saltHash = saltHash;
        this.sex=sex;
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
    public Preferences getPreferences() {return preferences;}
    public String getSex() {return sex;}
    public String getRelationshipStatus() {return relationshipStatus;}
    public String getGenderIdentity() {return genderIdentity;}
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
    public void setPreferences(Preferences preferences) {this.preferences = preferences;}
    public void setSex (String sex) {this.sex=sex;}
    public void setRelationshipStatus(String relationshipStatus) {this.relationshipStatus=relationshipStatus;}
    public void setGenderIdentity(String genderIdentity) {this.genderIdentity=genderIdentity;}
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

