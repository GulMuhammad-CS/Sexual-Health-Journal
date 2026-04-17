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

    // Adding Topics From JournalTopic Enum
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
                "STIs are common, often have no symptoms, and can only be confirmed through testing — so if you've had unprotected sex or a partner has symptoms, visit a sexual health clinic (no GP referral or appointment usually needed). Use condoms until you've been tested and treated, always complete any prescribed treatment course, and inform current and past partners if you test positive — clinics can do this anonymously on your behalf.",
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
                "HIV is a viral infection with no cure, but with early diagnosis and antiretroviral treatment most people live long, healthy lives — and once your viral load is undetectable for six months or more, you cannot pass the virus on through sex. Regular testing is recommended (at least annually, or every three months if you frequently have new partners), and if you think you've been exposed in the last 72 hours, seek PEP immediately from a sexual health clinic or A&E. Condoms, lubricant, and PrEP (if you're at higher risk) are all effective preventive measures.",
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
                "Chlamydia is one of the UK's most common STIs and often has no symptoms, so regular testing is important — you can get a free test via a sexual health clinic, GP, or home kit. If left untreated it can cause serious complications including pelvic inflammatory disease, ectopic pregnancy, and infertility in women, and testicular issues affecting fertility in men. Treatment is a course of antibiotics, after which you should avoid all sex (including oral) for a week until both you and any partners are clear. Using condoms for vaginal, anal, and oral sex is the most effective way to prevent it, and a chlamydia diagnosis should prompt testing for other STIs including gonorrhoea, syphilis, and HIV.",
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
                "Using condoms correctly every time you have sex is one of the most effective ways to protect against both STIs and unintended pregnancy. Always check the expiry date and safety mark before use, put the condom on before any genital contact, squeeze out any air from the teat, and roll it fully down — and when you're done, withdraw while still erect and dispose of it in a bin. Use water- or silicone-based lubricant with latex condoms, as oil-based products can cause them to split, and avoid spermicide-coated condoms as these can increase STI risk. If a condom does split or come off, seek emergency contraception promptly, consider PEP for HIV if relevant (available from sexual health clinics or A&E), and get an STI check — and remember, never use two condoms at once as friction makes them more likely to break.",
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
                "There are many contraception options available, so it's worth taking time to find what works best for you. Hormonal methods like the pill, implant, injection, patch, or vaginal ring are highly effective but may have side effects, while non-hormonal options like condoms, the copper IUD, or a diaphragm suit those who want to avoid hormones — and only condoms also protect against STIs. If you want a permanent solution, sterilisation or vasectomy are available, and if you've had unprotected sex, the morning-after pill or copper IUD can be used as emergency contraception. Speak to your GP or a sexual health clinic to weigh up effectiveness, ease of use, and any health considerations before deciding.",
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
                "If you've had unprotected sex or think your contraception may have failed, act as quickly as possible — the sooner you use emergency contraception, the more effective it is. Your most effective option is the copper IUD, which can be fitted up to 5 days (120 hours) after sex by a nurse or doctor at a sexual health clinic or GP surgery, and can then be kept in as your regular contraception. If you'd prefer the emergency pill, levonorgestrel (e.g. Levonelle) must be taken within 3 days (72 hours), while ulipristal acetate (e.g. ellaOne) can be taken up to 5 days after sex — both are available free from sexual health clinics, most GP surgeries, and some pharmacies, or can be bought at most pharmacies.",
                "nhs.png",
                "",
                "https://www.nhs.uk/contraception/emergency-contraception",
                "FEMALE",
                "NEGATIVE"
        );

        resourceQueries.addResource(  // NEUTRAL, FEMALE
                List.of("Contraception"),
                "A Guide To The Pill",
                "A guide on the combined pill",
                "The combined pill is a highly effective daily contraceptive — over 99% effective when taken correctly — that works by using synthetic versions of oestrogen and progesterone to prevent ovulation. Take it at the same time every day, and after three weeks you can choose if and when to have a bleed, giving you greater control over your cycle. It offers added benefits like lighter periods and reduced acne, but be aware it does not protect against STIs, and carries a small increased risk of thrombosis and breast cancer — though it may lower your risk of womb and ovarian cancer. There are several brands available containing different hormone levels, so if one doesn't suit you, it's worth trying another.",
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
                "The most supportive thing you can do as a partner during pregnancy is make the same lifestyle changes your partner is making — quit smoking (secondhand smoke is harmful to both your partner and unborn baby), cut back on or eliminate alcohol entirely, and shift to a healthier diet. Attend antenatal classes together so you understand what to expect during labour and birth, and plan practical logistics like knowing your route to the hospital, keeping the car fuelled, and having taxi numbers or the midwife's contact details ready. After the baby arrives, look for ways to share the load — whether that's helping make breastfeeding comfortable, sterilising bottles, doing feeds, or taking on physical tasks so your partner can rest.",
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
                "If you have a regular cycle, a missed period is the earliest and most reliable sign of pregnancy, though light spotting (implantation bleeding) can also occur in the first few weeks. Other common early signs include nausea (which can happen at any time of day, not just mornings), fatigue, tender or tingling breasts, needing to pee more frequently, and changes in taste, smell, or food cravings. If you think you might be pregnant, a home test will give an almost certainly accurate positive result if followed correctly — but a negative is less reliable, so wait a week and test again if you still suspect you're pregnant. You can refer yourself directly for NHS pregnancy care without needing to see a GP first, and if you're experiencing severe vomiting that won't settle, do see a GP as this may need treatment.",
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
                "If you've had an unplanned pregnancy, you have three main options — continuing the pregnancy and raising the child, continuing the pregnancy and placing the baby for adoption, or having an abortion — and there's no pressure to decide quickly, so take the time you need. Abortion is available free on the NHS in England up to 24 weeks and you can self-refer without going through a GP, with either a medical (tablet-based) or surgical method available depending on how far along you are. If you choose to continue the pregnancy, you can also self-refer directly for NHS maternity care, and financial support such as the Sure Start Maternity Grant is available. Whatever you're considering, speaking to a GP, sexual health clinic, or a non-directive pregnancy counselling service can help you understand all your options without any pressure in either direction.",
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
                "If you're experiencing abuse during pregnancy — whether physical, emotional, financial, sexual, or psychological — it's important to know it is never your fault and help is available. Abuse during pregnancy can affect both your own wellbeing and your baby's development, increasing the risk of premature birth and affecting your baby's emotional development, so seeking support is important for both of you. You can speak confidentially to your midwife, GP, or health visitor without fear of judgement, call the Scottish Domestic Abuse and Forced Marriage Helpline (which won't appear on your phone bill), or dial 999 if you feel in immediate danger. If you're at risk, your local authority is also obligated to provide safe housing for you and your baby. If you have experienced or are under pressure regarding FGM, speak to your midwife who can ensure you receive the right care and keep your daughter safe — FGM is illegal in the UK.",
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
                "During pregnancy, it's important to attend all your antenatal appointments, take recommended vitamins, eat well, and stay active while avoiding alcohol, smoking, and illegal drugs, as these can all seriously harm your baby's development. Make sure you're aware of the screenings, scans, and vaccines you'll be offered, get to know your baby's movements and report any changes to your midwife promptly, and don't hesitate to seek help if you develop any health conditions or notice anything unusual. Look after your mental wellbeing as well as your physical health, and if you're experiencing domestic abuse or any form of violence, speak to your midwife or GP confidentially — support is available. Finally, it's worth getting to grips with the practical side early — understanding your financial entitlements, parental leave rights, housing support, and what equipment you'll need will help reduce stress and let you focus on you and your baby.",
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
                "If you experience pain or difficulty with penetrative sex, you are far from alone — around 15% of women are affected, and the condition is very common in psychosexual services. The pain is real and not \"all in your head\"; it typically involves a cycle where past pain causes the pelvic floor muscles to tense protectively, which creates more pain and anxiety, making the problem self-perpetuating. The key to addressing it is gradually learning to relax your pelvic floor through breathing exercises, progressive muscle relaxation, and pelvic floor exercises (tightening and releasing the muscles), before working up to using vaginal trainers with plenty of lubricant at your own pace in a calm, private setting. Vaginal trainers are available on prescription from your GP, and working with a sex therapist or physiotherapist alongside these self-help exercises will give you the best results.",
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
                "If you've been experiencing difficulty getting or maintaining an erection for more than a few weeks, it's worth seeing your GP — not only to address the issue itself, but because erectile dysfunction can sometimes be an early sign of more serious conditions like heart disease. The cause may be physical (such as high blood pressure, high cholesterol, diabetes, or hormonal problems) or psychological (such as anxiety, depression, or relationship difficulties), and identifying which is key to getting the right treatment. The good news is that treatment has improved significantly and most men are eventually able to have sex again — options include lifestyle changes like losing weight, medication such as sildenafil (Viagra), vacuum pumps (which are effective in around 90% of cases), and psychological therapies such as CBT or sex therapy. Don't let embarrassment put you off seeking help, as your GP will be able to assess and diagnose the cause without judgement.",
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
                "Loss of libido is very common and can stem from a wide range of causes including relationship difficulties, stress, exhaustion, depression, hormonal changes, excess alcohol, certain medications, or underlying health conditions — so if it persists or is affecting your wellbeing or relationship, it's worth seeing your GP rather than simply accepting it. Hormonal causes such as low testosterone, an underactive thyroid, or the menopause are all treatable, and your GP can arrange blood tests to check for these. If you think your contraception or another medication such as antidepressants or blood pressure drugs may be the cause, don't stop taking them without speaking to your GP first, as switching to an alternative is often possible. Where relationship or psychological factors are involved, psychosexual counselling can be very helpful, and Relationships Scotland is also available for additional support.",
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
                "Your mental health matters, and support is available whatever you're going through — whether that's everyday stress and anxiety, a specific condition like depression or OCD, or a mental health crisis requiring urgent help. The NHS mental health hub covers feelings and symptoms, specific conditions, self-help tools, talking therapies, and mental health services, with dedicated guidance for children, teenagers, and young adults, as well as advice for carers and information about your rights. If you're struggling, a good first step is to self-refer to an NHS talking therapies service, visit your GP, or — if you need urgent support — use the NHS urgent mental health help service, all of which are accessible through the site.",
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
                "A healthy relationship — whether romantic, a friendship, or family — should make you feel happy, respected, and free to be yourself, with good communication, mutual trust, and clear boundaries on both sides. Warning signs of an unhealthy relationship include being criticised, controlled, isolated from friends and family, pressured into sexual or dangerous activities, physically hurt, or having your phone and messages monitored. If something doesn't feel right, trust that instinct and try to speak to a trusted adult or friend — and if you're in immediate danger, call 999. If you're thinking about ending a relationship, plan what you want to say, choose a neutral public place, bring someone with you if possible, and let someone know where you're going beforehand. Support is available through Childline (free, 24/7) or by calling NHS 111 and selecting option 2 for urgent mental health support.",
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
                "Starting a new relationship means accepting that there's no blueprint — communication is everything, and you both need to be clear about what the relationship means to each of you from the outset. Don't lose yourself in the process; your hobbies, friends, and interests are part of who you are, and one person cannot be responsible for all your happiness. Relationships in real life require far more effort than films and books suggest, and it's important to make sure your own needs are being met too — love isn't about constantly putting someone else's needs above your own. Trust through honesty and reliability is central to a healthy relationship, and if jealousy or controlling behaviour starts to emerge, it's important to talk to someone you trust about what's going on.",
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
                "Poor body image is very common in young people and can show up as constant comparisons to others, preoccupation with weight and shape, excessive exercising, disordered eating behaviours, or avoiding situations like PE or eating in public — all of which can seriously affect daily life. If you're supporting a young person, the most helpful thing you can do is remind them that they are far more than how they look, and actively notice and praise their personality, skills, values, and interests rather than focusing on appearance. Be mindful of your own language around bodies and diets, lead by example in being kind to yourself, and consider limiting social media use which can fuel negative comparisons. If you're worried about a young person, share concerns with their school, and seek advice from the Young Minds Parent Helpline on 0808 802 5544",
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
                "Exploring your gender identity or sexuality can happen at any age, and it's completely valid to feel uncertain or to take time figuring things out — there is no pressure to have a label or reach any particular conclusion. Struggling with gender identity or sexuality can affect your mental health and wellbeing in significant ways, including feelings of isolation, low self-esteem, anxiety, and in more serious cases thoughts of self-harm, so it's important to reach out for support if you're finding things difficult. NHS staff wearing a Rainbow Badge have completed specialist LGBTQ+ training and are there to listen without judgement, and organisations like Gendered Intelligence, Breakout Youth, and The Proud Trust offer further information and community support. If you're in crisis, you can call 116123 or text YM to 85258 for free, confidential support available 24 hours a day, 7 days a week.",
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
                "Fetched: Visiting a sexual health clinicVisiting a sexual health clinic is straightforward, confidential, and nothing to feel embarrassed about — staff are there to help without judgement, anyone can attend regardless of age or gender, and you don't even have to give your real name. As well as STI testing and treatment, clinics can offer free condoms, contraception advice, pregnancy testing, PEP for HIV, and help after sexual assault. You'll be asked some questions about your sexual history and may have a urine sample, blood test, or swab taken depending on what you need testing for, and some results and treatments are available on the same day. If you test positive, the clinic can also notify past partners anonymously on your behalf, and if you can't make it to a clinic, your GP, a pharmacy, or the National Sexual Health Helpline on 0300 123 7123 can also offer support and advice.",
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