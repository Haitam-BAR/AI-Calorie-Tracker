/*
 * Projet : AI Calorie Tracker
 * Fichier : Food.java
 * Description : Modèle d'un aliment : valeurs nutritionnelles pour 100 g et portion de référence.
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
 */
package com.example.ai_tracker.models;

/**
 * Aliment de la base de données fictive.
 * Toutes les valeurs nutritionnelles sont exprimées pour 100 g,
 * ce qui permet de calculer n'importe quelle quantité par simple règle de trois.
 */
public class Food {

    private final int id;
    private final String name;
    private final String emoji;
    private final FoodCategory category;
    private final double caloriesPer100g;
    private final double proteinPer100g;
    private final double carbsPer100g;
    private final double fatPer100g;
    private final String servingLabel;   // ex : "1 medium"
    private final double servingGrams;   // poids de la portion de référence

    public Food(int id, String name, String emoji, FoodCategory category,
                double caloriesPer100g, double proteinPer100g, double carbsPer100g, double fatPer100g,
                String servingLabel, double servingGrams) {
        this.id = id;
        this.name = name;
        this.emoji = emoji;
        this.category = category;
        this.caloriesPer100g = caloriesPer100g;
        this.proteinPer100g = proteinPer100g;
        this.carbsPer100g = carbsPer100g;
        this.fatPer100g = fatPer100g;
        this.servingLabel = servingLabel;
        this.servingGrams = servingGrams;
    }

    // ---- Calculs pour une quantité donnée (en grammes) ----

    public double caloriesFor(double grams) { return caloriesPer100g * grams / 100.0; }

    public double proteinFor(double grams) { return proteinPer100g * grams / 100.0; }

    public double carbsFor(double grams) { return carbsPer100g * grams / 100.0; }

    public double fatFor(double grams) { return fatPer100g * grams / 100.0; }

    /** Nutriments pour une quantité donnée, regroupés dans un objet NutritionTotals. */
    public NutritionTotals nutritionFor(double grams) {
        return new NutritionTotals(caloriesFor(grams), proteinFor(grams), carbsFor(grams), fatFor(grams));
    }

    // ---- Accesseurs ----

    public int getId() { return id; }

    public String getName() { return name; }

    public String getEmoji() { return emoji; }

    public FoodCategory getCategory() { return category; }

    public double getCaloriesPer100g() { return caloriesPer100g; }

    public double getProteinPer100g() { return proteinPer100g; }

    public double getCarbsPer100g() { return carbsPer100g; }

    public double getFatPer100g() { return fatPer100g; }

    public String getServingLabel() { return servingLabel; }

    public double getServingGrams() { return servingGrams; }

    /** Utilisé par ArrayAdapter (filtre par défaut) et par les Spinners. */
    @Override
    public String toString() { return name; }
}
