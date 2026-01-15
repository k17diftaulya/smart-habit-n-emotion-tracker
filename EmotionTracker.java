package com.smarthabit.main.service;

import com.smarthabit.main.model.EmotionRecord;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class EmotionTracker {
    private List<EmotionRecord> emotionRecords;
    private String userId;

    public EmotionTracker(String userId) {
        this.userId = userId;
        this.emotionRecords = new ArrayList<>();
    }

    public EmotionRecord logEmotion(String primaryEmotion, int intensity, String notes) {
        EmotionRecord record = new EmotionRecord(userId, primaryEmotion, intensity);
        record.setNotes(notes);
        emotionRecords.add(record);
        return record;
    }

    public EmotionRecord logEmotionWithDetails(String primaryEmotion, int intensity,
                                               List<String> secondaryEmotions, String trigger,
                                               String notes, List<String> tags) {
        EmotionRecord record = new EmotionRecord(userId, primaryEmotion,intensity);
        secondaryEmotions.forEach(record::addSecondaryEmotion);
        record.setTrigger(trigger);
        record.setNotes(notes);
        tags.forEach(record::addTag);
        emotionRecords.add(record);
        return record;
    }

    public double getAverageMoodLastNDays(int days) {
        LocalDate cutoffDate = LocalDate.now().minusDays(days);
        return emotionRecords.stream().filter(r -> r.getTimestamp().toLocalDate().isAfter(cutoffDate)).
                mapToInt(EmotionRecord::getIntensity).average().orElse(0.0);
    }

    public Map<String, Integer> getEmotionFrequency(int days) {
        LocalDate cutoffDate = LocalDate.now().minusDays(days);
        Map<String, Integer> frequency = new HashMap<>();

        emotionRecords.stream().filter(r -> r.getTimestamp().toLocalDate().isAfter(cutoffDate)).
                forEach(r -> {
                    String emotion = r.getPrimaryEmotion();
                    frequency.put(emotion, frequency.getOrDefault(emotion, 0) + 1);
                });
        return frequency;
    }

    public String gerDominantEmotionThisWeek() {
        Map<String, Integer> weeklyFrequency = getEmotionFrequency(7);
        return weeklyFrequency.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse("No data");
    }

    public List<EmotionRecord> getEmotionByDate(LocalDate date) {
        return emotionRecords.stream().filter(r -> r.getTimestamp().toLocalDate().equals(date)).
                collect(java.util.stream.Collectors.toList());
    }

    public List<EmotionRecord> getRecentEmotion(int count) {
        return emotionRecords.stream().sorted((r1, r2) -> r2.getTimestamp().compareTo(r1.getTimestamp())).
                limit(count).collect(java.util.stream.Collectors.toList());
    }
}
