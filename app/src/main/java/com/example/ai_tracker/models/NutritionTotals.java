/*
 * Projet : AI Calorie Tracker
 * Fichier : NutritionTotals.java
 * Description : Totaux nutritionnels (calories et macronutriments) d'un ensemble d'aliments.
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
 */
package com.example.ai_tracker.models;

/**
 * Regroupe calories, protéines, glucides et lipides.
 * Utilisé pour une entrée, un repas ou une journée complète.
 */
public class NutritionTotals {

    private double calories;
    private double protein;
    private double carbs;
    private double fat;

    public NutritionTotals() {
        this(0, 0, 0, 0);
    }

    public NutritionTotals(double calories, double protein, double carbs, double fat) {
        this.calories = calories;
        this.protein = protein;
        this.carbs = carbs;
        this.fat = fat;
    }

    /** Ajoute les valeurs d'un autre total (somme cumulative). */
    public void add(NutritionTotals other) {
        calories += other.calories;
        protein += other.protein;
        carbs += other.carbs;
        fat += other.fat;
    }

    public double getCalories() { return calories; }

    public double getProtein() { return protein; }

    public double getCarbs() { return carbs; }

    public double getFat() { return fat; }

    /** Énergie apportée par les macronutriments (4/4/9 kcal par gramme). */
    public double getMacroCalories() {
        return protein * 4 + carbs * 4 + fat * 9;
    }

    public boolean isEmpty() {
        return calories <= 0.0001;
    }
}
