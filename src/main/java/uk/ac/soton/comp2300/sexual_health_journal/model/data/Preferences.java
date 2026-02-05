package uk.ac.soton.comp2300.sexual_health_journal.model.data;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

public class Preferences {
    BooleanProperty currentJournalProcessing=new SimpleBooleanProperty(false);
    BooleanProperty currentJournalDeletion=new SimpleBooleanProperty(false);
    int userID;
    BooleanProperty generalTerms;
    BooleanProperty journalProcessing;
    BooleanProperty journalDeletion;
    public int getUserID() {
        return userID;
    }
    public void setUserID(int userID) {
        this.userID = userID;
    }
    public BooleanProperty isGeneralTerms() {
        return generalTerms;
    }
    public void setGeneralTerms(BooleanProperty generalTerms) {
        this.generalTerms = generalTerms;
    }
    public BooleanProperty isJournalProcessing() {
        return journalProcessing;
    }
    public void setJournalProcessing(BooleanProperty journalProcessing) {
        this.journalProcessing = journalProcessing;
    }
    public BooleanProperty isJournalDeletion() {
        return journalDeletion;
    }
    public void setJournalDeletion(BooleanProperty journalDeletion) {
        this.journalDeletion = journalDeletion;
    }
    public boolean isJournalProcessingRaw() {
        return currentJournalProcessing.get();
    }
    public boolean isJournalDeletionRaw() {
        return currentJournalDeletion.get();
    }
    public Preferences(int userID, boolean generalTerms, boolean journalProcessing, boolean journalDeletion) {
        this.userID = userID;
        this.generalTerms = new SimpleBooleanProperty(generalTerms);
        this.journalProcessing = new SimpleBooleanProperty(journalProcessing);
        this.journalDeletion = new SimpleBooleanProperty(journalDeletion);
    }
    @Override
    public String toString() {
        return "Preferences{id=" + userID + ", generalTerms=" + generalTerms +", journalProcessing="+journalProcessing+", journalDeletion="+journalDeletion+'}';
    }
}
