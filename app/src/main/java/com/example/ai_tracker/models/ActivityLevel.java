/*
 * Projet : AI Calorie Tracker
 * Fichier : ActivityLevel.java
 * Description : Niveaux d'activité physique et leurs coefficients multiplicateurs.
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
 */
package com.example.ai_tracker.models;

import com.example.ai_tracker.R;

/** Niveau d'activité : coefficient appliqué au métabolisme de base (BMR). */
public enum ActivityLevel {
    SEDENTARY(R.string.activity_sedentary, 1.2),
    LIGHT(R.string.activity_light, 1.375),
    MODERATE(R.string.activity_moderate, 1.55),
    ACTIVE(R.string.activity_active, 1.725),
    VERY_ACTIVE(R.string.activity_very_active, 1.9);

    private final int labelRes;
    private final double multiplier;

    ActivityLevel(int labelRes, double multiplier) {
        this.labelRes = labelRes;
        this.multiplier = multiplier;
    }

    public int getLabelRes() { return labelRes; }

    public double getMultiplier() { return multiplier; }
}
