/*
 * Projet : AI Calorie Tracker
 * Fichier : NutritionManager.java
 * Description : Gestionnaire central du journal : ajout, modification, suppression, totaux et persistance.
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
 */
package com.example.ai_tracker.managers;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.ai_tracker.models.DailySummary;
import com.example.ai_tracker.models.EntrySource;
import com.example.ai_tracker.models.Food;
import com.example.ai_tracker.models.FoodEntry;
import com.example.ai_tracker.models.Meal;
import com.example.ai_tracker.models.MealType;
import com.example.ai_tracker.models.NutritionTotals;
import com.example.ai_tracker.utils.Constants;
import com.example.ai_tracker.utils.DateUtils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Source de vérité unique pour les données du journal (patron Singleton).
 *
 * Toutes les activités (Dashboard, Journal, Statistiques...) lisent les données ici :
 * après un ajout / une modification / une suppression, chaque écran se rafraîchit
 * (onResume) et affiche des totaux recalculés.
 *
 * Persistance locale : les entrées sont sérialisées en JSON dans SharedPreferences.
 */
public final class NutritionManager {

    private static final String K_ENTRIES = "entries";
    private static final String K_NEXT_ID = "next_id";
    private static final String K_SEEDED = "seeded";

    private static NutritionManager instance;

    private final SharedPreferences prefs;
    private final ArrayList<FoodEntry> entries = new ArrayList<>();
    private long nextId = 1;

    private NutritionManager(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(Constants.PREFS_JOURNAL, Context.MODE_PRIVATE);
        load();
        if (!prefs.getBoolean(K_SEEDED, false)) {
            seedDemoData();
        }
    }

    public static synchronized NutritionManager getInstance(Context context) {
        if (instance == null) instance = new NutritionManager(context);
        return instance;
    }

    // =====================================================================
    //  Lecture
    // =====================================================================

    /** Entrées d'une journée, dans l'ordre d'ajout. */
    public List<FoodEntry> getEntries(String dateKey) {
        ArrayList<FoodEntry> result = new ArrayList<>();
        for (FoodEntry e : entries) {
            if (e.getDateKey().equals(dateKey)) result.add(e);
        }
        return result;
    }

    /** Les quatre repas d'une journée (toujours dans l'ordre Breakfast → Snacks). */
    public List<Meal> getMeals(String dateKey) {
        ArrayList<Meal> meals = new ArrayList<>();
        for (MealType type : MealType.values()) meals.add(new Meal(type));
        for (FoodEntry e : getEntries(dateKey)) {
            meals.get(e.getMealType().ordinal()).addEntry(e);
        }
        return meals;
    }

    public NutritionTotals getTotals(String dateKey) {
        NutritionTotals totals = new NutritionTotals();
        for (FoodEntry e : entries) {
            if (e.getDateKey().equals(dateKey)) totals.add(e.getNutrition());
        }
        return totals;
    }

    public FoodEntry getEntry(long id) {
        for (FoodEntry e : entries) {
            if (e.getId() == id) return e;
        }
        return null;
    }

    /** Résumés des N derniers jours (le plus ancien en premier, aujourd'hui en dernier). */
    public List<DailySummary> getLastDays(int days, int calorieGoal) {
        ArrayList<DailySummary> list = new ArrayList<>();
        for (int i = days - 1; i >= 0; i--) {
            String key = DateUtils.offsetFromToday(-i);
            list.add(new DailySummary(key, getTotals(key), getEntries(key).size(), calorieGoal));
        }
        return list;
    }

    public int getTotalEntryCount() {
        return entries.size();
    }

    // =====================================================================
    //  Écriture (chaque modification est immédiatement persistée)
    // =====================================================================

    public FoodEntry addEntry(Food food, double grams, MealType meal, String dateKey, EntrySource source) {
        FoodEntry entry = new FoodEntry(nextId++, food, dateKey, meal, grams, source, System.currentTimeMillis());
        entries.add(entry);
        save();
        return entry;
    }

    public boolean updateEntry(long id, double grams, MealType meal) {
        FoodEntry entry = getEntry(id);
        if (entry == null) return false;
        entry.setGrams(grams);
        entry.setMealType(meal);
        save();
        return true;
    }

    public boolean deleteEntry(long id) {
        FoodEntry entry = getEntry(id);
        if (entry == null) return false;
        entries.remove(entry);
        save();
        return true;
    }

    /** Copie une entrée vers une autre date (même repas, même quantité). */
    public FoodEntry duplicateEntry(long id, String targetDateKey) {
        FoodEntry src = getEntry(id);
        if (src == null) return null;
        return addEntry(src.getFood(), src.getGrams(), src.getMealType(), targetDateKey, src.getSource());
    }

    /** Efface tout et recharge les données de démonstration. */
    public void resetDemoData() {
        entries.clear();
        nextId = 1;
        seedDemoData();
    }

    // =====================================================================
    //  Données de démonstration (déterministes, relatives à la date du jour)
    // =====================================================================

    /**
     * Six jours complets dans le passé et une journée en cours.
     * Format de chaque ligne : {décalage en jours, id aliment, repas, grammes}.
     */
    private static final Object[][] DEMO_PLAN = {
            // J-6 : journée équilibrée
            {-6, 11, MealType.BREAKFAST, 50}, {-6, 18, MealType.BREAKFAST, 118}, {-6, 31, MealType.BREAKFAST, 200},
            {-6, 1, MealType.LUNCH, 150}, {-6, 9, MealType.LUNCH, 200}, {-6, 25, MealType.LUNCH, 150},
            {-6, 3, MealType.DINNER, 140}, {-6, 16, MealType.DINNER, 150}, {-6, 26, MealType.DINNER, 150},
            {-6, 39, MealType.SNACKS, 28}, {-6, 30, MealType.SNACKS, 170},
            // J-5 : dépassement (pizza + pâtes)
            {-5, 13, MealType.BREAKFAST, 64}, {-5, 2, MealType.BREAKFAST, 100}, {-5, 23, MealType.BREAKFAST, 100},
            {-5, 45, MealType.BREAKFAST, 240}, {-5, 34, MealType.LUNCH, 214}, {-5, 26, MealType.LUNCH, 150},
            {-5, 12, MealType.DINNER, 250}, {-5, 5, MealType.DINNER, 150},
            {-5, 41, MealType.SNACKS, 20}, {-5, 44, MealType.SNACKS, 250},
            // J-4 : journée légère
            {-4, 30, MealType.BREAKFAST, 170}, {-4, 22, MealType.BREAKFAST, 148}, {-4, 11, MealType.BREAKFAST, 40},
            {-4, 4, MealType.LUNCH, 120}, {-4, 14, MealType.LUNCH, 185}, {-4, 27, MealType.LUNCH, 123},
            {-4, 35, MealType.DINNER, 300}, {-4, 19, MealType.SNACKS, 182}, {-4, 40, MealType.SNACKS, 16},
            // J-3 : objectif atteint
            {-3, 2, MealType.BREAKFAST, 100}, {-3, 13, MealType.BREAKFAST, 64}, {-3, 20, MealType.BREAKFAST, 131},
            {-3, 46, MealType.BREAKFAST, 200}, {-3, 7, MealType.LUNCH, 200}, {-3, 9, MealType.LUNCH, 158},
            {-3, 26, MealType.LUNCH, 150}, {-3, 8, MealType.DINNER, 150}, {-3, 17, MealType.DINNER, 200},
            {-3, 28, MealType.DINNER, 61}, {-3, 24, MealType.SNACKS, 24}, {-3, 39, MealType.SNACKS, 28},
            {-3, 42, MealType.SNACKS, 60},
            // J-2 : objectif atteint
            {-2, 11, MealType.BREAKFAST, 50}, {-2, 31, MealType.BREAKFAST, 250}, {-2, 21, MealType.BREAKFAST, 152},
            {-2, 37, MealType.LUNCH, 180}, {-2, 38, MealType.LUNCH, 250}, {-2, 6, MealType.DINNER, 150},
            {-2, 15, MealType.DINNER, 250}, {-2, 29, MealType.DINNER, 60}, {-2, 43, MealType.SNACKS, 60},
            {-2, 28, MealType.SNACKS, 61}, {-2, 45, MealType.SNACKS, 240},
            // J-1 : dépassement (burger)
            {-1, 33, MealType.BREAKFAST, 113}, {-1, 18, MealType.BREAKFAST, 118}, {-1, 13, MealType.BREAKFAST, 32},
            {-1, 36, MealType.LUNCH, 220}, {-1, 44, MealType.LUNCH, 250}, {-1, 3, MealType.DINNER, 140},
            {-1, 14, MealType.DINNER, 185}, {-1, 25, MealType.DINNER, 156}, {-1, 41, MealType.SNACKS, 40},
            {-1, 47, MealType.SNACKS, 300},
            // Aujourd'hui : petit-déjeuner, déjeuner et collation (dîner à venir)
            {0, 11, MealType.BREAKFAST, 50}, {0, 30, MealType.BREAKFAST, 170}, {0, 22, MealType.BREAKFAST, 74},
            {0, 45, MealType.BREAKFAST, 240}, {0, 1, MealType.LUNCH, 150}, {0, 10, MealType.LUNCH, 195},
            {0, 23, MealType.LUNCH, 50}, {0, 26, MealType.LUNCH, 150}, {0, 19, MealType.SNACKS, 182},
    };

    private void seedDemoData() {
        long now = System.currentTimeMillis();
        for (Object[] row : DEMO_PLAN) {
            Food food = FoodDatabase.getById((Integer) row[1]);
            if (food == null) continue;
            String key = DateUtils.offsetFromToday((Integer) row[0]);
            entries.add(new FoodEntry(nextId++, food, key, (MealType) row[2],
                    (Integer) row[3], EntrySource.MANUAL, now));
        }
        prefs.edit().putBoolean(K_SEEDED, true).apply();
        save();
    }

    // =====================================================================
    //  Persistance JSON
    // =====================================================================

    private void save() {
        JSONArray array = new JSONArray();
        try {
            for (FoodEntry e : entries) {
                JSONObject o = new JSONObject();
                o.put("id", e.getId());
                o.put("food", e.getFood().getId());
                o.put("date", e.getDateKey());
                o.put("meal", e.getMealType().name());
                o.put("grams", e.getGrams());
                o.put("source", e.getSource().name());
                o.put("created", e.getCreatedAt());
                array.put(o);
            }
        } catch (JSONException ignored) {
            // put() n'échoue que pour des nombres invalides (NaN) : impossible ici
        }
        prefs.edit()
                .putString(K_ENTRIES, array.toString())
                .putLong(K_NEXT_ID, nextId)
                .apply();
    }

    private void load() {
        entries.clear();
        nextId = prefs.getLong(K_NEXT_ID, 1);
        String json = prefs.getString(K_ENTRIES, null);
        if (json == null) return;
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject o = array.getJSONObject(i);
                Food food = FoodDatabase.getById(o.getInt("food"));
                if (food == null) continue;
                EntrySource source;
                try {
                    source = EntrySource.valueOf(o.optString("source", "MANUAL"));
                } catch (IllegalArgumentException ex) {
                    source = EntrySource.MANUAL;
                }
                FoodEntry entry = new FoodEntry(o.getLong("id"), food, o.getString("date"),
                        MealType.fromName(o.getString("meal"), MealType.SNACKS),
                        o.getDouble("grams"), source, o.optLong("created", 0));
                entries.add(entry);
                nextId = Math.max(nextId, entry.getId() + 1);
            }
        } catch (JSONException e) {
            entries.clear();
        }
    }
}
