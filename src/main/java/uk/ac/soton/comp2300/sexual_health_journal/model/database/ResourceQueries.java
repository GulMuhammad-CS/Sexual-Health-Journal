package uk.ac.soton.comp2300.sexual_health_journal.model.database;

import uk.ac.soton.comp2300.sexual_health_journal.model.data.Resource;

import java.sql.SQLException;
import java.util.List;

public class ResourceQueries {

    private static Database database;

    public ResourceQueries(Database database) {this.database = database;}


    // Returns a list of Resource Objects based on Topic title
    public List<Resource> getResourcesForTopic(String topicTitle) throws SQLException {
       return database.getResourcesForTopic(topicTitle);
    }

    // You can add a resource and specify the topics it is associated with
    public void addResource(List<String> topicNames, String title, String summary,
                            String adviceInfo, String image, String scenarioInfo, String url, String recommendedSex, String resourceSentiment) throws SQLException {
        database.addResource(topicNames, title, summary, adviceInfo, image, scenarioInfo, url, recommendedSex, resourceSentiment);
    }
}

