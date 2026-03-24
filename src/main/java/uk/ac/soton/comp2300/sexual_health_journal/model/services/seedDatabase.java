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


        resourceQueries.addResource(  // NEGATIVE, ALL
                List.of("Physical Health"),
                "Chlamydia Guide",
                "Information on Chlamydia",
                "......",
                "nhsinform.png",
                "",
                "https://www.nhsinform.scot/illnesses-and-conditions/sexual-and-reproductive/chlamydia/",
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

        resourceQueries.addResource( // NEUTRAL, MALE
                List.of("Pregnancy & Fertility"),
                "Supporting Your Partner During Pregnancy",
                "Learn about how to support your partner during pregnancy",
                "....",
                "nhs.png",
                "You want to learn more about how your cycle works...",
                "https://www.nhs.uk/best-start-in-life/pregnancy/advice-for-partners/",
                "MALE",
                "NEUTRAL"
        );
        resourceQueries.addResource( // NEUTRAL, FEMALE
                List.of("Pregnancy & Fertility"),
                "The Signs Of Pregnancy",
                "A guide to the signs and symptoms of pregnancy.",
                "....",
                "nhs.png",
                "",
                "https://www.nhs.uk/pregnancy/trying-for-a-baby/signs-and-symptoms-of-pregnancy/",
                "FEMALE",
                "NEUTRAL"
        );
        resourceQueries.addResource( // NEGATIVE, FEMALE
                List.of("Pregnancy & Fertility"),
                "Unplanned Pregnancy Options",
                "Understanding your choices if you have an unplanned pregnancy",
                "",
                "nhs.png",
                "",
                "https://www.nhs.uk/service-search/other-health-services/unplanned-pregnancy-information-and-support",
                "FEMALE",
                "NEGATIVE"
        );

        resourceQueries.addResource( // NEGATIVE, FEMALE
                List.of("Pregnancy & Fertility"),
                "Abuse During Pregnancy",
                "Learn about the different forms of abuse that can take place during pregnancy",
                "",
                "nhsinform.png",
                "",
                "https://www.nhsinform.scot/ready-steady-baby/pregnancy/relationships-and-wellbeing-in-pregnancy/violence-and-abuse-in-pregnancy/",
                "FEMALE",
                "NEGATIVE"
        );

        resourceQueries.addResource( //  NEUTRAL, ALL
                List.of("Pregnancy & Fertility"),
                "Your Guide to Pregnancy",
                "A general guide to pregnancy.",
                "",
                "nhsinform.png",
                "",
                "https://www.nhsinform.scot/ready-steady-baby/pregnancy",
                "ALL",
                "NEUTRAL"
        );







        // ── Sexual Function ──

        resourceQueries.addResource( // NEGATIVE, FEMALE
                List.of("Sexual Function"),
                "Issues With Sex",
                "Common issues and causes of discomfort during sex",
                "...",
                "nhs.png",
                "",
                "https://www.gmmh.nhs.uk/tackling-pain-and-difficulty-with-penetrative-sex-guide/",
                "FEMALE",
                "NEGATIVE"
        );

        resourceQueries.addResource( // NEGATIVE, MALE
                List.of("Sexual Function"),
                "What is Erectile Dysfunction?",
                "Common issues and causes of ED during sex",
                "...",
                "nhsinform.png",
                "",
                "https://www.nhsinform.scot/illnesses-and-conditions/sexual-and-reproductive/erectile-dysfunction-impotence",
                "MALE",
                "NEGATIVE"
        );

        resourceQueries.addResource( // NEGATIVE, ALL
                List.of("Sexual Function"),
                "Guide to Libido",
                "A guide to libido (sex drive)",
                "...",
                "nhsinform.png",
                "",
                "https://www.nhsinform.scot/illnesses-and-conditions/sexual-and-reproductive/loss-of-libido/",
                "ALL",
                "NEGATIVE"
        );





        // ── Emotional Wellbeing ──


        resourceQueries.addResource( // NEUTRAL, ALL
                List.of("Emotional Wellbeing"),
                "Mental Health Support",
                "When and how to access mental health services",
                "",
                "nhs.png",
                "",
                "https://www.nhs.uk/mental-health/",
                "ALL",
                "NEUTRAL"
        );





        // ── Relationship Dynamics ──

        resourceQueries.addResource( // NEUTRAL, ALL
                List.of("Relationship Dynamics"),
                "Healthy Relationships",
                "What makes a relationship healthy and how to recognise warning signs",
                "",
                "barnardos.png",
                "",
                "https://www.barnardos.org.uk/get-support/support-for-young-people/mental-health/relationships/unhealthy-relationships",
                "ALL",
                "NEUTRAL"
        );



        // ── Dating & New Partners ──

        resourceQueries.addResource( // NEUTRAL, ALL
                List.of("Dating & New Partners"),
                "So You've Met someone new....",
                "Starting a new relationship can be exciting but also daunting - there's lots to figure out.",
                "...",
                "brook.png",
                "",
                "https://www.brook.org.uk/your-life/things-you-only-know-when-you-start-a-new-relationship/",
                "ALL",
                "NEUTRAL"
        );

        // ── Body Image ──

        resourceQueries.addResource(
                List.of("Body Image"), // NEGATIVE, ALL
                "Body Image and Self-Esteem",
                "How body image concerns can affect our sexual & general wellbeing",
                "...",
                "nhs.png",
                "",
                "https://hampshirecamhs.nhs.uk/issue/body-image-self-esteem/",
                "ALL",
                "NEGATIVE"
        );


        // ── Sexual Identity ──

        resourceQueries.addResource( // NEUTRAL, ALL
                List.of("Sexual Identity"),
                "Sexuality & Gender Identity",
                "A guide to questions about Sexuality & Gender Identity",
                "",
                "nhs.png",
                "",
                "https://hampshirecamhs.nhs.uk/issue/sexuality-and-gender-identity/",
                "ALL",
                "NEUTRAL"
        );

        // ── Medical Maintenance ──

        resourceQueries.addResource( // NEUTRAL, ALL
                List.of("Medical Maintenance"),
                "Sexual Health Checkup Guide",
                "A guide ot visiting a sexual health clinic",
                "...",
                "nhs.png",
                "",
                "https://www.nhs.uk/live-well/sexual-health/visiting-an-sti-clinic/",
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