package uk.ac.soton.comp2300.sexual_health_journal.model.database;

import uk.ac.soton.comp2300.sexual_health_journal.model.data.JournalEntry;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.User;
import uk.ac.soton.comp2300.sexual_health_journal.model.services.Encryption;

import javax.crypto.SecretKey;
import java.io.File;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class JournalQueries {

    private Database database;

    public JournalQueries (Database database) {
        this.database = database;
    }

    public void saveEntry(JournalEntry journal) throws SQLException {
        String insertSql = "INSERT OR REPLACE INTO JournalEntries (UserID, Date, Content, Topics, Analysis, MoodMeter) VALUES (?, ?, ?, ?, ?, ?)";
        database.executeUpdate(insertSql, journal.getUserID(), journal.getDate(), journal.getencContents(), journal.getencTopics(), journal.getencAnalysis(), journal.getMood() );
    }

    // Fetches a Journal Object based on JournalID
    public JournalEntry getEntry(int journalId) throws Exception {
        JournalEntry journalEntry = database.getJournalEntry(journalId);
        if (journalEntry == null) {
            throw new Exception("Journal doesn't exist");
        }
        return journalEntry;
    }

    // Fetches a List of all Journal Objects for a User
    public List<JournalEntry> getAllEntries(int userid) throws Exception {
        return database.getJournalEntriesByUserID(userid);
    }

    // Fetches a Journal Object based on userID and date of the journal
    public boolean journalEntryForDate(int userid, String date) throws Exception {
        String sqlStatement =  "SELECT * FROM JournalEntries WHERE UserID = ? AND Date = ?";
        return database.getJournalEntryForDate(sqlStatement, userid, date) != null;
    }

    // Uses helper function in Database to remove a journal entry based on userid and date
    public void removeJournalEntry(int userid, String date) throws Exception {
        database.removeJournalEntry(userid, date);
    }
}
