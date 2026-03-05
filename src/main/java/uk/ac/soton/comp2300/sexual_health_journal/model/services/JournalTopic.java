package uk.ac.soton.comp2300.sexual_health_journal.model.services;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public enum JournalTopic {
    // Journal topics and their phrases - used to create inital embeddings for NLP
    PHYSICAL_HEALTH("Physical Health", List.of(
            "I tested positive for Chlamydia, Gonorrhea, Syphilis, or HIV.",
            "My STI results confirm I have an infection.",
            "Doctor diagnosed me with an STI, I have a positive diagnosis.",

            "It hurts when I pee, stinging, burning sensation, painful urination.",
            "I have a rash, bumps, blisters, warts, or sores on my genitals.",
            "Unusual discharge, bad smell or odor, yellow, green or coloured discharge.",
            "Lump in breast, lump in testicle, swelling, tenderness, groin pain.",
            "Itchiness, constant itching, itching around genitals, redness, itching down there, thrush symptoms, yeast infection.",

            "Bleeding between periods, spotting, blood in urine.",
            "My period cramps are bad, my period cramps are killing me, heavy bleeding, pelvic pain.",
            "PMS symptoms, bloating from period, ovulation pain, severe menstrual pain.",

            "My stomach hurts, stomach ache, tummy pain, abdominal pain.",
            "I feel sick, nausea, nauseous, throwing up, vomiting.",
            "Sharp pain in my side, dull ache, weird feeling in my stomach.",

            "My penis feels weird, funny feeling down there, strange sensation.",
            "Tingling in my penis, numbness, discomfort in testicles.",
            "Something feels wrong with my genitals.",

            //extreme medical emergency situations
            "I was bleeding heavily, severe bleeding",
            "I broke a bone, broke a few bones, had a fracture",
            "I got bruised everywhere, massive bruises",
            "I was stabbed, shot, punched, beaten up"

    )),

    CONTRACEPTION("Contraception", List.of(
            "I forgot to take my contraceptive pill, missed a dose, late taking the pill or contraceptive medication.",
            "The condom broke, condom slipped off, unprotected sex, morning after pill.",
            "Routine check for my IUD, implant, patch, injection, or coil.",
            "Starting birth control, changing my contraception method, side effects of the pill, patch change.",
            "Plan B, emergency contraception, levonorgestrel, ellaOne, Levonelle, Upostelle.",
            "IUD threads, implant feeling weird.",
            "Thinking about stopping the pill, coming off birth control."
    )),

    PREGNANCY_FERTILITY("Pregnancy & Fertility", List.of(
            "The pregnancy test was positive.",
            "My test was positive and I am pregnant.",
            "Think I might be pregnant, taking a pregnancy test, buying a pregnancy test, positive pregnancy test.",
            "We are trying for a baby, trying to conceive, tracking ovulation, fertility window, IVF treatment.",
            "My period is late, missed period, late mentstruation, implantation bleeding, haven't got my period yet.",
            "Morning sickness, sore boobs, nausea, early pregnancy symptoms.",
            "Worried about being pregnant, scared of pregnancy, abortion, miscarriage.",
            "Considering abortion, termination, miscarriage, ending pregnancy.",
            "Two lines on the test, baby bump, expecting a child."
    )),

    SEXUAL_FUNCTION("Sexual Function", List.of(
            "Can't get hard, losing my erection, soft, erectile dysfunction, ED, can't get it up.",
            "Finished too quickly, I came too fast, premature ejaculation, couldn't finish, delayed orgasm.",
            "Pain during sex, dyspareunia, dryness, uncomfortable intercourse, tightness, need lube.",
            "Not in the mood, low sex drive, no libido, sex drive is gone, avoiding intimacy.",
            "Can't reach orgasm, trouble climaxing, anorgasmia.",
            "Vaginismus, clamping down, pain upon penetration.",
            "Sex was painful, it hurt inside, burning during sex, stinging during sex."

    )),

    EMOTIONAL_WELLBEING("Emotional Wellbeing", List.of(
            "I feel anxious about sex, performance anxiety, nervous, scared, stage fright.",
            "I regret having sex, felt forced, guilty, ashamed, used, bad memories.",
            "Feeling confident, happy, sexy, loved, validated, euphoria.",
            "I'm feeling really down, feeling negative, feeling positive.",
            "I feel calm, relieved, happy.",
            "Great sexual experience, feeling validated, happy with my sex life.",
            "Feeling lonely, depressed, isolated, sad, overwhelmed, mood swings.",
            "Trauma, coerced, flashbacks, panic attack, feeling unsafe, dissociated.",
            "Felt forced, didn't want to do it, coerced, bad memories, flashbacks.",
            "Post-sex blues, feeling sad after orgasm, crying after sex.",
            "I want to kill myself, wish I didn't exist, wish it all would end",

            // General - useful for catching in context of sexual health
            "I am so stressed at work, hate my job, my boss is annoying.",
            "School is overwhelming, exam stress, worried about grades.",
            "I feel burnout, exhausted, mental load, overwhelmed by life.",
            "Financial stress, worried about money, can't afford rent, money is tight."
    )),

    RELATIONSHIPS("Relationship Dynamics", List.of(
            "My partner is annoying me, boyfriend is irritating, girlfriend is being difficult.",
            "Had a fight with my partner, argument with boyfriend or girlfriend, shouting match, silent treatment.",
            "Trust issues, jealousy, suspect cheating, infidelity, checking phone, lying.",
            "Feeling disconnected, ignored, lack of communication, break up, separated, partner won't listen to me.",
            "Partner is being distant, cold, ignoring me, lack of affection.",
            "Partner is being distant, cold, unaffectionate.",
            "Constant arguments with my partner, toxic cycle with him/her/them, we keep fighting about the same things.",
            "My partner is pressuring me, they are controlling, gaslighting, manipulation.",
            "Disagreement about sex, different sex drives, coerced into unprotected sex.",
            "He wants me to go on the pill, she wants me to wear a condom.",
            "Fuming at my partner, so angry with him/her, resentful.",
            "Feeling disconnected from my partner",

            "Polyamory, open relationship, ethical non-monogamy.",
            "We were intimate, had sex with my partner, made love, sleeping together.",
            "My partner initiated sex, I initiated sex, physical intimacy.",
            "We talked about our relationship, discussed boundaries, deep conversation.",

            "My partner is sleeping with other people, girlfriend is having sex with others.",
            "Boyfriend is seeing someone else, partner wants an open relationship.",
            "My partner's sex drive is different to mine, sexual incompatibility.",
            "I am jealous of my partner's other lovers."
    )),

    DATING_AND_NOVELTY("Dating & New Partners", List.of(
            "Went on a tinder date, dating app date, meeting someone new, Hinge date.",
            "Had a one night stand, hookup, casual sex, friends with benefits (FWB).",
            "Ghosted, they stopped replying, talking stage, messaging a new guy/girl.",

            "Pressure to have sex on the first date, awkward encounter, bad date, first date nerves.",
            "New relationship energy or happiness, chemistry, spark, butterflies, excitement about new person, crushing on someone."
    )),

    BODY_IMAGE("Body Image", List.of(
            "Hate my body, feeling fat, ugly, unattractive, self-conscious naked.",
            "Insecure about my size, weight, or how I look down there, genital appearance.",
            "Don't like how I look in the mirror, body dysmorphia, eating disorder thoughts.",
            "Feeling bloated, puffy, gross, uncomfortable in my skin",
            "Insecure about my genitals, penis size anxiety, labia appearance.",

            "Feeling beautiful, glowing, loving my curves, body positivity.",
            "Accepting myself, feeling strong, looking good in the mirror."
    )),

    SEXUAL_IDENTITY("Sexual Identity", List.of(
            "Questioning my sexuality, am I gay, lesbian, bi, coming out, straight?",
            "Coming out, telling people who I am, closeted.",
            "Exploring my gender identity, pronouns, trans, non-binary, queer.",
            "Confused about who I am attracted to, exploring my orientation, experimenting with guys/girls.",
            "Feeling proud of my identity, struggling with my identity, internalised homophobia.",
            "Gender dysphoria, uncomfortable with gender, pronouns, trans identity.",
            "Transitioning, gender dysphoria, gender euphoria, binding, feeling like myself."
    )),

    MEDICAL_MAINTENANCE("Medical Maintenance", List.of(
            "Went to the sexual health clinic, saw the doctor, GP appointment.",
            "Collecting a prescription, pharmacy visit, medical advice.",
            "Got tested for STIs, waiting for test results, received my results.",
            "Taking antibiotics, treatment, PrEP, PEP, vaccination, HPV vaccine.",
            "Scheduled a health check up, routine screening, smear test, pap smear.",
            "Chlamydia, Gonorrhea, Syphilis, HIV test, blood test.",

            "The test was painful, the procedure hurt, the exam was uncomfortable.",
            "I hated the swab, the speculum hurt, it was invasive.",
            "The nurse was gentle, the doctor really helpful, the appointment went well.",
            "I was scared of the needle, the injection hurt."
    ));

    private final String topicName;
    private final List<String> topicPhrases;
    private Set<JournalTopic> incompatibleTopics;

    JournalTopic(String topicName, List<String> topicPhrase) {
        this.topicName = topicName;
        this.topicPhrases = topicPhrase;
        this.incompatibleTopics = new HashSet<>();
    }

    // Adds incompatibility of topics to avoid clashes/ambiguity within the same clauses/sentences
    static {
        PHYSICAL_HEALTH.incompatibleTopics.add(PREGNANCY_FERTILITY);
        PREGNANCY_FERTILITY.incompatibleTopics.add(PHYSICAL_HEALTH);

        CONTRACEPTION.incompatibleTopics.add(PREGNANCY_FERTILITY);
        PREGNANCY_FERTILITY.incompatibleTopics.add(CONTRACEPTION);

        BODY_IMAGE.incompatibleTopics.add(PHYSICAL_HEALTH);
        PHYSICAL_HEALTH.incompatibleTopics.add(BODY_IMAGE);

        RELATIONSHIPS.incompatibleTopics.add(DATING_AND_NOVELTY);
        DATING_AND_NOVELTY.incompatibleTopics.add(RELATIONSHIPS);

        PHYSICAL_HEALTH.incompatibleTopics.add(EMOTIONAL_WELLBEING);
        EMOTIONAL_WELLBEING.incompatibleTopics.add(PHYSICAL_HEALTH);
    }

    public String getTopicName() { return topicName; }
    public List<String> getTopicPhrases() { return topicPhrases; }

    // Checks compatibility
    public boolean isCompatibleWith(String otherTopicName) {
        return incompatibleTopics.stream()
                .noneMatch(t -> t.getTopicName().equals(otherTopicName));
    }

    public static JournalTopic fromString(String text) {
        for (JournalTopic b : JournalTopic.values()) {
            if (b.topicName.equalsIgnoreCase(text)) {
                return b;
            }
        }
        return null;
    }
}
