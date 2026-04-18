package uk.ac.soton.comp2300.sexual_health_journal.model.data;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

public class Preferences {
    int userID;
    private final BooleanProperty generalTerms;
    private BooleanProperty journalProcessing;
    private BooleanProperty journalDeletion;
    private BooleanProperty highContrastColour;
    private byte[] topicRanking;

    // Varying preference constructors to preserve tests that don't require extra fields
    public Preferences(int userID, boolean generalTerms, boolean journalProcessing, boolean journalDeletion,  boolean highContrastColour) {
        this.userID = userID;
        this.generalTerms = new SimpleBooleanProperty(generalTerms);
        this.journalProcessing = new SimpleBooleanProperty(journalProcessing);
        this.journalDeletion = new SimpleBooleanProperty(journalDeletion);
        this.highContrastColour = new SimpleBooleanProperty(highContrastColour);
        this.topicRanking = null;
    }

    public Preferences(int userID, boolean generalTerms, boolean journalProcessing, boolean journalDeletion,  boolean highContrastColour, byte[] topicRanking) {
        this.userID = userID;
        this.generalTerms = new SimpleBooleanProperty(generalTerms);
        this.journalProcessing = new SimpleBooleanProperty(journalProcessing);
        this.journalDeletion = new SimpleBooleanProperty(journalDeletion);
        this.highContrastColour = new SimpleBooleanProperty(highContrastColour);
        this.topicRanking = topicRanking;
    }

    public Preferences(boolean  generalTerms, boolean journalProcessing, boolean journalDeletion, boolean highContrastColour, byte[] topicRanking) {
        this.generalTerms = new SimpleBooleanProperty(generalTerms);
        this.journalProcessing = new SimpleBooleanProperty(journalProcessing);
        this.journalDeletion = new SimpleBooleanProperty(journalDeletion);
        this.highContrastColour = new SimpleBooleanProperty(highContrastColour);
        this.topicRanking = topicRanking;
    }

    // Setters and getters
    public int getUserID() {
        return userID;
    }
    public void setUserID(int userID) {
        this.userID = userID;
    }
    public BooleanProperty generalTermsProperty() {
        return generalTerms;
    }
    public BooleanProperty journalProcessingProperty() {
        return journalProcessing;
    }
    public BooleanProperty journalDeletionProperty() {
        return journalDeletion;
    }
    public BooleanProperty highContrastColourProperty() {return highContrastColour;}
    public boolean isGeneralTerms() {
        return generalTerms.get();
    }
    public boolean isJournalProcessing() {
        return journalProcessing.get();
    }
    public boolean isJournalDeletion() {
        return journalDeletion.get();
    }
    public boolean isHighContrastColour() {return highContrastColour.get();}
    public void setJournalProcessing(boolean value) {
        this.journalProcessing.set(value);
    }
    public void setJournalDeletion(boolean deletion){ this.journalDeletion.set(deletion); }
    public void setHighContrastColour(boolean contrast) { this.highContrastColour.set(contrast); }
    public byte[] getTopicRanking() {return topicRanking;}
    public void setTopicRanking(byte[] topicRanking) {this.topicRanking = topicRanking;}

    // Useful for debugging
    @Override
    public String toString() {
        return "Preferences{id=" + userID + ", generalTerms=" + generalTerms +", journalProcessing="+journalProcessing+", journalDeletion="+journalDeletion+'}';
    }
}
