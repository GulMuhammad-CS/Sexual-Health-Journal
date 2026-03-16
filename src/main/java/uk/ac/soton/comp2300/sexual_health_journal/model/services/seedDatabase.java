package uk.ac.soton.comp2300.sexual_health_journal.model.services;


import uk.ac.soton.comp2300.sexual_health_journal.model.data.Topic;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.Database;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.ResourceQueries;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.TopicQueries;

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

    // Adding Topics From JoutnalTopic Enum
    private void seedTopics() throws SQLException {
        List<String> topics = List.of(
                "Physical Health", // prioritise
                "Contraception", // prioritise
                "Pregnancy & Fertility",
                "Sexual Function",
                "Emotional Wellbeing",
                "Relationship Dynamics",
                "Dating & New Partners",
                "Body Image",
                "Sexual Identity",
                "Medical Maintenance"
        );
        for (String name : topics) {
            topicQueries.addTopic(new Topic(0, name));
        }
    }


    /// Add the resources corresponding to the topics!
    private void seedResources() throws SQLException {

        // ── Physical Health ── PRIORITISED

        resourceQueries.addResource(  // NEUTRAL, ALL
                List.of("Physical Health"),
                "Learn About STIs",
                "Common signs and symptoms of sexually transmitted infections",
                ".....",
                "nhs.png",
                "",
                "https://www.nhs.uk/conditions/sexually-transmitted-infections-stis/",
                "ALL",
                "NEUTRAL"
        );


        resourceQueries.addResource(  // NEGATIVE, ALL
                List.of("Physical Health"),
                "HIV Guide",
                "Information on HIV",
                "......",
                "sh24.png",
                "",
                "https://sh24.org.uk/stis/hiv",
                "ALL",
                "NEGATIVE"
        );





        // ── Contraception ── PRIORITISED

        resourceQueries.addResource( // NEUTRAL, MALE
                List.of("Contraception"),
                "Condom Guide",
                "Everything you need to know about Condoms.",
                "...........",
                "nhsinform.png",
                "",
                "https://www.nhsinform.scot/healthy-living/contraception/condoms",
                "MALE",
                "NEUTRAL"
        );

        resourceQueries.addResource( // NEUTRAL, ALL
                List.of("Contraception"),
                "General Guide To Contraception",
                "All you need to know about contraception",
                "......",
                "nhs.png",
                "",
                "https://www.nhs.uk/contraception",
                "ALL",
                "NEUTRAL"
        );

        resourceQueries.addResource(  // NEGATIVE, FEMALE
                List.of("Contraception"),
                "Emergency Contraception",
                "A guide on the emergency pill",
                "......",
                "nhs.png",
                "",
                "https://www.nhs.uk/contraception/emergency-contraception",
                "FEMALE",
                "NEGATIVE"
        );

        resourceQueries.addResource(  // NEUTRAL, FEMALE
                List.of("Contraception"),
                "A Guide to The Pill",
                "A guide on the combined pill",
                "......",
                "sh24.png",
                "",
                "https://sh24.org.uk/contraception/combined-pill",
                "FEMALE",
                "NEUTRAL"
        );








        // ── Pregnancy & Fertility ── PRIORITISED

        resourceQueries.addResource( // NEUTRAL, FEMALE
                List.of("Pregnancy & Fertility"),
                "Fertility Awareness",
                "Understanding your fertility cycle and reproductive health",
                "Tracking your cycle can help you understand your body better",
                "fertility.png",
                "You want to learn more about how your cycle works...",
                "https://example.com/fertility",
                "FEMALE",
                "NEUTRAL"
        );
        resourceQueries.addResource( // NEUTRAL, FEMALE
                List.of("Pregnancy & Fertility"),
                "Pregnancy Testing Guide",
                "When and how to take a pregnancy test for accurate results",
                "Tests are most accurate from the first day of a missed period",
                "pregnancy-test.png",
                "Your period is late and you're wondering whether to take a test...",
                "https://example.com/pregnancy-test",
                "FEMALE",
                "NEUTRAL"
        );
        resourceQueries.addResource( // NEGATIVE, FEMALE
                List.of("Pregnancy & Fertility"),
                "Unplanned Pregnancy Options",
                "Understanding your choices if you have an unplanned pregnancy",
                "There is no wrong decision — support is available for every option",
                "unplanned.png",
                "You've found out you're pregnant and aren't sure what to do...",
                "https://example.com/unplanned-pregnancy",
                "FEMALE",
                "NEGATIVE"
        );

        resourceQueries.addResource( // NEUTRAL, MALE
                List.of("Pregnancy & Fertility"),
                "Neutral Pregnancy resource for Men",
                "Understanding your choices if you have an unplanned pregnancy",
                "There is no wrong decision — support is available for every option",
                "unplanned.png",
                "You've found out you're pregnant and aren't sure what to do...",
                "https://example.com/unplanned-pregnancy",
                "MALE",
                "NEUTRAL"
        );



        // ── Sexual Function ──

        resourceQueries.addResource( // NEGATIVE, ALL
                List.of("Sexual Function"),
                "Issues With Sex",
                "Common issues and causes of discomfort during sex",
                "Issues during sex are common — don't suffer in silence",
                "issues-sex.png",
                "You've been experiencing discomfort during intercourse...",
                "https://example.com/pain-during-sex",
                "ALL",
                "NEGATIVE"
        );

        // ── Emotional Wellbeing ──

        resourceQueries.addResource( // NEUTRAL, ALL
                List.of("Emotional Wellbeing"),
                "Neutral Emotional Wellbeing Resource",
                "bla bla bla",
                "bla bla",
                "anxiety.png",
                "",
                "https://example.com/neutral-emotional-wellbeing",
                "ALL",
                "NEUTRAL"
        );
        resourceQueries.addResource( // NEGATIVE, ALL
                List.of("Emotional Wellbeing"),
                "Seeking Professional Support",
                "When and how to access mental health services",
                "Your GP is a good first point of contact for mental health concerns",
                "support.png",
                "You've been struggling with your mental health and don't know where to turn...",
                "https://example.com/mental-health-support",
                "ALL",
                "NEGATIVE"
        );
        resourceQueries.addResource( // NEGATIVE, ALL
                List.of("Emotional Wellbeing"),
                "Processing Regret and Guilt",
                "Dealing with difficult feelings after sexual experiences",
                "Your feelings are valid — talking to someone you trust can help",
                "regret.png",
                "You're feeling guilty or regretful about a recent experience...",
                "https://example.com/processing-regret",
                "ALL",
                "NEGATIVE"
        );

        // ── Relationship Dynamics ──

        resourceQueries.addResource( // NEUTRAL, ALL
                List.of("Relationship Dynamics"),
                "Healthy Relationships",
                "What makes a relationship healthy and how to recognise warning signs",
                "Communication is key to any healthy relationship",
                "relationships.png",
                "You're feeling unsure about your relationship...",
                "https://example.com/relationships",
                "ALL",
                "NEUTRAL"
        );
        resourceQueries.addResource( // NEGATIVE, ALL
                List.of("Relationship Dynamics"),
                "Communication in Relationships",
                "Practical tips for talking openly with your partner",
                "Use 'I feel' statements and listen actively",
                "communication.png",
                "You're finding it hard to talk to your partner about something important...",
                "https://example.com/communication",
                "ALL",
                "NEGATIVE"
        );
        resourceQueries.addResource( // NEGATIVE, ALL
                List.of("Relationship Dynamics"),
                "Recognising Unhealthy Relationships",
                "Warning signs that a relationship may be harmful",
                "If you feel controlled or afraid, reach out for support",
                "nhs.png",
                "You're wondering whether your relationship is normal...",
                "https://example.com/unhealthy-relationships",
                "ALL",
                "NEGATIVE"
        );

        resourceQueries.addResource( // NEGATIVE, ALL
                List.of("Relationship Dynamics"),
                "Getting Help in an abusive relationship NOTE: COULD REMOVE BASED ON ACCURACY",
                "Warning signs that a relationship may be harmful",
                "If you feel controlled or afraid, reach out for support",
                "unhealthy.png",
                "You're wondering whether your relationship is normal...",
                "https://example.com/unhealthy-relationships",
                "ALL",
                "NEGATIVE"
        );

        // ── Dating & New Partners ──

        resourceQueries.addResource( // NEUTRAL, ALL
                List.of("Dating & New Partners"),
                "So You've Met someone new....",
                "general advice about meeting someone new",
                "blabla",
                "consent.png",
                "blabla",
                "https://example.com/consent",
                "ALL",
                "NEUTRAL"
        );
        resourceQueries.addResource( // NEGATIVE, ALL
                List.of("Dating & New Partners"),
                "New Partner Checkup",
                "Why getting tested before or after a new partner matters",
                "Both partners should consider getting tested as a sign of mutual respect",
                "new-partner.png",
                "You've recently started seeing someone new...",
                "https://example.com/new-partner-checkup",
                "ALL",
                "NEGATIVE"
        );

        // ── Body Image ──

        resourceQueries.addResource(
                List.of("Body Image"), // NEGATIVE, ALL
                "Body Image and Intimacy",
                "How body image concerns can affect sexual wellbeing",
                "Focus on what your body can do rather than how it looks",
                "body-image.png",
                "You're feeling self-conscious about being intimate with someone...",
                "https://example.com/body-image",
                "ALL",
                "NEGATIVE"
        );
        // ── Sexual Identity ──

        resourceQueries.addResource( // NEUTRAL, ALL
                List.of("Sexual Identity"),
                "Exploring Your Sexuality",
                "A guide for those questioning their sexual orientation",
                "There is no rush to label yourself — take your time",
                "sexuality.png",
                "You've been questioning who you're attracted to...",
                "https://example.com/exploring-sexuality",
                "ALL",
                "NEUTRAL"
        );
        resourceQueries.addResource( // NEGATIVE, ALL
                List.of("Sexual Identity"),
                "Gender Identity Support",
                "Understanding and exploring gender identity",
                "Support is available whether you're questioning or certain",
                "gender.png",
                "You've been thinking about your gender identity...",
                "https://example.com/gender-identity",
                "ALL",
                "NEGATIVE"
        );
        resourceQueries.addResource( // NEUTRAL, ALL
                List.of("Sexual Identity"),
                "Coming Out Guide",
                "Advice and support for coming out to friends, family, or colleagues",
                "Come out on your own terms and timeline — there is no wrong way",
                "coming-out.png",
                "You're thinking about telling someone important about your identity...",
                "https://example.com/coming-out",
                "ALL",
                "NEUTRAL"
        );

        // ── Medical Maintenance ──

        resourceQueries.addResource( // NEUTRAL, ALL
                List.of("Medical Maintenance"),
                "Sexual Health Checkup Guide",
                "Why regular checkups matter and what to expect",
                "Book a checkup every 6 months if sexually active",
                "checkup.png",
                "You're thinking about getting a sexual health checkup...",
                "https://example.com/checkup",
                "ALL",
                "NEUTRAL"
        );
    }

    public static void main(String [] args) throws SQLException {
        Database db = new Database("journal_db.db");
        db.createDatabase();
        db.clearDatabase();
        new seedDatabase(db).seed();
    }
}