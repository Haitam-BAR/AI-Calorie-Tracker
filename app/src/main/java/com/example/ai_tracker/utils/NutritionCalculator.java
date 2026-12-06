/*
 * Projet : AI Calorie Tracker
 * Fichier : NutritionCalculator.java
 * Description : Calculs nutritionnels purs : BMR, TDEE, objectifs, IMC et progression.
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
 */
package com.example.ai_tracker.utils;

import com.example.ai_tracker.R;
import com.example.ai_tracker.models.ActivityLevel;
import com.example.ai_tracker.models.Gender;
import com.example.ai_tracker.models.GoalType;
import com.example.ai_tracker.models.NutritionGoal;
import com.example.ai_tracker.models.NutritionTotals;
import com.example.ai_tracker.models.UserProfile;

/**
 * Logique de calcul indépendante de l'interface (testable en JUnit).
 * Aucune valeur aléatoire : tous les résultats sont déterministes.
 */
public final class NutritionCalculator {

    /** Un jour est "réussi" si la consommation est comprise entre 85 % et 105 % de l'objectif. */
    public static final double GOAL_MIN_RATIO = 0.85;
    public static final double GOAL_MAX_RATIO = 1.05;

    public static final int MIN_CALORIES = 1200;
    private static final double FAT_ENERGY_SHARE = 0.27;

    private NutritionCalculator() { }

    /** Métabolisme de base — formule de Mifflin-St Jeor. */
    public static double bmr(Gender gender, double weightKg, double heightCm, int age) {
        double base = 10 * weightKg + 6.25 * heightCm - 5 * age;
        return gender == Gender.MALE ? base + 5 : base - 161;
    }

    /** Dépense énergétique totale quotidienne. */
    public static double tdee(Gender gender, double weightKg, double heightCm, int age, ActivityLevel level) {
        return bmr(gender, weightKg, heightCm, age) * level.getMultiplier();
    }

    /** Objectif calorique recommandé, arrondi à la dizaine, jamais sous 1200 kcal. */
    public static int recommendedCalories(Gender gender, double weightKg, double heightCm, int age,
                                          ActivityLevel level, GoalType goal) {
        double value = tdee(gender, weightKg, heightCm, age, level) + goal.getCalorieAdjustment();
        int rounded = (int) (Math.round(value / 10.0) * 10);
        return Math.max(MIN_CALORIES, rounded);
    }

    public static int recommendedCalories(UserProfile p) {
        return recommendedCalories(p.getGender(), p.getWeightKg(), p.getHeightCm(), p.getAge(),
                p.getActivityLevel(), p.getGoalType());
    }

    /**
     * Répartition des macronutriments pour un objectif calorique :
     * protéines selon le poids et l'objectif, lipides = 27 % de l'énergie,
     * glucides = énergie restante.
     */
    public static NutritionGoal macrosFor(int calories, double weightKg, GoalType goal) {
        int protein = (int) Math.round(weightKg * goal.getProteinPerKg());
        // Les protéines ne dépassent pas 35 % de l'énergie totale
        protein = Math.min(protein, (int) Math.round(calories * 0.35 / 4));
        int fat = (int) Math.round(calories * FAT_ENERGY_SHARE / 9);
        int carbs = (int) Math.round((calories - protein * 4 - fat * 9) / 4.0);
        return new NutritionGoal(calories, protein, Math.max(0, carbs), fat);
    }

    public static NutritionGoal recommendedGoal(UserProfile p) {
        return macrosFor(recommendedCalories(p), p.getWeightKg(), p.getGoalType());
    }

    /** Indice de masse corporelle. */
    /**
     * Progression réelle vers le poids cible (0 à 1) :
     * (départ - actuel) / (départ - cible). Fonctionne pour la perte comme pour la prise de poids.
     */
    public static float weightProgress(double start, double current, double target) {
        double total = start - target;
        if (Math.abs(total) < 0.05) return Math.abs(current - target) < 0.1 ? 1f : 0f;
        double done = (start - current) / total;
        return (float) Math.max(0, Math.min(1, done));
    }

    public static double bmi(double weightKg, double heightCm) {
        if (heightCm <= 0) return 0;
        double m = heightCm / 100.0;
        return weightKg / (m * m);
    }

    public static int bmiCategoryRes(double bmi) {
        if (bmi < 18.5) return R.string.bmi_underweight;
        if (bmi < 25) return R.string.bmi_normal;
        if (bmi < 30) return R.string.bmi_overweight;
        return R.string.bmi_obese;
    }

    /** Fraction consommée de l'objectif (peut dépasser 1). */
    public static float progress(double consumed, double goal) {
        if (goal <= 0) return 0f;
        return (float) (consumed / goal);
    }

    public static boolean isGoalAchieved(double consumed, int goal) {
        if (goal <= 0 || consumed <= 0) return false;
        double ratio = consumed / goal;
        return ratio >= GOAL_MIN_RATIO && ratio <= GOAL_MAX_RATIO;
    }

    public static boolean isOverGoal(double consumed, int goal) {
        return goal > 0 && consumed > goal * GOAL_MAX_RATIO;
    }

    /**
     * Pourcentage de l'énergie apportée par chaque macronutriment
     * {protéines, glucides, lipides}. La somme vaut 100 (ou 0 si vide).
     */
    public static int[] macroEnergySplit(NutritionTotals t) {
        double p = t.getProtein() * 4, c = t.getCarbs() * 4, f = t.getFat() * 9;
        double total = p + c + f;
        if (total <= 0) return new int[]{0, 0, 0};
        int pp = (int) Math.round(p * 100 / total);
        int cp = (int) Math.round(c * 100 / total);
        int fp = 100 - pp - cp;
        return new int[]{pp, cp, fp};
    }
}
