package com.smarthabit.main.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EmotionRecord {
    private String recordId;
    private String userId;
    private LocalDateTime timestamp;
    private String primaryEmotion;
    private int intensity;
    private List<String> secondaryEmotion;
    private String trigger;
    private String notes;
    private List<String> tags;

    public EmotionRecord(String userId, String primaryEmotion, int intensity) {
        validateIntensity(intensity);

        this.recordId = "EMO_" + System.currentTimeMillis();
        this.userId = userId;
        this.timestamp = LocalDateTime.now();
        this.primaryEmotion = primaryEmotion;
        this.intensity = intensity;
        this.secondaryEmotion = new ArrayList<>();
        this.tags = new ArrayList<>();
    }

    public void validateIntensity(int intensity) {
        if (intensity < 1 || intensity > 10) {
            throw new IllegalArgumentException(("Intensity harus antara 1-10");
        }
    }

    public String getRecordId() {
        return recordId;
    }

    public String getUserId() {
        return userId;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getPrimaryEmotion() {
        return primaryEmotion;
    }

    public void setPrimaryEmotion(String emotion) {
        this.primaryEmotion = emotion;
    }

    public int getIntensity() {
        return intensity;
    }

    public void setIntensity(int intensity) {
        validateIntensity(intensity);
        this.intensity = intensity;
    }

    public List<String> getSecondaryEmotion() {
        return new ArrayList<>(secondaryEmotion);
    }
    public void addSecondaryEmotion(String emotion) {
        if (!secondaryEmotion.contains(emotion)) {
            secondaryEmotion.add(emotion);
        }
    }

    public String getTrigger() {
        return trigger;
    }

    public void setTrigger(String trigger) {
        this.trigger = trigger;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public List<String> getTags() {
        return new ArrayList<>(tags);
    }

    public void addTag(String tag) {
        if (!tags.contains(tag)) {
            tags.add(tag);
        }
    }

    public boolean isPositiveEmotion() {
        String[] positiveEmotions = {"happy", "joy", "excited", "grateful", "peaceful"};
        for (String emo : positiveEmotions) {
            if (primaryEmotion.toLowerCase().contains(emo)) {
                return true;
            }
        }
        return false
    }

    @Override
    public String toString() {
        return primaryEmotion + " (" + intensity + "/10) - " + timestamp.toLocalDate();
    }
}
