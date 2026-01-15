package com.smarthabit.main.model;

import java.time.LocalDate;

public class Achievement {
    private String achievementId;
    private String title;
    private String description;
    private String icon;
    private LocalDate achievedDate;
    private int points;
    private AchievementType type;

    public enum AchievementType {
        STREAK_BASED, GOAL_BASED, MILESTONE, SPECIAL
    }

    public Achievement(String title, String description, int points, AchievementType type) {
        this.achievementId = "ACH_" + System.currentTimeMillis();
        this.title = title;
        this.description = description;
        this.points = points;
        this.type = type;
        this.achievedDate = LocalDate.now();
        this.icon = generateIcon();
    }

    private String generateIcon() {
        switch (type) {
            case STREAK_BASED: return  "🔥";
            case GOAL_BASED: return "🎯";
            case MILESTONE: return  "🏆";
            case SPECIAL: return "⭐";
            default: return "🏅";
        }
    }

    public String getAchievementId() {
        return achievementId;
    }

    public String getDescription() {
        return description;
    }

    public String getTitle() {
        return title;
    }

    public String getIcon() {
        return icon;
    }

    public LocalDate getAchievedDate() {
        return achievedDate;
    }

    public int getPoints() {
        return points;
    }

    public AchievementType getType() {
        return type;
    }

    @Override
    public String toString() {
        return icon + " " + title + ": " + description + " (+" + points + ")";
    }
}
