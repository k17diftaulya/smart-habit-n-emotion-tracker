package com.smarthabit.main.model;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class DailyHabit extends Habit {
    private Map<LocalDate, Boolean> completionHistory;
    private int targetPerDay;

    public DailyHabit(String name, String description, String category,
                      int difficultyLevel, int targetPerDay) {
        super(name, description, category, difficultyLevel);
        this.targetPerDay = targetPerDay;
        this.completionHistory = new HashMap<>();
    }

    @Override
    public void markCompleted(LocalDate date) {
        completionHistory.put(date, true);
        totalCompletions++;
        updateStreak(true);
    }

    @Override
    public double calculateProgress() {
        LocalDate today = LocalDate.now();
        boolean completedToday = completionHistory.getOrDefault(today, false);

        if (targetPerDay == 1) {
            return   completedToday ? 100.0 : 0.0;
        } else {
            // for habit with target > 1 per day
            // for example: minum 8 gelas air
            int todayCount = getTodayCompletionCount();
            return ((double) todayCount / targetPerDay) * 100;
        }
    }

    private int getTodayCompletionCount() {
        // implementation for multiplehabit per day
        return completionHistory.containsKey(LocalDate.now()) ? 1 : 0;
    }

    @Override
    public String getHabitType() {
        return "Daily Habit";
    }

    public int getCompletionCountForDate(LocalDate date) {
        return completionHistory.containsKey(date) ? 1 : 0;
    }

    public Map<LocalDate, Boolean> getCompletionHistory() {
        return new HashMap<>(completionHistory);
    }

    public int getTargetPerDay() {
        return targetPerDay;
    }
}
