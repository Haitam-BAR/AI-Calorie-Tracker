/*
 * Projet : AI Calorie Tracker
 * Fichier : FoodEntry.java
 * Description : Un aliment mangé (jour, repas, quantité).
 * Responsable : Sassi Soundous
 */
package com.example.ai_tracker.models;

import com.example.ai_tracker.managers.FoodDatabase;

import java.time.LocalTime;

/** Un aliment mangé : quel aliment, quel jour, quel repas et quelle quantité. */
public class FoodEntry {

    private final int id;
    private final int foodId;
    private final String date;   // format "2026-12-26"
    private final int meal;      // 0 = petit-déjeuner, 1 = déjeuner, 2 = dîner, 3 = snacks
    private final int grams;

    public FoodEntry(int id, int foodId, String date, int meal, int grams) {
        this.id = id;
        this.foodId = foodId;
        this.date = date;
        this.meal = meal;
        this.grams = grams;
    }

    public int getId() { return id; }
    public String getDate() { return date; }
    public int getMeal() { return meal; }
    public int getGrams() { return grams; }
    public Food getFood() { return FoodDatabase.getById(foodId); }

    public int getCalories() { return getFood().getCalories(grams); }
    public int getProtein() { return getFood().getProtein(grams); }
    public int getCarbs() { return getFood().getCarbs(grams); }
    public int getFat() { return getFood().getFat(grams); }

    /** Repas proposé selon l'heure actuelle. */
    public static int getMealForNow() {
        int hour = LocalTime.now().getHour();
        if (hour < 11) return 0;
        if (hour < 15) return 1;
        if (hour < 18) return 3;
        return 2;
    }
}
