/*
 * Projet : AI Calorie Tracker
 * Fichier : Food.java
 * Description : Un aliment et ses valeurs nutritionnelles.
 * Responsable : Haitam Barchichou
 */
package com.example.ai_tracker.models;

/** Un aliment. Les valeurs nutritionnelles sont données pour 100 g. */
public class Food {

    private final int id;
    private final String name;
    private final String emoji;
    private final String category;
    private final double calories;
    private final double protein;
    private final double carbs;
    private final double fat;
    private final int servingGrams;   // poids d'une portion normale

    public Food(int id, String name, String emoji, String category, double calories,
                double protein, double carbs, double fat, int servingGrams) {
        this.id = id;
        this.name = name;
        this.emoji = emoji;
        this.category = category;
        this.calories = calories;
        this.protein = protein;
        this.carbs = carbs;
        this.fat = fat;
        this.servingGrams = servingGrams;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmoji() { return emoji; }
    public String getCategory() { return category; }
    public int getServingGrams() { return servingGrams; }

    // Règle de trois : valeur pour 100 g x quantité / 100
    public int getCalories(int grams) { return (int) Math.round(calories * grams / 100); }
    public int getProtein(int grams) { return (int) Math.round(protein * grams / 100); }
    public int getCarbs(int grams) { return (int) Math.round(carbs * grams / 100); }
    public int getFat(int grams) { return (int) Math.round(fat * grams / 100); }
}
