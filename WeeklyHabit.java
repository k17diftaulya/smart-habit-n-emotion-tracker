package com.smarthabit.main.model;

import com.sun.source.tree.BreakTree;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;

public class WeeklyHabit extends Habit {
    private Set<DayOfWeek> targetDays;
    private Map<LocalDate,Boolean> weeklyComplemention;

    public WeeklyHabit(String name, String description, String category,
                       int difficultyLevel, Set<DayOfWeek> targetDays) {
        super(name, description, category, difficultyLevel);
        this.targetDays = new HashSet<>(targetDays);
        this.weeklyComplemention = new HashMap<>();
    }

    @Override
    public void markCompleted(LocalDate date) {
        if (targetDays.contains(date.getDayOfWeek())) {
            weeklyComplemention.put(date, true);
            totalCompletions++;
            updateStreak(checkWeeklyStreak());
        }
    }

    private boolean checkWeeklyStreak() {
        // check wheter all goals were achieved every day this week
        LocalDate now = LocalDate.now();
        LocalDate startOfWeek = now.with(DayOfWeek.MONDAY);

        for (DayOfWeek day : targetDays) {
            LocalDate targetDate = startOfWeek.with(day);
            if (targetDate.isBefore(now) || targetDate.isEqual(now)) {
                if (!weeklyComplemention.getOrDefault(targetDate, false)) {
                    return false;
                }
            }
        }

        return true;
    }

    @Override
    public double calculateProgress() {
        LocalDate now = LocalDate.now();
        LocalDate starOfWeek = now.with(DayOfWeek.MONDAY);
        int completedThisWeek = 0;
        int totalTargetsThisWeek = 0;

        for (DayOfWeek day : targetDays) {
            LocalDate targetDate = starOfWeek.with(day);
            if (!targetDate.isAfter(now)) {
                totalTargetsThisWeek++;
                if (weeklyComplemention.getOrDefault(targetDate, false)) {
                    completedThisWeek++;
                }
            }
        }

        return totalTargetsThisWeek > 0 ?
                ((double) completedThisWeek / totalTargetsThisWeek) * 100 : 0;
    }

    @Override
    public String getHabitType() {
        return "Weekly Habit";
    }

    public Set<DayOfWeek> getTargetDays() {
        return new HashSet<>(targetDays);
    }

    public boolean isTargetDay(DayOfWeek day) {
        return targetDays.contains(day);
    }
}
