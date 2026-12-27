/*
 * Projet : AI Calorie Tracker
 * Fichier : UserProfile.java
 * Description : Profil enregistré et calcul de l'objectif.
 * Responsable : Nour Labriki
 */
package com.example.ai_tracker.models;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.ai_tracker.managers.ServerSync;

/** Le profil de l'utilisateur, enregistré dans les SharedPreferences (clé -> valeur). */
public class UserProfile {

    // Calories à ajouter selon l'objectif : 0 = perdre, 1 = garder, 2 = prendre du poids
    private static final int[] GOAL_CALORIES = {-500, 0, 300};
    // Coefficient selon l'activité : de 0 = sédentaire à 3 = très actif
    private static final double[] ACTIVITY_FACTORS = {1.2, 1.375, 1.55, 1.725};

    private final Context context;
    private final SharedPreferences prefs;

    public String name;
    public int age;
    public boolean female;
    public int height;
    public int weight;
    public int activity;
    public int goal;
    public int calorieGoal;
    public boolean reminderOn;
    public int reminderHour;
    public int reminderMinute;

    /** Lit le profil. La 2e valeur de chaque get... est utilisée au premier lancement. */
    public UserProfile(Context context) {
        this.context = context;
        prefs = context.getSharedPreferences("profile", Context.MODE_PRIVATE);
        load();
    }

    private void load() {
        name = prefs.getString("name", "Sara");
        age = prefs.getInt("age", 22);
        female = prefs.getBoolean("female", true);
        height = prefs.getInt("height", 165);
        weight = prefs.getInt("weight", 68);
        activity = prefs.getInt("activity", 2);
        goal = prefs.getInt("goal", 0);
        calorieGoal = prefs.getInt("calorieGoal", 1730);
        reminderOn = prefs.getBoolean("reminderOn", false);
        reminderHour = prefs.getInt("reminderHour", 12);
        reminderMinute = prefs.getInt("reminderMinute", 30);
    }

    /** Enregistre sur le téléphone, puis prévient le serveur. */
    public void save() {
        saveOnPhone();
        new ServerSync(context).dataChanged();   // partie de Soundous : envoi au serveur
    }

    public void saveOnPhone() {
        prefs.edit()
                .putString("name", name)
                .putInt("age", age)
                .putBoolean("female", female)
                .putInt("height", height)
                .putInt("weight", weight)
                .putInt("activity", activity)
                .putInt("goal", goal)
                .putInt("calorieGoal", calorieGoal)
                .putBoolean("reminderOn", reminderOn)
                .putInt("reminderHour", reminderHour)
                .putInt("reminderMinute", reminderMinute)
                .apply();
    }

    /** Efface tout : les valeurs de départ sont reprises. */
    public void reset() {
        prefs.edit().clear().apply();
        load();
        new ServerSync(context).dataChanged();   // partie de Soundous : envoi au serveur
    }

    /** Calories conseillées par jour : formule de Mifflin-St Jeor x activité + objectif. */
    public static int calculateCalories(boolean female, int weight, int height,
                                        int age, int activity, int goal) {
        double base = 10 * weight + 6.25 * height - 5 * age + (female ? -161 : 5);
        double calories = base * ACTIVITY_FACTORS[activity] + GOAL_CALORIES[goal];
        int rounded = (int) Math.round(calories / 10) * 10;   // arrondi à la dizaine
        return Math.max(1200, rounded);                       // jamais moins de 1200 kcal
    }

    // Répartition : 30 % protéines, 45 % glucides, 25 % lipides.
    // 1 g de protéines ou de glucides = 4 kcal, 1 g de lipides = 9 kcal.
    public int getProteinGoal() { return (int) Math.round(calorieGoal * 0.30 / 4); }
    public int getCarbsGoal() { return (int) Math.round(calorieGoal * 0.45 / 4); }
    public int getFatGoal() { return (int) Math.round(calorieGoal * 0.25 / 9); }
}
