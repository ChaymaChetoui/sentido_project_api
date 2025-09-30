package com.gestion.sentidoh.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.gestion.sentidoh.repository.AspectSentimentRepository;

@Service
public class AspectSentimentService {

    @Autowired
    private AspectSentimentRepository repository;

    public Map<String, Map<String, Long>> getStatsPerAspect() {
        List<Map<String, Object>> rawStats = repository.countSentimentsByAspect();
        Map<String, Map<String, Long>> stats = new HashMap<>();

        for (Map<String, Object> row : rawStats) {
            String aspect = (String) row.get("aspect");
            String sentiment = (String) row.get("sentiment");
            Long count = (Long) row.get("count");

            stats.putIfAbsent(aspect, new HashMap<>());
            Map<String, Long> sentimentMap = stats.get(aspect);
            sentimentMap.put(sentiment.toLowerCase(), count);
        }

        // Ajouter 0 pour les sentiments manquants
        stats.forEach((aspect, sentimentMap) -> {
            sentimentMap.putIfAbsent("positive", 0L);
            sentimentMap.putIfAbsent("neutral", 0L);
            sentimentMap.putIfAbsent("negative", 0L);
        });

        return stats;
    }
}
