/*
 * Projet : AI Calorie Tracker
 * Fichier : DailySummary.java
 * Description : Résumé nutritionnel d'une journée, utilisé par les statistiques.
 * Responsable(s) :
 *   - [NOM ET PRÉNOM ÉTUDIANT 1]
 *   - [NOM ET PRÉNOM ÉTUDIANT 2]
 */
package com.example.ai_tracker.models;

/** Totaux d'une journée et indicateur d'atteinte de l'objectif. */
public class DailySummary {

    private final String dateKey;
    private final NutritionTotals totals;
    private final int entryCount;
    private final int calorieGoal;

    public DailySummary(String dateKey, NutritionTotals totals, int entryCount, int calorieGoal) {
        this.dateKey = dateKey;
        this.totals = totals;
        this.entryCount = entryCount;
        this.calorieGoal = calorieGoal;
    }

    public String getDateKey() { return dateKey; }

    public NutritionTotals getTotals() { return totals; }

    public int getEntryCount() { return entryCount; }

    public int getCalorieGoal() { return calorieGoal; }

    public boolean hasData() { return entryCount > 0; }
}
