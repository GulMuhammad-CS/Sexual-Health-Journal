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
                uq.registerUser(name, "password", "Female", null,  null,this.preferences); //username will have to change as database is updated (due to no two users having the same name)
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
                JournalEntry journal1= new JournalEntry(user.getUserID(), LocalDate.now().minusDays(10).format(DateTimeFormatter.ISO_LOCAL_DATE),"I am feeling anxious in my relationship.",null,key, 0);
                JournalEntry journal2= new JournalEntry(user.getUserID(), LocalDate.now().minusDays(9).format(DateTimeFormatter.ISO_LOCAL_DATE),"I am feeling anxious in my relationship",null,key,0);
                JournalEntry journal3= new JournalEntry(user.getUserID(), LocalDate.now().minusDays(8).format(DateTimeFormatter.ISO_LOCAL_DATE),"I am feeling anxious in my relationship",null,key,0);
                JournalEntry journal4= new JournalEntry(user.getUserID(), LocalDate.now().minusDays(7).format(DateTimeFormatter.ISO_LOCAL_DATE),"I am feeling anxious in my relationship",null,key,0);
                JournalEntry journal5= new JournalEntry(user.getUserID(), LocalDate.now().minusDays(6).format(DateTimeFormatter.ISO_LOCAL_DATE),"I am feeling anxious in my relationship",null,key,0);
                JournalEntry journal6= new JournalEntry(user.getUserID(), LocalDate.now().minusDays(5).format(DateTimeFormatter.ISO_LOCAL_DATE),"I am feeling anxious in my relationship",null,key,0);
                JournalEntry journal7= new JournalEntry(user.getUserID(), LocalDate.now().minusDays(4).format(DateTimeFormatter.ISO_LOCAL_DATE),"I am feeling anxious in my relationship",null,key,0);
                JournalEntry journal8= new JournalEntry(user.getUserID(), LocalDate.now().minusDays(3).format(DateTimeFormatter.ISO_LOCAL_DATE),"I am feeling anxious in my relationship",null,key,0);
                JournalEntry journal9= new JournalEntry(user.getUserID(), LocalDate.now().minusDays(2).format(DateTimeFormatter.ISO_LOCAL_DATE),"I am feeling anxious in my relationship",null,key,0);
                JournalEntry journal10= new JournalEntry(user.getUserID(), LocalDate.now().minusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE),"I am feeling anxious in my relationship",null,key,0);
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
                System.out.println("Processing journal 7");
                jp.processJournalEntry(journal7, key);
                System.out.println("Processing journal 8");
                jp.processJournalEntry(journal8, key);
                System.out.println("Processing journal 9");
                jp.processJournalEntry(journal9, key);
                System.out.println("Processing journal 10");
                jp.processJournalEntry(journal10, key);
                System.out.println("Saving Journals");
                jq.saveEntry(journal1);
                jq.saveEntry(journal2);
                jq.saveEntry(journal3);
                jq.saveEntry(journal4);
                jq.saveEntry(journal5);
                jq.saveEntry(journal6);
                jq.saveEntry(journal7);
                jq.saveEntry(journal8);
                jq.saveEntry(journal9);
                jq.saveEntry(journal10);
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