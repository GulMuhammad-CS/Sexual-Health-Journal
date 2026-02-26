package uk.ac.soton.comp2300.sexual_health_journal.model.services;

import org.jspecify.annotations.NonNull;
import uk.ac.soton.comp2300.sexual_health_journal.App;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.Digest;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.JournalEntry;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.Topic;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.Database;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.JournalQueries;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

public class DigestGenerator {
    private final Database database;
    private final App app;

    public DigestGenerator(App app) {
        this.app = app;
        this.database = app.getDatabase();
    }

    private @NonNull List<Map<String, TopicAnalysis>> getFromDB() {
        LocalDate oneMonthAgo = LocalDate.now().minusMonths(1);
        List<JournalEntry> jList = app.getPreviousJournals();

        List<Map<String, TopicAnalysis>> returnList = new ArrayList<>();
        for (JournalEntry entry : jList) {
            LocalDate entryDate = LocalDate.parse(entry.getDate());
            if (entryDate.isAfter(oneMonthAgo)) {
                try {
                    returnList.add(entry.getAnalysisMap(app.getSecretKey()));
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }
        return returnList;
    }


    private TopicAnalysis mergeAnalysis(TopicAnalysis existing, TopicAnalysis incoming) {
        TopicAnalysis merged = new TopicAnalysis();
        for (int i = 0; i < existing.getFrequency(); i++) {
            merged.update(existing.getAverageSentiment());
        }
        for (int i = 0; i < incoming.getFrequency(); i++) {
            merged.update(incoming.getAverageSentiment());
        }
        return merged;
    }
    private Map<String, TopicAnalysis> generateDigestForMonth() {

        List<Map<String, TopicAnalysis>> pastMonthList = this.getFromDB();
        Map<String, TopicAnalysis> monthlyMap = new HashMap<>();
        for (Map<String, TopicAnalysis> analysis : pastMonthList) {
            for (Map.Entry<String, TopicAnalysis> entry : analysis.entrySet()) {
                monthlyMap.merge(entry.getKey(), entry.getValue(), (existing, incoming) -> mergeAnalysis(existing, incoming));
            }
        }
        return monthlyMap;
    }public Digest generateDigest() {
        Map<String, TopicAnalysis> monthlyAnalysis = generateDigestForMonth();
        List<String> messages = generateMessages(monthlyAnalysis);
        System.out.println(messages);
        return new Digest(monthlyAnalysis, messages);
    }

    private List<String> generateMessages(Map<String, TopicAnalysis> monthlyPoll) {
        // remove the internal call to generateDigestForMonth() — use the parameter directly
        List<String> returnThemes = new ArrayList<>();
        List<String> returnDoctor = new ArrayList<>();

        List<String> topTwo = monthlyPoll.entrySet().stream()
                .sorted(Comparator.comparingInt((Map.Entry<String, TopicAnalysis> e) ->
                        e.getValue().getFrequency()).reversed())
                .limit(2)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        if (topTwo.size()==0){topTwo.add("We haven't been able to identify anything yet, please write more");}
        if (topTwo.size()==1){topTwo.add("");}
        if (monthlyPoll.containsKey("Pregnancy & Fertility")) {
            returnDoctor.add("You have mentioned your pregnancy, you should speak to your doctor about the next appropriate steps");
        } if (monthlyPoll.containsKey("Physical Health") && monthlyPoll.get("Physical Health").getAverageSentiment() < 0) {
            returnDoctor.add("You have discussed physical symptoms in the journal previously, you should speak to a doctor at your nearest convenience");
        } if (monthlyPoll.containsKey("Contraception") && monthlyPoll.get("Contraception").getAverageSentiment() < 0) {
            returnDoctor.add("You have mentioned that you are having troubles with your current contraception, you may want to speak to a doctor about alternatives");
        } if (monthlyPoll.containsKey("Sexual Function") && monthlyPoll.get("Sexual Function").getAverageSentiment() < 0) {
            returnDoctor.add("You have mentioned problems with your sexual experiences, if these persist you may want to consult a doctor");
        } if (returnDoctor.size()==0){
            returnDoctor.add("Everything seems to be healthy, keep journalling to ensure you stay on top of everything");
        }if(returnDoctor.size()==1){returnDoctor.add("");}

        returnThemes.addAll(topTwo);
        List<String> returnStr = new ArrayList<>();
        returnStr.addAll(returnThemes.subList(0, Math.min(2, returnThemes.size())));
        returnStr.addAll(returnDoctor.subList(0, Math.min(2, returnDoctor.size())));
        return returnStr;
    }
}