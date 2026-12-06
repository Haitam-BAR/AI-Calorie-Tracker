/*
 * Projet : AI Calorie Tracker
 * Fichier : UserProfile.java
 * Description : Profil utilisateur : informations personnelles, objectifs et préférences.
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
 */
package com.example.ai_tracker.models;

/**
 * Profil de l'utilisateur. Persisté via SharedPreferences par ProfileManager.
 */
public class UserProfile {

    private String name;
    private int age;
    private Gender gender;
    private double heightCm;
    private double weightKg;
    private double targetWeightKg;
    /** Poids au début de l'objectif actuel : sert à mesurer la progression réelle. */
    private double startWeightKg;
    private ActivityLevel activityLevel;
    private GoalType goalType;
    private NutritionGoal nutritionGoal;

    // Préférences
    private boolean autoCalories;
    private boolean showTips;
    private boolean reminderEnabled;
    private int reminderHour;
    private int reminderMinute;

    public UserProfile(String name, int age, Gender gender, double heightCm, double weightKg,
                       double targetWeightKg, ActivityLevel activityLevel, GoalType goalType,
                       NutritionGoal nutritionGoal) {
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.heightCm = heightCm;
        this.weightKg = weightKg;
        this.targetWeightKg = targetWeightKg;
        this.startWeightKg = weightKg;
        this.activityLevel = activityLevel;
        this.goalType = goalType;
        this.nutritionGoal = nutritionGoal;
        this.autoCalories = true;
        this.showTips = true;
        this.reminderEnabled = false;
        this.reminderHour = 12;
        this.reminderMinute = 30;
    }

    /** Initiales affichées dans l'avatar. */
    public String getInitials() {
        if (name == null || name.trim().isEmpty()) return "?";
        String[] parts = name.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length && sb.length() < 2; i++) {
            if (!parts[i].isEmpty()) sb.append(Character.toUpperCase(parts[i].charAt(0)));
        }
        return sb.toString();
    }

    /** Prénom, utilisé dans le message de bienvenue. */
    public String getFirstName() {
        if (name == null || name.trim().isEmpty()) return "";
        return name.trim().split("\\s+")[0];
    }

    public String getName() { return name; }

    public void setName(String name) { this.name = name; }

    public int getAge() { return age; }

    public void setAge(int age) { this.age = age; }

    public Gender getGender() { return gender; }

    public void setGender(Gender gender) { this.gender = gender; }

    public double getHeightCm() { return heightCm; }

    public void setHeightCm(double heightCm) { this.heightCm = heightCm; }

    public double getWeightKg() { return weightKg; }

    public void setWeightKg(double weightKg) { this.weightKg = weightKg; }

    public double getTargetWeightKg() { return targetWeightKg; }

    public void setTargetWeightKg(double targetWeightKg) { this.targetWeightKg = targetWeightKg; }

    public double getStartWeightKg() { return startWeightKg; }
    public void setStartWeightKg(double startWeightKg) { this.startWeightKg = startWeightKg; }
    public ActivityLevel getActivityLevel() { return activityLevel; }

    public void setActivityLevel(ActivityLevel activityLevel) { this.activityLevel = activityLevel; }

    public GoalType getGoalType() { return goalType; }

    public void setGoalType(GoalType goalType) { this.goalType = goalType; }

    public NutritionGoal getNutritionGoal() { return nutritionGoal; }

    public void setNutritionGoal(NutritionGoal nutritionGoal) { this.nutritionGoal = nutritionGoal; }

    public boolean isAutoCalories() { return autoCalories; }

    public void setAutoCalories(boolean autoCalories) { this.autoCalories = autoCalories; }

    public boolean isShowTips() { return showTips; }

    public void setShowTips(boolean showTips) { this.showTips = showTips; }

    public boolean isReminderEnabled() { return reminderEnabled; }

    public void setReminderEnabled(boolean reminderEnabled) { this.reminderEnabled = reminderEnabled; }

    public int getReminderHour() { return reminderHour; }

    public void setReminderHour(int reminderHour) { this.reminderHour = reminderHour; }

    public int getReminderMinute() { return reminderMinute; }

    public void setReminderMinute(int reminderMinute) { this.reminderMinute = reminderMinute; }
}
