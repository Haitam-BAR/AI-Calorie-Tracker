/*
 * Projet : AI Calorie Tracker
 * Fichier : FoodCategory.java
 * Description : Catégories alimentaires utilisées pour filtrer la base d'aliments.
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
 */
package com.example.ai_tracker.models;

import com.example.ai_tracker.R;

/**
 * Catégorie d'un aliment. Chaque catégorie possède un libellé (strings.xml)
 * et un emoji servant d'icône dans les filtres de la page Add Food.
 */
public enum FoodCategory {
    PROTEIN(R.string.category_protein, "🍗"),
    GRAINS(R.string.category_grains, "🌾"),
    FRUITS(R.string.category_fruits, "🍎"),
    VEGETABLES(R.string.category_vegetables, "🥦"),
    DAIRY(R.string.category_dairy, "🥛"),
    MEALS(R.string.category_meals, "🍲"),
    SNACKS(R.string.category_snacks, "🥜"),
    DRINKS(R.string.category_drinks, "🧃");

    private final int labelRes;
    private final String emoji;

    FoodCategory(int labelRes, String emoji) {
        this.labelRes = labelRes;
        this.emoji = emoji;
    }

    public int getLabelRes() { return labelRes; }

    public String getEmoji() { return emoji; }
}
