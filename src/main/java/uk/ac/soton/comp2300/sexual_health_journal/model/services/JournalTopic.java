package uk.ac.soton.comp2300.sexual_health_journal.model.services;

public enum JournalTopic {
    // Physical and Health
    STI_SYMPTOMS("STI Symptoms","Discharge, bumps, warts, blisters, sores, burning sensation, bad odor from penis or vagina."),
    GENITAL_PAIN("Genital Pain", "Pain in the genital area or groin, stinging, soreness."),
    MENSTRUAL_HEALTH("Menstrual Health", "Period pain, cramps, spotting, heavy bleeding, irregular cycle."),
    CONTRACEPTIVE_MAINTENANCE("Contraceptive Maintenance","Took my pill, replaced patch, got a hormone injection, IUD insertion or check."),
    CONTRACEPTION_FAILURE("Contraception Failure", "Condom broke, forgotten or missed pill, unprotected sex, worried or scared of pregnancy, morning after pill."),

    // Sexual Functions
    LIBIDO_ISSUES("Libido Issues", "Not in the mood, low sex drive, avoiding sex, feeling asexual."),
    ERECTION_ISSUES("Erection Issues", "Can't get hard, soft, losing erection, ED, impotence."),
    EJACULATION_ISSUES("Ejaculation Issues", "Came too fast, premature ejaculation, couldn't finish, delayed ejaculation."),
    SEXUAL_PLEASURE("Sexual Pleasure", "Great sex, orgasm, climax, feeling good, satisfied."),

    // Mental Health
    SEXUAL_ANXIETY("Sexual Anxiety", "Nervous about sex, performance anxiety, scared to perform, panic."),
    BODY_IMAGE("Body Image", "Feeling ugly, fat, unattractive, insecure about my body."),
    TRAUMA_REGRET("Trauma & Regret", "Regret having sex, felt forced, non-consensual, flashbacks, guilt."),
    POSITIVE_MOOD("Positive Mood", "Feeling confident, sexy, happy, loved, intimate, validated, gender euphoria."),

    // Relationships
    RELATIONSHIP_CONFLICT("Relationship Conflict", "Fight with partner, argument, break up, cheating, jealousy."),
    NEW_PARTNERS("New Partners", "Hookup, one night stand, new boyfriend or girlfriend, dating apps, casual sex."),
    COMMUNICATION("Communication", "Talked about sex, discussed boundaries, opening up about feelings, deep chat, asked questions."),
    LGBTQ("LGBTQ+","Questioning my sexuality, coming out, am I gay, exploring my gender, queer identity, trans issues.");

    private final String topicName;
    private final String topicPhrase;

    JournalTopic(String topicName, String topicPhrase) {
        this.topicName = topicName;
        this.topicPhrase = topicPhrase;
    }

    public String getTopicName() { return topicName; }
    public String getTopicPhrase() { return topicPhrase; }
}
