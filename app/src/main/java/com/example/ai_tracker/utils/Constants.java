/*
 * Projet : AI Calorie Tracker
 * Fichier : Constants.java
 * Description : Clés des extras d'Intent, des SharedPreferences et constantes globales.
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
 */
package com.example.ai_tracker.utils;

/** Constantes partagées : clés d'Intent (putExtra / getStringExtra) et de préférences. */
public final class Constants {

    private Constants() { }

    // ---- Clés des extras d'Intent ----
    public static final String EXTRA_DATE = "com.example.ai_tracker.EXTRA_DATE";
    public static final String EXTRA_MEAL_TYPE = "com.example.ai_tracker.EXTRA_MEAL_TYPE";
    public static final String EXTRA_FOOD_ID = "com.example.ai_tracker.EXTRA_FOOD_ID";
    public static final String EXTRA_ENTRY_ID = "com.example.ai_tracker.EXTRA_ENTRY_ID";
    public static final String EXTRA_QUERY = "com.example.ai_tracker.EXTRA_QUERY";
    public static final String EXTRA_OPEN_SCREEN = "com.example.ai_tracker.EXTRA_OPEN_SCREEN";
    public static final String EXTRA_HIGHLIGHT_ENTRY = "com.example.ai_tracker.EXTRA_HIGHLIGHT_ENTRY";

    /** Valeur de EXTRA_OPEN_SCREEN : ouvrir le journal après un ajout. */
    public static final String SCREEN_JOURNAL = "journal";
    /** Valeur de EXTRA_OPEN_SCREEN : ouvrir le profil directement sur les préférences. */
    public static final String SCREEN_SETTINGS = "settings";

    // ---- SharedPreferences ----
    public static final String PREFS_PROFILE = "ai_calorie_tracker_profile";
    public static final String PREFS_JOURNAL = "ai_calorie_tracker_journal";

    // ---- Notifications ----
    public static final String REMINDER_CHANNEL_ID = "meal_reminders";
    public static final int REMINDER_NOTIFICATION_ID = 1001;
    public static final int REMINDER_REQUEST_CODE = 2001;
}
