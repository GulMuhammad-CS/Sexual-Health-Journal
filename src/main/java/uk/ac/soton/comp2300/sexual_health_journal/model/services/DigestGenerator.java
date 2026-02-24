package uk.ac.soton.comp2300.sexual_health_journal.model.services;

import org.jspecify.annotations.NonNull;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.Digest;
import uk.ac.soton.comp2300.sexual_health_journal.model.data.Topic;

import java.util.*;
import java.util.stream.Collectors;

public class DigestGenerator {
    private final JournalProcessor jp = new JournalProcessor(); // created once

    private @NonNull List<Map<String, TopicAnalysis>> getFromDB() {
        List<Map<String, TopicAnalysis>> returnList = new ArrayList<>();
        returnList.add(jp.processContent("I had a fight with my partner over contraception"));
        returnList.add(jp.processContent("I saw a bird, fairly boring day."));
        returnList.add(jp.processContent("We decided to have sex without protection"));
        returnList.add(jp.processContent("I am pregnant and somewhat scared"));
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

        if (monthlyPoll.containsKey("Pregnancy & Fertility")) {
            returnDoctor.add("You have mentioned your pregnancy, you should speak to your doctor about the next appropriate steps");
        } if (monthlyPoll.containsKey("Physical Health") && monthlyPoll.get("Physical Health").getAverageSentiment() < 0) {
            returnDoctor.add("You have discussed physical symptoms in the journal previously, you should speak to a doctor at your nearest convenience");
        } if (monthlyPoll.containsKey("Contraception") && monthlyPoll.get("Contraception").getAverageSentiment() < 0) {
            returnDoctor.add("You have mentioned that you are having troubles with your current contraception, you may want to speak to a doctor about alternatives");
        } if (monthlyPoll.containsKey("Sexual Function") && monthlyPoll.get("Sexual Function").getAverageSentiment() < 0) {
            returnDoctor.add("You have mentioned problems with your sexual experiences, if these persist you may want to consult a doctor");
        } else {
            returnDoctor.add("Everything seems to be healthy, keep journalling to ensure you stay on top of everything");
        }

        returnThemes.addAll(topTwo);
        List<String> returnStr = new ArrayList<>();
        returnStr.addAll(returnThemes.subList(0, Math.min(2, returnThemes.size())));
        returnStr.addAll(returnDoctor.subList(0, Math.min(2, returnDoctor.size())));
        return returnStr;
    }
}