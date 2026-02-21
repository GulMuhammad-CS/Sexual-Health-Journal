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

        // Additional resources

        resourceQueries.addResource(
                List.of("Contraception"),
                "IUD and IUS Guide",
                "Long-acting reversible contraception explained",
                "Highly effective and lasts 3-10 years depending on type",
                "iud.png",
                "You're considering a long-term contraceptive option...",
                "https://example.com/iud"
        );
        resourceQueries.addResource(
                List.of("Contraception"),
                "Emergency Contraception",
                "What to do if contraception fails or is missed",
                "Most effective the sooner it is taken after unprotected sex",
                "emergency.png",
                "You've had unprotected sex and are worried about pregnancy...",
                "https://example.com/emergency-contraception"
        );
        resourceQueries.addResource(
                List.of("STIs", "Sexual Health"),
                "Gonorrhoea Guide",
                "Recognising and treating gonorrhoea",
                "Can be cured with antibiotics but drug resistance is growing",
                "gonorrhoea.png",
                "You've noticed unusual discharge and are worried...",
                "https://example.com/gonorrhoea"
        );
        resourceQueries.addResource(
                List.of("STIs"),
                "HPV and Vaccination",
                "Understanding human papillomavirus and how vaccination helps",
                "The HPV vaccine is offered in schools and protects against several cancers",
                "hpv.png",
                "You've been asked about your HPV vaccination status...",
                "https://example.com/hpv"
        );
        resourceQueries.addResource(
                List.of("Mental Health", "Sexual Health"),
                "Body Image and Intimacy",
                "How body image concerns can affect sexual wellbeing",
                "Focus on what your body can do rather than how it looks",
                "body-image.png",
                "You're feeling self-conscious about being intimate with someone...",
                "https://example.com/body-image"
        );
        resourceQueries.addResource(
                List.of("Relationships"),
                "Communication in Relationships",
                "Practical tips for talking openly with your partner",
                "Use 'I feel' statements and listen actively",
                "communication.png",
                "You're finding it hard to talk to your partner about something important...",
                "https://example.com/communication"
        );
        resourceQueries.addResource(
                List.of("Relationships", "Mental Health"),
                "Recognising Unhealthy Relationships",
                "Warning signs that a relationship may be harmful",
                "If you feel controlled or afraid, reach out for support",
                "unhealthy.png",
                "You're wondering whether your relationship is normal...",
                "https://example.com/unhealthy-relationships"
        );
        resourceQueries.addResource(
                List.of("Sexual Health"),
                "Fertility Awareness",
                "Understanding your fertility cycle and reproductive health",
                "Tracking your cycle can help you understand your body better",
                "fertility.png",
                "You want to learn more about how your cycle works...",
                "https://example.com/fertility"
        );
        resourceQueries.addResource(
                List.of("Mental Health"),
                "Seeking Professional Support",
                "When and how to access mental health services",
                "Your GP is a good first point of contact for mental health concerns",
                "support.png",
                "You've been struggling with your mental health and don't know where to turn...",
                "https://example.com/mental-health-support"
        );
    }

    public static void main(String [] args) throws SQLException {
        Database db = new Database("journal_db.db");
        db.createDatabase();
        db.clearDatabase(); // this deletes all resources and topics that were previously in the db for a fresh start
        new seedDatabase(db).seed();
    }
}