package com.smarthabit.main.analyzer;

import com.smarthabit.main.model.EmotionRecord;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;

public class PatternDetector {
    public String detectWeeklyPattern(List<EmotionRecord> emotions) {
        if (emotions.size() < 7) return "Data kurang untuk analisis pola mingguan";

        Map<DayOfWeek, Double> dayAverages = new HashMap<>();
        for (DayOfWeek day : DayOfWeek.values()) {
            final DayOfWeek currentDay = day;
            double avg = emotions.stream().filter(e -> e.getTimestamp().getDayOfWeek() == currentDay).
                    mapToInt(EmotionRecord::getIntensity).average().orElse(0);
            dayAverages.put(day, avg);
        }

        // cari hari dengan mood terbaik dan terburuk
        DayOfWeek bestday = dayAverages.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(DayOfWeek.MONDAY);
        DayOfWeek worstday = dayAverages.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(DayOfWeek.MONDAY);

        return String.format("Pola Mingguan: Mood terbaik di %s (%.1f/10), terendah di %s (%.1f/10)",
                translateDay(bestday), dayAverages.get(bestday), translateDay(worstday), dayAverages.get(worstday));
    }

    public String detectHabitPattern(Map<LocalDate, Boolean> habitHistory, List<EmotionRecord> emotions) {
        // analisis apakah ada pola emosi setelah melakukan/menghindari habit
        List<Double> moodAfterCompletion = new ArrayList<>();
        List<Double> moodAfterSkip = new ArrayList<>();

        for (Map.Entry<LocalDate, Boolean> entry : habitHistory.entrySet()) {
            LocalDate habitDate = entry.getKey();
            LocalDate nextDay = habitDate.plusDays(1);

            OptionalDouble nextDayMood = emotions.stream().filter(e -> e.getTimestamp().toLocalDate().
                    equals(nextDay)).mapToInt(EmotionRecord::getIntensity).average();

            if (nextDayMood.isPresent()) {
                if (entry.getValue()) {
                    moodAfterCompletion.add(nextDayMood.getAsDouble());
                } else {
                    moodAfterSkip.add(nextDayMood.getAsDouble());
                }
            }
        }

        if (moodAfterCompletion.isEmpty() || moodAfterSkip.isEmpty()) {
            return "Data Tidak cukup untuk dianalisis pola habit.";
        }

        double avgAfterComplete = moodAfterCompletion.stream().mapToDouble(d -> d).average().orElse(0);
        double avgAfterSkip = moodAfterSkip.stream().mapToDouble(d -> d).average().orElse(0);
        double difference = avgAfterComplete - avgAfterSkip;

        if (difference > 1.0) {
            return String.format("Habit ini meningkatkan mood hari berikutnya sebesar %.1f poin", difference);
        } else if (difference < -1.0) {
            return String.format("Melewatkan habit ini menurunkan mood sebesar %.1f poin", Math.abs(difference));
        } else {
            return "Tidak ada pengaruh signifikan pada mood hari berikutnya";
        }
    }

    private String translateDay(DayOfWeek day) {
        switch (day) {
            case MONDAY:
                return "Senin";
            case TUESDAY:
                return "Selasa";
            case WEDNESDAY:
                return "Rabu";
            case THURSDAY:
                return "Kamis";
            case FRIDAY:
                return "Jumat";
            case SATURDAY:
                return "Sabtu";
            case SUNDAY:
                return "Minggu";
            default:
                return "Hari";
        }
    }
}
