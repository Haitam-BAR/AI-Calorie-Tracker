/*
 * Projet : AI Calorie Tracker
 * Fichier : Meal.java
 * Description : Repas d'une journée : un type de repas et la liste de ses aliments.
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
 */
package com.example.ai_tracker.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Regroupe les entrées d'un même repas (ex : tous les aliments du déjeuner)
 * et calcule leurs totaux.
 */
public class Meal {

    private final MealType type;
    private final ArrayList<FoodEntry> entries = new ArrayList<>();

    public Meal(MealType type) {
        this.type = type;
    }

    public void addEntry(FoodEntry entry) {
        entries.add(entry);
    }

    public MealType getType() { return type; }

    public List<FoodEntry> getEntries() { return entries; }

    public boolean isEmpty() { return entries.isEmpty(); }

    public NutritionTotals getTotals() {
        NutritionTotals totals = new NutritionTotals();
        for (FoodEntry entry : entries) {
            totals.add(entry.getNutrition());
        }
        return totals;
    }

    /** Résumé court des aliments, ex : "Oatmeal, Banana +2". */
    public String getFoodNamesPreview(int max) {
        StringBuilder sb = new StringBuilder();
        int shown = Math.min(max, entries.size());
        for (int i = 0; i < shown; i++) {
            if (i > 0) sb.append(", ");
            sb.append(entries.get(i).getFood().getName());
        }
        if (entries.size() > max) {
            sb.append(" +").append(entries.size() - max);
        }
        return sb.toString();
    }
}
