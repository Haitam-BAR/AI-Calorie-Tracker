/*
 * Projet : AI Calorie Tracker
 * Fichier : GoalType.java
 * Description : Objectif personnel de l'utilisateur (perte, maintien ou prise de poids).
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
 */
package com.example.ai_tracker.models;

import com.example.ai_tracker.R;

/**
 * Objectif personnel. calorieAdjustment est appliqué à la dépense énergétique
 * totale (TDEE) pour obtenir l'objectif calorique recommandé.
 */
public enum GoalType {
    WEIGHT_LOSS(R.string.goal_weight_loss, -500, 2.0),
    MAINTAIN(R.string.goal_maintain, 0, 1.6),
    WEIGHT_GAIN(R.string.goal_weight_gain, 300, 1.8);

    private final int labelRes;
    private final int calorieAdjustment;
    private final double proteinPerKg;

    GoalType(int labelRes, int calorieAdjustment, double proteinPerKg) {
        this.labelRes = labelRes;
        this.calorieAdjustment = calorieAdjustment;
        this.proteinPerKg = proteinPerKg;
    }

    public int getLabelRes() { return labelRes; }

    public int getCalorieAdjustment() { return calorieAdjustment; }

    public double getProteinPerKg() { return proteinPerKg; }
}
