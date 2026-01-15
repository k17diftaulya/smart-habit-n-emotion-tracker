package com.smarthabit.main.analyzer;

import com.smarthabit.main.model.DailyHabit;
import com.smarthabit.main.model.EmotionRecord;
import com.smarthabit.main.model.Habit;

import java.time.LocalDate;
import java.util.*;

public class CorrelationAnalyzer {
    public Map<String, Double> analyzeHabitEmotionCorrelation(List<Habit> habits, List<EmotionRecord> emotions, 
                                                              int daysToAnalyze) {
        Map<String, Double> correlations = new HashMap<>();
        LocalDate cutoffDate = LocalDate.now().minusDays(daysToAnalyze);
        
        for (Habit habit : habits) {
            if (!habit.isActive()) continue;

            // pisahkan hari dengan dan tanpa habit
            List<LocalDate> daysWithHabit = getDateWhenHabitCompleted(habit, cutoffDate);
            List<LocalDate> daysWithoutHabit = getDaysWithoutHabit(habit, cutoffDate, daysToAnalyze);

            // hitung rata-rata mood di kedua kelompok
            double avgMoodWithHabit = calculateAverageMoodForDays(daysWithHabit, emotions);
            double avgMoodWithoutHabit = calculateAverageMoodForDays(daysWithoutHabit, emotions);

            // hitung korelasi
            double correlation = avgMoodWithHabit - avgMoodWithoutHabit;
            double correlationPercentage = 0;

            if (avgMoodWithoutHabit > 0) {
                correlationPercentage = (correlation / avgMoodWithoutHabit) * 100;
            }

            correlations.put(habit.getName(), correlationPercentage);
        }
        return correlations;
    }
    
    private List<LocalDate> getDateWhenHabitCompleted(Habit habit, LocalDate cutoffDate) {
        // implementasi tergantung tipe habit
        List<LocalDate> days = new ArrayList<>();
        
        if (habit instanceof DailyHabit) {
            DailyHabit daily = (DailyHabit) habit;
            Map<LocalDate, Boolean> history = daily.getCompletionHistory();
            
            for (Map.Entry<LocalDate, Boolean> entry : history.entrySet()) {
                if (entry.getValue() && !entry.getKey().isBefore(cutoffDate)) {
                    days.add(entry.getKey());
                }
            }
        }
        
        // implementasi untuk weekly habit
        return days;
    }
    
    private List<LocalDate> getDaysWithoutHabit(Habit habit, LocalDate cutoffDate, int totalDays) {
        List<LocalDate> days = new ArrayList<>();
        List<LocalDate> daysWithHabit = getDateWhenHabitCompleted(habit, cutoffDate);
        
        for (int i = 0; i < totalDays; i++) {
            LocalDate date = LocalDate.now().minusDays(i);
            if (!daysWithHabit.contains(date) && !date.isBefore(cutoffDate)) {
                days.add(date);
            }
        }

        return days;
    }

    private double calculateAverageMoodForDays(List<LocalDate> days, List<EmotionRecord> emotion) {
        if (days.isEmpty()) return 0;

        double totalMood = 0;
        int count = 0;

        for (LocalDate day : days) {
            OptionalDouble dayMood = emotion.stream().filter(e -> e.getTimestamp().toLocalDate().
                    equals(day)).mapToInt(EmotionRecord::getIntensity).average();

            if (dayMood.isPresent()) {
                totalMood += dayMood.getAsDouble();
                count++;
            }
        }

        return count > 0 ? totalMood / count : 0;
    }

    public String generateCorrelationReport(Map<String, Double> correlations) {
        if (correlations.isEmpty()) {
            return "Belum ada data cukup untuk analisis korelasi";
        }

        StringBuilder report = new StringBuilder();
        report.append(" ANALISIS KORELASI HABIT-EMOSI");
        report.append("=".repeat(40)).append("\n");

        // sort by correlation strength
        correlations.entrySet().stream().sorted((e1, e2) ->
                Double.compare(Math.abs(e2.getValue()), Math.abs(e1.getValue()))).forEach(entry -> {
            String habitName = entry.getKey();
            double correlation = entry.getValue();
            String icon = correlation > 0 ? "naik" : "turun";
            String effect = correlation > 0 ? "MENINGKATKAN" : "MENURUNKAN";
            report.append(String.format("%s %s: %. 1f%%\n", icon, habitName, correlation));
            if (Math.abs(correlation) > 10) {
                report.append(String.format("  -> %s mood sebesar %. 1f%%\n", effect, Math.abs(correlation)));
            }
        });

        // cari habit dengan korelasi terkuat
        Map.Entry<String, Double> strongest = correlations.entrySet().stream().max((e1, e2) ->
                Double.compare(Math.abs(e1.getValue()), Math.abs(e2.getValue()))).orElse(null);
        if (strongest != null && Math.abs(strongest.getValue()) > 15) {
            report.append("\n LAMPUU REKOMENDASI UTAMA:\n");

            if (strongest.getValue() > 0) {
                report.append(String.format("Pertahankan habit '%s' karena sangat positif untuk mood-mu!", strongest.getKey()));
            } else {
                report.append(String.format("Pertimbangkan untuk mengatur '%s' karena berdampak negatif pada mood", strongest.getKey()));
            }
        }
        return report.toString();
    }
}
