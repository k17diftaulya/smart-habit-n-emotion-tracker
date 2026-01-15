package com.smarthabit.main.service;
import com.smarthabit.main.model.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.*;
import java.util.stream.Collectors;

public class HabitTracker {
    private Map<String, Habit> habits;
    private String userId;

    public HabitTracker(String userId) {
        this.userId = userId;
        this.habits = new HashMap<>();
    }

    public Habit createHabit(String name, String description, String category, int difficultyLevel, String type, Object... params) {
        Habit habit;

        switch (type.toLowerCase()) {
            case "daily":
                int targetPerDay = params.length > 0 ? (int) params[0] : 1;
                habit = new DailyHabit(name, description, category, difficultyLevel, targetPerDay);
                break;
            case "weekly":
                @SuppressWarnings("unchecked");
                Set<DayOfWeek> days = params.length > 0 ? (Set<DayOfWeek>) params[0] :
                        new HashSet<>(Arrays.asList(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY));
                habit = new WeeklyHabit(name, description, category, difficultyLevel, days);
                break;
            default:
                throw new IllegalArgumentException("Tipe habit tidak valid: " + type);
        }

        habits.put(habit.getHabitId(), habit);
        return habit;
    }

    public void markHabitCompleted(String habitId, LocalDate date) {
        Habit habit = habits.get(habitId);
        if (habit != null && habit.isActive()) {
            habit.markCompleted(date);
        }
    }

    public List<Habit> getActifveHabits() {
        return habits.values().stream().filter(Habit::isActive).
                collect(java.util.stream.Collectors.toList());
    }

    public List<Habit> getHabitsByCategory(String category) {
        return habits.values().stream()
                .filter(h -> h.isActive() && h.getCategory().equalsIgnoreCase(category))
                .collect(java.util.stream.Collectors.toList());    }

    public double getOveralProgress() {
        if (habits.isEmpty()) return  0;

        double totalProgress = getActifveHabits().stream().mapToDouble(Habit::calculateProgress).sum();
        return totalProgress / getActifveHabits().size();
    }

    public Habit getLongestStreakHabit() {
        return habits.values().stream().filter(Habit::isActive).max(Comparator.comparing(Habit::getStreakCount)).orElse(null);
    }

    public String getHabitStatus(String habitId) {
        Habit habit = habits.get(habitId);
        if (habit == null) return "Habit tidak ditemukan";
        if (habit instanceof DailyHabit) {
            DailyHabit daily = (DailyHabit) habit;
            return "Harian - Target: " + daily.getTargetPerDay() + "/hari";
        } else if (habit instanceof WeeklyHabit) {
            WeeklyHabit weekly = (WeeklyHabit) habit;
            return "Mingguan - Hari target: " + weekly.getTargetDays().size() + "hari/monggu";
        }

        return "Status: " + habit.calculateProgress() + "%";
    }
}
