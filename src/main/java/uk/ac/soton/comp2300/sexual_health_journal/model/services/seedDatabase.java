package uk.ac.soton.comp2300.sexual_health_journal.model.services;


import uk.ac.soton.comp2300.sexual_health_journal.model.data.Topic;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.Database;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.ResourceQueries;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.TopicQueries;

import java.io.File;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class seedDatabase {

    private final TopicQueries topicQueries;
    private final ResourceQueries resourceQueries;

    public seedDatabase(Database database) {
        this.topicQueries = new TopicQueries(database);
        this.resourceQueries = new ResourceQueries(database);
    }

    public void seed() throws SQLException {
        seedTopics();
        seedResources();
    }

    private void seedTopics() throws SQLException {
        List<String> topics = List.of(
                "Contraception",
                "STIs",
                "Mental Health",
                "Relationships",
                "Sexual Health"
        );
        for (String name : topics) {
            topicQueries.addTopic(new Topic(0, name)); // ID is 0 as it's auto-assigned by DB
        }
    }
    // Add your resources below with the first parameter being the topics they relate to
    private void seedResources() throws SQLException {
        resourceQueries.addResource(
                List.of("Contraception", "Sexual Health"),
                "Condom Guide",
                "Everything you need to know about condoms",
                "Always check the expiry date and use correctly",
                "condom.png",
                "You're about to have sex for the first time...",
                "https://example.com/condoms"
        );
        resourceQueries.addResource(
                List.of("Contraception"),
                "The Pill Guide",
                "How combined oral contraceptives work",
                "Take at the same time every day",
                "pill.png",
                "You've just started taking the pill...",
                "https://example.com/pill"
        );
        resourceQueries.addResource(
                List.of("STIs", "Sexual Health"),
                "HIV & AIDS",
                "Understanding HIV transmission and treatment",
                "Regular testing is important",
                "hiv.png",
                "You've been told a partner has HIV...",
                "https://example.com/hiv"
        );
        resourceQueries.addResource(
                List.of("Mental Health", "Relationships"),
                "Healthy Relationships",
                "What makes a relationship healthy",
                "Communication is key",
                "relationships.png",
                "You're feeling unsure about your relationship...",
                "https://example.com/relationships"
        );
        resourceQueries.addResource(
                List.of("STIs"),
                "Chlamydia Guide",
                "Understanding chlamydia symptoms and treatment",
                "Get tested regularly if sexually active",
                "chlamydia.png",
                "You've received a positive chlamydia test...",
                "https://example.com/chlamydia"
        );
        resourceQueries.addResource(
                List.of("Contraception", "STIs", "Sexual Health"),
                "Sexual Health Checkup Guide",
                "Why regular checkups matter",
                "Book a checkup every 6 months if sexually active",
                "checkup.png",
                "You're thinking about getting a sexual health checkup...",
                "https://example.com/checkup"
        );
        resourceQueries.addResource(
                List.of("Mental Health", "Relationships", "Sexual Health"),
                "Consent Guide",
                "Understanding consent in relationships",
                "Consent must be freely given, reversible, informed, enthusiastic and specific",
                "consent.png",
                "You're unsure whether your partner consented...",
                "https://example.com/consent"
        );
        resourceQueries.addResource(
                List.of("Mental Health"),
                "Anxiety and Relationships",
                "How anxiety can affect your relationships",
                "Speak to a professional if anxiety is affecting your life",
                "anxiety.png",
                "You're feeling anxious about intimacy...",
                "https://example.com/anxiety"
        );
    }

    public static void main(String [] args) throws SQLException {
        Database db = new Database("journal_db.db");
        db.createDatabase();
        db.clearDatabase(); // this deletes all resources and topics that were previously in the db for a fresh start
        new seedDatabase(db).seed();
    }
}