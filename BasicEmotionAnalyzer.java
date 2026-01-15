package com.smarthabit.main.analyzer;

import com.smarthabit.main.model.EmotionRecord;

import javax.swing.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BasicEmotionAnalyzer implements EmotionAnalyzer {
    @Override
    public String analyzerPattern(List<EmotionRecord> records) {
        if (records.isEmpty()) return "Data tidak cukup untuk analisis";

        // analisis sederhana: cari pola hari dan waktu
        Map<String, Integer> dayCount = new HashMap<>();
        Map<Integer, Integer> hourCount = new HashMap<>();

        for (EmotionRecord record : records) {
            String day = record.getTimestamp().getDayOfWeek().toString();
            int hour = record.getTimestamp().getHour();
            dayCount.put(day, dayCount.getOrDefault(day, 0 ) + 1);
            hourCount.put(hour, hourCount.getOrDefault(hour, 0) + 1);
        }

        // cari hari dengan emosi terbanyak
        String mostFrequentDay = dayCount.entrySet().stream().max(Map.Entry.comparingByValue()).
                map(Map.Entry::getKey).orElse("Unknown");

        // cari jam dengan emosi terbanyak
        int mostFrequentHour = hourCount.entrySet().stream().max(Map.Entry.comparingByValue()).
                map(Map.Entry::getKey).orElse(12);

        return String.format("Pola: Paling sering mencatat emosi pada %s sekitar jam %d:00", mostFrequentDay, mostFrequentHour);
    }

    @Override
    public double calculateStabilityScore(List<EmotionRecord> records) {
        if (records.size() < 2) return 0;

        // htiung avriasi intens
        double mean = records.stream().mapToInt(EmotionRecord::getIntensity).average().orElse(0);
        double variance = records.stream().mapToDouble(r -> Math.pow(r.getIntensity() - mean, 2)).sum() / records.size();

        // convert to stability score (1-100); semakin kecil variance, semakin tinggi stability
        double stability = 100 - (variance * 10);
        return Math.max(0, Math.min(100, stability));
    }

    @Override
    public String generateInsights(List<EmotionRecord> records) {
        if (records.isEmpty()) return "Belum ada data emosi yang tercatat";

        long positiveCount = records.stream().filter(EmotionRecord::isPositiveEmotion).count();
        double positivePercentage = (double) positiveCount / records.size() * 100;
        double avgIntensity = records.stream().mapToInt(EmotionRecord::getIntensity).average().orElse(0);
        StringBuilder insight = new StringBuilder();
        insight.append("📊 INSIGHT EMOSI:\n");
        insight.append(String.format("- Emosi positif: %.1f%% dari total\n", positivePercentage));
        insight.append(String.format("- Rata-rata intensitas: %,1f/10\n", avgIntensity));

        if (positivePercentage > 70) {
            insight.append("- 🎉 Kamu cenderung optimis dan positif!");
        } else if (positivePercentage < 30) {
            insight.append("- 🤔 Mungkin perlu lebih banyak aktivitas yang menyenangkan");

        } else {
            insight.append("- ⚖️ Emosi kamu cukup seimbang antara positif dan negatif");
        }

        return insight.toString();
    }
}
