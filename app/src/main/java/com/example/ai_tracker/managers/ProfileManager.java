/*
 * Projet : AI Calorie Tracker
 * Fichier : ProfileManager.java
 * Description : Lecture et enregistrement du profil utilisateur avec SharedPreferences.
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
 */
package com.example.ai_tracker.managers;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.ai_tracker.models.ActivityLevel;
import com.example.ai_tracker.models.Gender;
import com.example.ai_tracker.models.GoalType;
import com.example.ai_tracker.models.NutritionGoal;
import com.example.ai_tracker.models.UserProfile;
import com.example.ai_tracker.utils.Constants;
import com.example.ai_tracker.utils.NutritionCalculator;

/**
 * Persistance du profil (préférences simples) via SharedPreferences.
 * Le profil est mis en cache en mémoire : toutes les activités partagent la même instance.
 */
public final class ProfileManager {

    private static final String K_NAME = "name";
    private static final String K_AGE = "age";
    private static final String K_GENDER = "gender";
    private static final String K_HEIGHT = "height";
    private static final String K_WEIGHT = "weight";
    private static final String K_TARGET = "target_weight";
    private static final String K_START = "start_weight";
    private static final String K_ACTIVITY = "activity";
    private static final String K_GOAL = "goal";
    private static final String K_CAL = "goal_calories";
    private static final String K_PROTEIN = "goal_protein";
    private static final String K_CARBS = "goal_carbs";
    private static final String K_FAT = "goal_fat";
    private static final String K_AUTO = "auto_calories";
    private static final String K_TIPS = "show_tips";
    private static final String K_REMINDER = "reminder_enabled";
    private static final String K_REMINDER_H = "reminder_hour";
    private static final String K_REMINDER_M = "reminder_minute";

    private static ProfileManager instance;

    private final SharedPreferences prefs;
    private UserProfile profile;

    private ProfileManager(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(Constants.PREFS_PROFILE, Context.MODE_PRIVATE);
        profile = load();
    }

    public static synchronized ProfileManager getInstance(Context context) {
        if (instance == null) instance = new ProfileManager(context);
        return instance;
    }

    public UserProfile getProfile() {
        return profile;
    }

    /** Raccourci : objectif calorique quotidien actuel. */
    public int getCalorieGoal() {
        return profile.getNutritionGoal().getCalories();
    }

    /** Profil de démonstration utilisé au premier lancement. */
    public static UserProfile createDefaultProfile() {
        UserProfile p = new UserProfile("Sara Benali", 22, Gender.FEMALE, 165, 68, 62,
                ActivityLevel.MODERATE, GoalType.WEIGHT_LOSS, null);
        p.setNutritionGoal(NutritionCalculator.recommendedGoal(p));
        p.setStartWeightKg(71);   // démo : objectif commencé à 71 kg, 3 kg déjà perdus
        return p;
    }

    private UserProfile load() {
        if (!prefs.contains(K_NAME)) {
            UserProfile p = createDefaultProfile();
            save(p);
            return p;
        }
        UserProfile d = createDefaultProfile();
        UserProfile p = new UserProfile(
                prefs.getString(K_NAME, d.getName()),
                prefs.getInt(K_AGE, d.getAge()),
                safeEnum(Gender.class, prefs.getString(K_GENDER, null), d.getGender()),
                prefs.getFloat(K_HEIGHT, (float) d.getHeightCm()),
                prefs.getFloat(K_WEIGHT, (float) d.getWeightKg()),
                prefs.getFloat(K_TARGET, (float) d.getTargetWeightKg()),
                safeEnum(ActivityLevel.class, prefs.getString(K_ACTIVITY, null), d.getActivityLevel()),
                safeEnum(GoalType.class, prefs.getString(K_GOAL, null), d.getGoalType()),
                new NutritionGoal(
                        prefs.getInt(K_CAL, d.getNutritionGoal().getCalories()),
                        prefs.getInt(K_PROTEIN, d.getNutritionGoal().getProteinGrams()),
                        prefs.getInt(K_CARBS, d.getNutritionGoal().getCarbsGrams()),
                        prefs.getInt(K_FAT, d.getNutritionGoal().getFatGrams())));
        p.setStartWeightKg(prefs.getFloat(K_START, (float) p.getWeightKg()));
        p.setAutoCalories(prefs.getBoolean(K_AUTO, true));
        p.setShowTips(prefs.getBoolean(K_TIPS, true));
        p.setReminderEnabled(prefs.getBoolean(K_REMINDER, false));
        p.setReminderHour(prefs.getInt(K_REMINDER_H, 12));
        p.setReminderMinute(prefs.getInt(K_REMINDER_M, 30));
        return p;
    }

    /** Enregistre le profil et met à jour le cache partagé. */
    public void save(UserProfile p) {
        NutritionGoal g = p.getNutritionGoal();
        prefs.edit()
                .putString(K_NAME, p.getName())
                .putInt(K_AGE, p.getAge())
                .putString(K_GENDER, p.getGender().name())
                .putFloat(K_HEIGHT, (float) p.getHeightCm())
                .putFloat(K_WEIGHT, (float) p.getWeightKg())
                .putFloat(K_TARGET, (float) p.getTargetWeightKg())
                .putFloat(K_START, (float) p.getStartWeightKg())
                .putString(K_ACTIVITY, p.getActivityLevel().name())
                .putString(K_GOAL, p.getGoalType().name())
                .putInt(K_CAL, g.getCalories())
                .putInt(K_PROTEIN, g.getProteinGrams())
                .putInt(K_CARBS, g.getCarbsGrams())
                .putInt(K_FAT, g.getFatGrams())
                .putBoolean(K_AUTO, p.isAutoCalories())
                .putBoolean(K_TIPS, p.isShowTips())
                .putBoolean(K_REMINDER, p.isReminderEnabled())
                .putInt(K_REMINDER_H, p.getReminderHour())
                .putInt(K_REMINDER_M, p.getReminderMinute())
                .apply();
        profile = p;
    }

    /** Réinitialise le profil de démonstration. */
    public void reset() {
        prefs.edit().clear().apply();
        save(createDefaultProfile());
    }

    private static <E extends Enum<E>> E safeEnum(Class<E> type, String name, E fallback) {
        if (name == null) return fallback;
        try {
            return Enum.valueOf(type, name);
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }
}
