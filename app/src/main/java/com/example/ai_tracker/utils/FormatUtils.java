/*
 * Projet : AI Calorie Tracker
 * Fichier : FormatUtils.java
 * Description : Formatage homogène des calories, grammes et pourcentages.
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
 */
package com.example.ai_tracker.utils;

import java.text.NumberFormat;
import java.util.Locale;

/** Formatage des nombres affichés dans l'interface. */
public final class FormatUtils {

    private FormatUtils() { }

    /** 1245.6 → "1,246" */
    public static String kcal(double value) {
        NumberFormat nf = NumberFormat.getIntegerInstance(Locale.US);
        return nf.format(Math.round(value));
    }

    /** 4.25 → "4.3", 46.0 → "46" (une décimale seulement pour les petites valeurs). */
    public static String number(double value) {
        if (Math.abs(value) >= 10 || Math.abs(value - Math.round(value)) < 0.05) {
            return String.valueOf(Math.round(value));
        }
        return String.format(Locale.US, "%.1f", value);
    }

    /** 46.0 → "46 g" */
    public static String grams(double value) {
        return number(value) + " g";
    }

    /** Pour les champs de saisie (EditText) : pas de séparateur de milliers. */
    public static String plain(double value) {
        if (Math.abs(value - Math.round(value)) < 0.001) return String.valueOf(Math.round(value));
        return String.format(Locale.US, "%.1f", value);
    }

    /** Lecture tolérante d'un nombre saisi ("1,5" accepté). */
    public static double parse(String text, double fallback) {
        if (text == null) return fallback;
        String clean = text.trim().replace(',', '.');
        if (clean.isEmpty()) return fallback;
        try {
            return Double.parseDouble(clean);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
