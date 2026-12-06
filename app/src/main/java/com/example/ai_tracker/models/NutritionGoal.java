/*
 * Projet : AI Calorie Tracker
 * Fichier : NutritionGoal.java
 * Description : Objectifs nutritionnels quotidiens (calories et macronutriments).
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
 */
package com.example.ai_tracker.models;

/** Objectifs quotidiens : calories et grammes de chaque macronutriment. */
public class NutritionGoal {

    private int calories;
    private int proteinGrams;
    private int carbsGrams;
    private int fatGrams;

    public NutritionGoal(int calories, int proteinGrams, int carbsGrams, int fatGrams) {
        this.calories = calories;
        this.proteinGrams = proteinGrams;
        this.carbsGrams = carbsGrams;
        this.fatGrams = fatGrams;
    }

    public int getCalories() { return calories; }

    public void setCalories(int calories) { this.calories = calories; }

    public int getProteinGrams() { return proteinGrams; }

    public void setProteinGrams(int proteinGrams) { this.proteinGrams = proteinGrams; }

    public int getCarbsGrams() { return carbsGrams; }

    public void setCarbsGrams(int carbsGrams) { this.carbsGrams = carbsGrams; }

    public int getFatGrams() { return fatGrams; }

    public void setFatGrams(int fatGrams) { this.fatGrams = fatGrams; }
}
