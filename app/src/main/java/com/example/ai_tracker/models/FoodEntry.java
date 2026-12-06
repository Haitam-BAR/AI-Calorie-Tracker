/*
 * Projet : AI Calorie Tracker
 * Fichier : FoodEntry.java
 * Description : Entrée du journal : un aliment, une quantité, un repas et une date.
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
 */
package com.example.ai_tracker.models;

/**
 * Aliment consommé et enregistré dans le journal.
 * La date est stockée sous forme de clé "yyyy-MM-dd" pour simplifier
 * le regroupement par jour et la persistance.
 */
public class FoodEntry {

    private final long id;
    private final Food food;
    private final String dateKey;
    private MealType mealType;
    private double grams;
    private final EntrySource source;
    private final long createdAt;

    public FoodEntry(long id, Food food, String dateKey, MealType mealType,
                     double grams, EntrySource source, long createdAt) {
        this.id = id;
        this.food = food;
        this.dateKey = dateKey;
        this.mealType = mealType;
        this.grams = grams;
        this.source = source;
        this.createdAt = createdAt;
    }

    /** Valeurs nutritionnelles calculées à partir de la quantité réelle. */
    public NutritionTotals getNutrition() {
        return food.nutritionFor(grams);
    }

    public double getCalories() { return food.caloriesFor(grams); }

    public long getId() { return id; }

    public Food getFood() { return food; }

    public String getDateKey() { return dateKey; }

    public MealType getMealType() { return mealType; }

    public void setMealType(MealType mealType) { this.mealType = mealType; }

    public double getGrams() { return grams; }

    public void setGrams(double grams) { this.grams = grams; }

    public EntrySource getSource() { return source; }

    public long getCreatedAt() { return createdAt; }
}
