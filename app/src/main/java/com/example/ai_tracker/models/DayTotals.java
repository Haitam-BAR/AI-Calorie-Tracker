/*
 * Projet : AI Calorie Tracker
 * Fichier : DayTotals.java
 * Description : Total d'une journée.
 * Responsable : Nour Labriki
 */
package com.example.ai_tracker.models;

/** Le total d'une journée : calories, protéines, glucides et lipides. */
public class DayTotals {

    public int calories = 0;
    public int protein = 0;
    public int carbs = 0;
    public int fat = 0;

    /** Ajoute un aliment mangé au total. */
    public void add(FoodEntry entry) {
        calories += entry.getCalories();
        protein += entry.getProtein();
        carbs += entry.getCarbs();
        fat += entry.getFat();
    }

    /** L'objectif est atteint si on a mangé entre 85 % et 105 % des calories prévues. */
    public boolean isGoalReached(int goal) {
        return calories >= goal * 0.85 && calories <= goal * 1.05;
    }
}
