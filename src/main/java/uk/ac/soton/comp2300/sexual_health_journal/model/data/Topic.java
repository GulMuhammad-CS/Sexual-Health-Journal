package uk.ac.soton.comp2300.sexual_health_journal.model.data;

public class Topic {

    private int topicID;
    private String topicName;

    public Topic(int topicID, String topicName) {
        this.topicID = topicID; // set to any value when creating topic
        this.topicName=topicName;
    }

    public String getTopicName() {
        return topicName;
    }

    public void setTopicName(String topicName) {
        this.topicName = topicName;
    }
    public int getTopicID() {
        return topicID;
    }

    // Essentially Useless
    public void setTopicID(int topicID) {
        this.topicID = topicID;
    }

}
