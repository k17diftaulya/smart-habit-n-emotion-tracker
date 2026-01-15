package com.smarthabit.main.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public abstract class Habit {
    protected String habitId;
    protected String name;
    protected String description;
    protected String category;
    protected LocalDate startDate;
    protected int streakCount;
    protected int totalCompletions;
    protected boolean isActive;
    protected int difficultyLevel; // 1-5

    // constructor
    public Habit(String name, String description, String category, int difficultyLevel) {
        this.habitId = "HABIT_" + System.currentTimeMillis();
        this.name = name;
        this.description = description;
        this.category = category;
        this.startDate = LocalDate.now();
        this.streakCount = 0;
        this.totalCompletions = 0;
        this.isActive = true;
        setDifficultyLevel(difficultyLevel);
    }

    // abstract
    public abstract void markCompleted(LocalDate date);
    public abstract double calculateProgress();
    public abstract String getHabitType();

    public void updateStreak(boolean completedToday) {
        if (completedToday) {
            streakCount++;
        } else {
            streakCount = 0;
        }
    }

    public long getDaySinceStart() {
        return ChronoUnit.DAYS.between(startDate, LocalDate.now());
    }

    public double getSuccessRate() {
        if (getDaySinceStart() == 0) {
            return 0;
        }

        return (double) totalCompletions / getDaySinceStart() * 100;
    }

    // getter n setter


    public String getHabitId() {
        return habitId;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getDifficultyLevel() {
        return difficultyLevel;
    }

    public void setDifficultyLevel(int level) {
        if (level < 1 || level > 5) {
            throw new IllegalArgumentException("Diffuclty level harus 1-5");
        }
        this.difficultyLevel = level;
    }

    public int getStreakCount() {
        return streakCount;
    }

    public int getTotalCompletions() {
        return totalCompletions;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    @Override
    public String toString() {
        return name + " (" + getHabitType() + ") - Streak: " + streakCount + " hari";
    }
}
