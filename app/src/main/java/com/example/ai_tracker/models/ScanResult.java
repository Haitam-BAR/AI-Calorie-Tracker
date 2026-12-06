/*
 * Projet : AI Calorie Tracker
 * Fichier : ScanResult.java
 * Description : Résultat d'une analyse du scanner (aliment estimé, portion, indice de confiance).
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
 */
package com.example.ai_tracker.models;

/**
 * Résultat retourné par un FoodRecognizer.
 * Les valeurs nutritionnelles sont toujours calculées à partir de la base
 * d'aliments (jamais aléatoires).
 */
public class ScanResult {

    private final Food food;
    private final double estimatedGrams;
    private final int confidence;   // en pourcentage
    private final boolean simulated;

    public ScanResult(Food food, double estimatedGrams, int confidence, boolean simulated) {
        this.food = food;
        this.estimatedGrams = estimatedGrams;
        this.confidence = confidence;
        this.simulated = simulated;
    }

    public NutritionTotals getNutrition() { return food.nutritionFor(estimatedGrams); }

    public Food getFood() { return food; }

    public double getEstimatedGrams() { return estimatedGrams; }

    public int getConfidence() { return confidence; }

    public boolean isSimulated() { return simulated; }
}
