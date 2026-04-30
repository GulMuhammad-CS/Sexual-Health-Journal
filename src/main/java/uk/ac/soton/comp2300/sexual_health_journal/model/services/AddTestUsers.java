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

public class AddTestUsers {
    protected Database database;
    private JournalProcessor jp;
    private Preferences preferences = new Preferences(-1, true, true, true ,false, null);
    private BooleanProperty acceptedTerms = new SimpleBooleanProperty(false);
    public User createNewUser(String Pname, String Psex) {
        UserQueries uq = new UserQueries(this.database);
        this.preferences.generalTermsProperty().set(this.acceptedTerms.get());

        try {
            String name=Pname;
            String sex=Psex;
            uq.registerUser(name, "password", sex, null,  null,this.preferences); //username will have to change as database is updated (due to no two users having the same name)
            return this.database.getUser(name);
        } catch (Exception e) {
            throw new RuntimeException("Problem adding to database, try changing the username"+e);
        }
    }public void populateJournals(User user, SecretKey key, String[] entries){
        JournalQueries jq=new JournalQueries(database);
        try {
            System.out.println("Writing Journals");
            //Journals are written to fill in from 11 days ago, to 1 day ago (can change by increasing the number in minus days)
            //Journals are followed by their content, change the string to change what is saved
            JournalEntry journal1= new JournalEntry(user.getUserID(), LocalDate.now().minusDays(5).format(DateTimeFormatter.ISO_LOCAL_DATE),entries[0],null,key);
            JournalEntry journal2= new JournalEntry(user.getUserID(), LocalDate.now().minusDays(4).format(DateTimeFormatter.ISO_LOCAL_DATE),entries[1],null,key);
            JournalEntry journal3= new JournalEntry(user.getUserID(), LocalDate.now().minusDays(3).format(DateTimeFormatter.ISO_LOCAL_DATE),entries[2],null,key);
            JournalEntry journal4= new JournalEntry(user.getUserID(), LocalDate.now().minusDays(2).format(DateTimeFormatter.ISO_LOCAL_DATE),entries[3],null,key);
            JournalEntry journal5= new JournalEntry(user.getUserID(), LocalDate.now().minusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE),entries[4],null,key);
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
            System.out.println("Saving Journals");
            jq.saveEntry(journal1);
            jq.saveEntry(journal2);
            jq.saveEntry(journal3);
            jq.saveEntry(journal4);
            jq.saveEntry(journal5);
            System.out.println("Done");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static void main(String[] args) throws Exception {

        AddTestUsers b = new AddTestUsers();
        b.database = new Database(Database.name);
        b.database.createDatabase();
        b.jp = new JournalProcessor();
        System.out.println("Registered new user");
        User user = b.createNewUser("emma", "Female");
        SecretKey key = Encryption.generateKey("password", user.getSaltHash());
        String[] emmaEntries={"I'm emma"};
        b.populateJournals(user, key, emmaEntries);
    }
}
