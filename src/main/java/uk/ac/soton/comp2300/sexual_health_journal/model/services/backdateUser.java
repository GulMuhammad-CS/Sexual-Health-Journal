    package uk.ac.soton.comp2300.sexual_health_journal.model.services;

    import javafx.beans.property.BooleanProperty;
    import javafx.beans.property.SimpleBooleanProperty;
    import uk.ac.soton.comp2300.sexual_health_journal.App;
    import uk.ac.soton.comp2300.sexual_health_journal.model.data.JournalEntry;
    import uk.ac.soton.comp2300.sexual_health_journal.model.data.Preferences;
    import uk.ac.soton.comp2300.sexual_health_journal.model.data.User;
    import uk.ac.soton.comp2300.sexual_health_journal.model.database.Database;
    import uk.ac.soton.comp2300.sexual_health_journal.model.database.JournalQueries;
    import uk.ac.soton.comp2300.sexual_health_journal.model.database.UserQueries;

    import javax.crypto.SecretKey;
    import java.time.LocalDate;
    import java.time.format.DateTimeFormatter;

//Important class to run after "seedDatabase"
    public class backdateUser {
        protected Database database;
        private JournalProcessor jp;
        private Preferences preferences = new Preferences(-1, true, true, true ,false, null);
        private BooleanProperty acceptedTerms = new SimpleBooleanProperty(false);
        public User createNewUser() {
            UserQueries uq = new UserQueries(this.database);
            this.preferences.generalTermsProperty().set(this.acceptedTerms.get());

            try {
                String name="TestUser1";
                uq.registerUser(name, "password", "Female", "In a Relationship",  "Cisgender",this.preferences); //username will have to change as database is updated (due to no two users having the same name)
                return this.database.getUser(name);
            } catch (Exception e) {
                throw new RuntimeException("Problem adding to database, try changing the username"+e);
            }
        }public void populateJournals(User user, SecretKey key){
            JournalQueries jq=new JournalQueries(database);
            try {
                System.out.println("Writing Journals");
                //Journals are written to fill in from 11 days ago, to 1 day ago (can change by increasing the number in minus days)
                //Journals are followed by their content, change the string to change what is saved
                JournalEntry journal1= new JournalEntry(user.getUserID(), LocalDate.now().minusDays(6).format(DateTimeFormatter.ISO_LOCAL_DATE),"After dating for some time, my partner and I finally had sex! I tried convincing them to use contraception, but they insisted it would be okay. I am a bit concerned but didn't want to disappoint them. But we both had some fun!",null,key, 6);
                JournalEntry journal2= new JournalEntry(user.getUserID(), LocalDate.now().minusDays(5).format(DateTimeFormatter.ISO_LOCAL_DATE),"After our... activities yesterday, I noticed some redness in my groin, and it was itching like a bastard. I'm thinking of seeing a doctor, but I'm scared of what it could mean for my partner aswell.",null,key,3);
                JournalEntry journal3= new JournalEntry(user.getUserID(), LocalDate.now().minusDays(4).format(DateTimeFormatter.ISO_LOCAL_DATE),"I saw a doctor, he suggested I get tested for Syphilis. But he also advised my partner to get tested. I know I've been faithful all this while. What do I do?",null,key,1);
                JournalEntry journal4= new JournalEntry(user.getUserID(), LocalDate.now().minusDays(3).format(DateTimeFormatter.ISO_LOCAL_DATE),"I tested positive for syphilis:( However, he told me the treatment is very simple as he was giving me an injection. Turns out that injection was the treatment! He said it may take some time to take effect, but encouraged me to bring my partner with me next time aswell.",null,key,4);
                JournalEntry journal5= new JournalEntry(user.getUserID(), LocalDate.now().minusDays(2).format(DateTimeFormatter.ISO_LOCAL_DATE),"I mustered the courage to ask my partner to get themselves tested and treated, they were adamant that everything was okay. I told them about my symptoms and doctor appointment. They hit me! They actually hit me! I've packed my bags and am headed to my house now.",null,key,0);
                JournalEntry journal6= new JournalEntry(user.getUserID(), LocalDate.now().minusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE),"I woke up feeling nauseous and barely made it out of bed before needing to vomit. I did a pregnancy test. It came back positive, and my partner kept spamming my DMs begging me to come back. I won't, but I think I should consider my options.",null,key,2);

                System.out.println("Processing journal 1");
                jp.processJournalEntry(journal1, key);
                System.out.println("Processing journal 2");
                jp.processJournalEntry(journal2, key);
                System.out.println("Processing journal 3");
                jp.processJournalEntry(journal3, key);
                System.out.println("Processing journal 4");
                jp.processJournalEntry(journal4, key);
                System.out.println("Processing journal 5");
                jp.processJournalEntry(journal5, key);
                System.out.println("Processing journal 6");
                jp.processJournalEntry(journal6, key);
                System.out.println("Saving Journals");
                jq.saveEntry(journal1);
                jq.saveEntry(journal2);
                jq.saveEntry(journal3);
                jq.saveEntry(journal4);
                jq.saveEntry(journal5);
                jq.saveEntry(journal6);
                System.out.println("Done");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        public static void main(String[] args) throws Exception {

            backdateUser b = new backdateUser();
            b.database = new Database(Database.name);
            b.database.createDatabase();
            b.jp = new JournalProcessor();
            User user = b.createNewUser();
            System.out.println("Registered new user");
            SecretKey key = Encryption.generateKey("password", user.getSaltHash());
            b.populateJournals(user, key);
        }
    }