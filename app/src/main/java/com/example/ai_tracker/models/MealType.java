/*
 * Projet : AI Calorie Tracker
 * Fichier : MealType.java
 * Description : Les quatre types de repas du journal alimentaire.
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
 */
package com.example.ai_tracker.models;

import com.example.ai_tracker.R;

/**
 * Type de repas. Chaque type est associé à un libellé, une icône vectorielle
 * et une couleur d'accent, afin de garder une identité visuelle cohérente.
 */
public enum MealType {
    BREAKFAST(R.string.meal_breakfast, R.drawable.ic_meal_breakfast, R.color.meal_breakfast, R.color.meal_breakfast_soft),
    LUNCH(R.string.meal_lunch, R.drawable.ic_meal_lunch, R.color.meal_lunch, R.color.meal_lunch_soft),
    DINNER(R.string.meal_dinner, R.drawable.ic_meal_dinner, R.color.meal_dinner, R.color.meal_dinner_soft),
    SNACKS(R.string.meal_snacks, R.drawable.ic_meal_snacks, R.color.meal_snacks, R.color.meal_snacks_soft);

    private final int labelRes;
    private final int iconRes;
    private final int colorRes;
    private final int softColorRes;

    MealType(int labelRes, int iconRes, int colorRes, int softColorRes) {
        this.labelRes = labelRes;
        this.iconRes = iconRes;
        this.colorRes = colorRes;
        this.softColorRes = softColorRes;
    }

    public int getLabelRes() { return labelRes; }

    public int getIconRes() { return iconRes; }

    public int getColorRes() { return colorRes; }

    public int getSoftColorRes() { return softColorRes; }

    /** Conversion sûre depuis une chaîne (Intent extra, JSON). */
    public static MealType fromName(String name, MealType fallback) {
        if (name == null) return fallback;
        try {
            return MealType.valueOf(name);
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }

    /** Repas suggéré selon l'heure de la journée. */
    public static MealType suggestForHour(int hour) {
        if (hour < 11) return BREAKFAST;
        if (hour < 15) return LUNCH;
        if (hour < 18) return SNACKS;
        return DINNER;
    }
}
