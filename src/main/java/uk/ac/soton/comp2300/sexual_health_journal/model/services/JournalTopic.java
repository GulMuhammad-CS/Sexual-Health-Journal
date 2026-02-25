package uk.ac.soton.comp2300.sexual_health_journal.model.services;

import java.util.List;

public enum JournalTopic {

    PHYSICAL_HEALTH("Physical Health", List.of(
            "It hurts when I pee, stinging, burning sensation, painful urination.",
            "I have a rash, bumps, blisters, warts, or sores on my genitals.",
            "Unusual discharge, bad smell or odor, yellow, green or coloured discharge.",
            "Bleeding between periods, spotting, blood in urine.",
            "My period cramps are bad, heavy bleeding, stomach pain, pelvic pain.",
            "Lump in breast, lump in testicle, swelling, tenderness.",
            "Itchiness, constant itching, itching around genitals, redness, itching down there."
    )),

    CONTRACEPTION("Contraception", List.of(
            "I forgot to take my contraceptive pill, missed a dose, late taking medication.",
            "The condom broke, condom slipped off, unprotected sex, morning after pill.",
            "Routine check for my IUD, implant, patch, injection, or coil.",
            "Starting birth control, changing my contraception method, side effects of the pill.",
            "Plan B, emergency contraception, levonorgestrel.",
            "IUD threads, implant feeling weird.",
            "Thinking about stopping the pill, coming off birth control."
    )),

    PREGNANCY_FERTILITY("Pregnancy & Fertility", List.of(
            "Think I might be pregnant, taking a pregnancy test, positive pregnancy test.",
            "The test was positive, it came back positive, big fat positive.",
            "We are trying for a baby, trying to conceive, tracking ovulation, fertility window, IVF treatment.",
            "My period is late, missed period, late mentstruation, implantation bleeding.",
            "Morning sickness, sore boobs, nausea, early pregnancy symptoms.",
            "Worried about being pregnant, scared of pregnancy, abortion, miscarriage.",
            "Considering abortion, termination, miscarriage, ending pregnancy."
    )),

    SEXUAL_FUNCTION("Sexual Function", List.of(
            "Can't get hard, losing my erection, soft, erectile dysfunction, ED, can't get it up.",
            "I came too fast, premature ejaculation, couldn't finish, delayed orgasm.",
            "Pain during sex, dyspareunia, dryness, uncomfortable intercourse, tightness.",
            "Not in the mood, low sex drive, no libido, avoiding intimacy.",
            "Can't reach orgasm, trouble climaxing, anorgasmia.",
            "Vaginismus, clamping down, pain upon penetration.",
            "Sex was painful, it hurt inside, burning during sex, stinging during sex."

    )),

    EMOTIONAL_WELLBEING("Emotional Wellbeing", List.of(
            "I feel anxious about sex, performance anxiety, nervous, scared.",
            "I regret having sex, felt forced, guilty, ashamed, used, bad memories.",
            "Feeling confident, happy, sexy, loved, validated, euphoria.",
            "Feeling lonely, depressed, isolated, sad, overwhelmed, mood swings.",
            "Trauma, flashbacks, panic attack, feeling unsafe.",
            "Post-sex blues, feeling sad after orgasm, crying after sex."
    )),

    RELATIONSHIPS("Relationship Dynamics", List.of(
            "Had a fight with my partner, argument with boyfriend or girlfriend.",
            "Trust issues, jealousy, cheating, infidelity, checking phone, lying.",
            "We talked about our relationship, discussed boundaries, deep conversation.",
            "Feeling disconnected, ignored, lack of communication, break up, separated.",
            "Polyamory, open relationship, ethical non-monogamy.",
            "Partner is being distant, cold, unaffectionate.",
            "We were intimate, had sex with my partner, made love, sleeping together.",
            "My partner initiated sex, I initiated sex, physical intimacy."
    )),

    DATING_AND_NOVELTY("Dating & New Partners", List.of(
            "Went on a tinder date, dating app date, meeting someone new, Hinge date.",
            "Had a one night stand, hookup, casual sex, friends with benefits (FWB).",
            "Talking to a new guy or girl, flirting, ghosted, messaging, talking stage.",
            "Pressure to have sex on the first date, awkward encounter, bad date.",
            "Chemistry, spark, butterflies, excitement about new person."
    )),

    BODY_IMAGE("Body Image", List.of(
            "Hate my body, feeling fat, ugly, unattractive, self-conscious naked.",
            "Insecure about my size, weight, or how I look down there, genital appearance.",
            "Feeling beautiful, loving my body, body positivity, accepting myself.",
            "Don't like how I look in the mirror, body dysmorphia, eating disorder thoughts.",
            "Feeling bloated, puffy, gross, uncomfortable in my skin",
            "Concerned about penis size, thoughts about unattractive physical traits."
    )),

    SEXUAL_IDENTITY("Sexual Identity", List.of(
            "Questioning my sexuality, am I gay, lesbian, bi, coming out.",
            "Exploring my gender identity, pronouns, trans, non-binary, queer.",
            "Confused about who I am attracted to, exploring my orientation.",
            "Feeling proud of my identity, struggling with my identity, internalised homophobia.",
            "Transitioning, gender dysphoria, gender euphoria."
    )),

    MEDICAL_MAINTENANCE("Medical Maintenance", List.of(
            "Went to the sexual health clinic, saw the doctor, GP appointment.",
            "Got tested for STIs, waiting for test results, clear results, negative STI test.",
            "Taking antibiotics, treatment, PrEP, PEP, vaccination, HPV vaccine.",
            "Scheduled a health check up, routine screening, smear test, pap smear.",
            "Chlamydia, Gonorrhea, Syphilis, HIV test, blood test."
    ));

    private final String topicName;
    private final List<String> topicPhrases;

    JournalTopic(String topicName, List<String> topicPhrase) {
        this.topicName = topicName;
        this.topicPhrases = topicPhrase;
    }

    public String getTopicName() { return topicName; }
    public List<String> getTopicPhrases() { return topicPhrases; }
}
