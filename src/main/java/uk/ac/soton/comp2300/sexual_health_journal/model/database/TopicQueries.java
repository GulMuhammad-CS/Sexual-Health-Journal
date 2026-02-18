package uk.ac.soton.comp2300.sexual_health_journal.model.database;

import uk.ac.soton.comp2300.sexual_health_journal.model.data.Resource;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.Topic;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TopicQueries {

    private static Database database;

    public TopicQueries(Database database) {this.database = database;}

    public Topic getTopic(String topicName) throws SQLException {return database.getTopic(topicName);}

    public void addTopic(Topic topic) throws SQLException {database.addTopic(topic.getTopicName());}

    public List<Topic>  getAllTopics() throws SQLException {return database.getAllTopics();}


}
