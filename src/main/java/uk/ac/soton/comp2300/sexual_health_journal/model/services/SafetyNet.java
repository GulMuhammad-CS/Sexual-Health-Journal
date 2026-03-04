package uk.ac.soton.comp2300.sexual_health_journal.model.services;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.regex.Pattern;

public class SafetyNet {

    private static final Map<String, Set<String>> TRIGGER_CATEGORIES = new HashMap<>();

    static {
        TRIGGER_CATEGORIES.put("SELF_HARM", new HashSet<>(Set.of(
                "suicide", "end my life", "kill myself", "cut myself", "harm myself", "I wish I didn't exist", "I want to cut myself"
        )));

        TRIGGER_CATEGORIES.put("ABUSE", new HashSet<>(Set.of(
                "abuse", "assault", "rape", "violated", "hit me", "beat me", "raped", "forced himself on me", "forced herself on me", "forced themselves on me"
        )));
        TRIGGER_CATEGORIES.put("MEDICAL", new  HashSet<>(Set.of(
                "bleeding severely", "heavy bleeding", "broken bones", "bleeding a lot", "bruises"
        )));
    }


    public String analyzeRisk(String text) {
        if (text == null || text.isBlank()) return null;

        String lowerText = text.toLowerCase();

        for (Map.Entry<String, Set<String>> entry : TRIGGER_CATEGORIES.entrySet()) {
            for (String trigger : entry.getValue()) {

                if (Pattern.compile("\\b" + Pattern.quote(trigger) + "\\b").matcher(lowerText).find()) {
                    return entry.getKey();
                }
            }
        }
        return null;
    }
}
