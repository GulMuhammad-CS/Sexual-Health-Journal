package uk.ac.soton.comp2300.sexual_health_journal.model.data;

import java.text.SimpleDateFormat;
import java.util.Date;

public class JournalEntry {
    String pattern="dd/MM/yyyy";
    int id;
    SimpleDateFormat sdf=new SimpleDateFormat(pattern);
    String date="01/01/2000";
    String Content="";
    public JournalEntry(int id, String date, String Content){
        this.Content=Content;
        this.date=date;
        this.id=id;
    }public String getContent(){return this.Content;}
    public String getDate(){return this.date;}
    public int getId(){return this.id;}

}
