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

    // Adding Topics From JoutnalTopic Enum
    private void seedTopics() throws SQLException {
        List<String> topics = List.of(
                "Physical Health",
                "Contraception",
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
    /// TODO: These need to be curated properly
    private void seedResources() throws SQLException {

        // ── Physical Health ──

        resourceQueries.addResource(
                List.of("Physical Health"),
                "Recognising STI Symptoms",
                "Common signs and symptoms of sexually transmitted infections",
                "If you notice unusual discharge, sores, or pain, get tested as soon as possible",
                "sti-symptoms.png",
                "You've noticed something unusual and are worried it could be an STI...",
                "https://example.com/sti-symptoms"
        );
        resourceQueries.addResource(
                List.of("Physical Health"),
                "Pelvic Pain Guide",
                "Understanding causes of pelvic and abdominal pain",
                "Persistent pelvic pain should always be checked by a healthcare professional",
                "pelvic-pain.png",
                "You've been experiencing pain in your lower abdomen...",
                "https://example.com/pelvic-pain"
        );
        resourceQueries.addResource(
                List.of("Physical Health", "Medical Maintenance"),
                "Unusual Discharge Guide",
                "What different types of discharge can mean",
                "Changes in colour, smell, or consistency can indicate infection",
                "discharge.png",
                "You've noticed a change in your discharge and are unsure what it means...",
                "https://example.com/discharge"
        );

        // ── Contraception ──

        resourceQueries.addResource(
                List.of("Contraception"),
                "Condom Guide",
                "Everything you need to know about using condoms effectively",
                "Always check the expiry date and use correctly",
                "condom.png",
                "You're about to have sex for the first time...",
                "https://example.com/condoms"
        );
        resourceQueries.addResource(
                List.of("Contraception"),
                "The Pill Guide",
                "How combined oral contraceptives work and what to do if you miss a dose",
                "Take at the same time every day for maximum effectiveness",
                "pill.png",
                "You've just started taking the pill...",
                "https://example.com/pill"
        );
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

        // ── Pregnancy & Fertility ──

        resourceQueries.addResource(
                List.of("Pregnancy & Fertility"),
                "Fertility Awareness",
                "Understanding your fertility cycle and reproductive health",
                "Tracking your cycle can help you understand your body better",
                "fertility.png",
                "You want to learn more about how your cycle works...",
                "https://example.com/fertility"
        );
        resourceQueries.addResource(
                List.of("Pregnancy & Fertility"),
                "Pregnancy Testing Guide",
                "When and how to take a pregnancy test for accurate results",
                "Tests are most accurate from the first day of a missed period",
                "pregnancy-test.png",
                "Your period is late and you're wondering whether to take a test...",
                "https://example.com/pregnancy-test"
        );
        resourceQueries.addResource(
                List.of("Pregnancy & Fertility"),
                "Unplanned Pregnancy Options",
                "Understanding your choices if you have an unplanned pregnancy",
                "There is no wrong decision — support is available for every option",
                "unplanned.png",
                "You've found out you're pregnant and aren't sure what to do...",
                "https://example.com/unplanned-pregnancy"
        );

        // ── Sexual Function ──

        resourceQueries.addResource(
                List.of("Sexual Function"),
                "Pain During Sex",
                "Common causes of pain during intercourse and how to address them",
                "Pain during sex is common and treatable — don't suffer in silence",
                "pain-sex.png",
                "You've been experiencing discomfort during intercourse...",
                "https://example.com/pain-during-sex"
        );
        resourceQueries.addResource(
                List.of("Sexual Function", "Emotional Wellbeing"),
                "Low Libido Guide",
                "Understanding changes in sex drive and what can help",
                "Many factors affect libido including stress, medication, and hormones",
                "libido.png",
                "You've noticed you're not in the mood as much as usual...",
                "https://example.com/low-libido"
        );

        // ── Emotional Wellbeing ──

        resourceQueries.addResource(
                List.of("Emotional Wellbeing"),
                "Anxiety and Intimacy",
                "How anxiety can affect your sexual and romantic life",
                "Speak to a professional if anxiety is affecting your relationships",
                "anxiety.png",
                "You're feeling anxious about intimacy...",
                "https://example.com/anxiety"
        );
        resourceQueries.addResource(
                List.of("Emotional Wellbeing"),
                "Seeking Professional Support",
                "When and how to access mental health services",
                "Your GP is a good first point of contact for mental health concerns",
                "support.png",
                "You've been struggling with your mental health and don't know where to turn...",
                "https://example.com/mental-health-support"
        );
        resourceQueries.addResource(
                List.of("Emotional Wellbeing"),
                "Processing Regret and Guilt",
                "Dealing with difficult feelings after sexual experiences",
                "Your feelings are valid — talking to someone you trust can help",
                "regret.png",
                "You're feeling guilty or regretful about a recent experience...",
                "https://example.com/processing-regret"
        );

        // ── Relationship Dynamics ──

        resourceQueries.addResource(
                List.of("Relationship Dynamics"),
                "Healthy Relationships",
                "What makes a relationship healthy and how to recognise warning signs",
                "Communication is key to any healthy relationship",
                "relationships.png",
                "You're feeling unsure about your relationship...",
                "https://example.com/relationships"
        );
        resourceQueries.addResource(
                List.of("Relationship Dynamics"),
                "Communication in Relationships",
                "Practical tips for talking openly with your partner",
                "Use 'I feel' statements and listen actively",
                "communication.png",
                "You're finding it hard to talk to your partner about something important...",
                "https://example.com/communication"
        );
        resourceQueries.addResource(
                List.of("Relationship Dynamics"),
                "Recognising Unhealthy Relationships",
                "Warning signs that a relationship may be harmful",
                "If you feel controlled or afraid, reach out for support",
                "unhealthy.png",
                "You're wondering whether your relationship is normal...",
                "https://example.com/unhealthy-relationships"
        );

        // ── Dating & New Partners ──

        resourceQueries.addResource(
                List.of("Dating & New Partners"),
                "Consent Guide",
                "Understanding consent in sexual encounters",
                "Consent must be freely given, reversible, informed, enthusiastic, and specific",
                "consent.png",
                "You're unsure whether your partner consented...",
                "https://example.com/consent"
        );
        resourceQueries.addResource(
                List.of("Dating & New Partners", "Medical Maintenance"),
                "New Partner Checkup",
                "Why getting tested before or after a new partner matters",
                "Both partners should consider getting tested as a sign of mutual respect",
                "new-partner.png",
                "You've recently started seeing someone new...",
                "https://example.com/new-partner-checkup"
        );

        // ── Body Image ──

        resourceQueries.addResource(
                List.of("Body Image"),
                "Body Image and Intimacy",
                "How body image concerns can affect sexual wellbeing",
                "Focus on what your body can do rather than how it looks",
                "body-image.png",
                "You're feeling self-conscious about being intimate with someone...",
                "https://example.com/body-image"
        );
        resourceQueries.addResource(
                List.of("Body Image", "Emotional Wellbeing"),
                "Building Body Confidence",
                "Practical steps towards a healthier relationship with your body",
                "Self-compassion is the foundation of body acceptance",
                "body-confidence.png",
                "You've been feeling unhappy with how you look...",
                "https://example.com/body-confidence"
        );

        // ── Sexual Identity ──

        resourceQueries.addResource(
                List.of("Sexual Identity"),
                "Exploring Your Sexuality",
                "A guide for those questioning their sexual orientation",
                "There is no rush to label yourself — take your time",
                "sexuality.png",
                "You've been questioning who you're attracted to...",
                "https://example.com/exploring-sexuality"
        );
        resourceQueries.addResource(
                List.of("Sexual Identity"),
                "Gender Identity Support",
                "Understanding and exploring gender identity",
                "Support is available whether you're questioning or certain",
                "gender.png",
                "You've been thinking about your gender identity...",
                "https://example.com/gender-identity"
        );
        resourceQueries.addResource(
                List.of("Sexual Identity"),
                "Coming Out Guide",
                "Advice and support for coming out to friends, family, or colleagues",
                "Come out on your own terms and timeline — there is no wrong way",
                "coming-out.png",
                "You're thinking about telling someone important about your identity...",
                "https://example.com/coming-out"
        );

        // ── Medical Maintenance ──

        resourceQueries.addResource(
                List.of("Medical Maintenance"),
                "Sexual Health Checkup Guide",
                "Why regular checkups matter and what to expect",
                "Book a checkup every 6 months if sexually active",
                "checkup.png",
                "You're thinking about getting a sexual health checkup...",
                "https://example.com/checkup"
        );
        resourceQueries.addResource(
                List.of("Medical Maintenance"),
                "HPV and Vaccination",
                "Understanding human papillomavirus and how vaccination helps",
                "The HPV vaccine is offered in schools and protects against several cancers",
                "hpv.png",
                "You've been asked about your HPV vaccination status...",
                "https://example.com/hpv"
        );
        resourceQueries.addResource(
                List.of("Medical Maintenance"),
                "Understanding STI Testing",
                "What happens during an STI test and how to prepare",
                "Testing is quick, confidential, and nothing to be embarrassed about",
                "sti-testing.png",
                "You've decided to get tested but aren't sure what to expect...",
                "https://example.com/sti-testing"
        );
        resourceQueries.addResource(
                List.of("Medical Maintenance", "Physical Health"),
                "Chlamydia Guide",
                "Understanding chlamydia symptoms, testing, and treatment",
                "Get tested regularly if sexually active — chlamydia often has no symptoms",
                "chlamydia.png",
                "You've received a positive chlamydia test...",
                "https://example.com/chlamydia"
        );
        resourceQueries.addResource(
                List.of("Medical Maintenance", "Physical Health"),
                "HIV & AIDS",
                "Understanding HIV transmission, prevention, and treatment",
                "Regular testing is important — effective treatments are available",
                "hiv.png",
                "You've been told a partner has HIV...",
                "https://example.com/hiv"
        );
        resourceQueries.addResource(
                List.of("Medical Maintenance", "Physical Health"),
                "Gonorrhoea Guide",
                "Recognising and treating gonorrhoea",
                "Can be cured with antibiotics but drug resistance is growing",
                "gonorrhoea.png",
                "You've noticed unusual discharge and are worried...",
                "https://example.com/gonorrhoea"
        );

    }

    public static void main(String [] args) throws SQLException {
        Database db = new Database("journal_db.db");
        db.createDatabase();
        db.clearDatabase();
        new seedDatabase(db).seed();
    }
}