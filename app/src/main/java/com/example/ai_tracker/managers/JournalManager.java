/*
 * Projet : AI Calorie Tracker
 * Fichier : JournalManager.java
 * Description : Sauvegarde du journal en JSON.
 * Responsable : Sassi Soundous
 */
package com.example.ai_tracker.managers;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.ai_tracker.models.DayTotals;
import com.example.ai_tracker.models.FoodEntry;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Enregistre et relit le journal.
 * Les SharedPreferences ne savent pas stocker une liste d'objets :
 * on la transforme donc en un texte JSON, puis on fait l'inverse à la lecture.
 */
public class JournalManager {

    private static final String KEY = "entries";

    // Repas de démonstration : {id aliment, repas, grammes}
    private static final int[][] DEMO = {
            {11, 0, 60}, {1, 1, 150}, {9, 1, 200}, {3, 2, 150}, {16, 2, 250}, {18, 3, 118}, {19, 3, 182}
    };

    private final Context context;
    private final SharedPreferences prefs;

    public JournalManager(Context context) {
        this.context = context;
        prefs = context.getSharedPreferences("food_journal", Context.MODE_PRIVATE);
        if (!prefs.contains(KEY)) {
            reset();   // premier lancement
        }
    }

    // ----- Lecture et écriture en JSON -----

    /** Texte JSON -> liste d'objets. */
    public ArrayList<FoodEntry> getAll() {
        ArrayList<FoodEntry> entries = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(prefs.getString(KEY, "[]"));
            for (int i = 0; i < array.length(); i++) {
                JSONObject json = array.getJSONObject(i);
                entries.add(new FoodEntry(json.getInt("id"), json.getInt("foodId"),
                        json.getString("date"), json.getInt("meal"), json.getInt("grams")));
            }
        } catch (JSONException e) {
            throw new IllegalStateException("Journal illisible", e);
        }
        return entries;
    }

    /** Enregistre sur le téléphone, puis prévient le serveur. */
    private void saveAll(ArrayList<FoodEntry> entries) {
        saveOnPhone(entries);
        new ServerSync(context).dataChanged();
    }

    /** Liste d'objets -> texte JSON. */
    public void saveOnPhone(ArrayList<FoodEntry> entries) {
        JSONArray array = new JSONArray();
        try {
            for (FoodEntry entry : entries) {
                JSONObject json = new JSONObject();
                json.put("id", entry.getId());
                json.put("foodId", entry.getFood().getId());
                json.put("date", entry.getDate());
                json.put("meal", entry.getMeal());
                json.put("grams", entry.getGrams());
                array.put(json);
            }
        } catch (JSONException e) {
            throw new IllegalStateException("Journal non enregistré", e);
        }
        prefs.edit().putString(KEY, array.toString()).apply();
    }

    // ----- Consulter -----

    /** Aliments d'un jour, rangés par repas (petit-déjeuner d'abord). */
    public ArrayList<FoodEntry> getEntries(String date) {
        ArrayList<FoodEntry> result = new ArrayList<>();
        for (FoodEntry entry : getAll()) {
            if (entry.getDate().equals(date)) {
                result.add(entry);
            }
        }
        result.sort((a, b) -> a.getMeal() - b.getMeal());
        return result;
    }

    /** Total des calories et des macronutriments d'un jour. */
    public DayTotals getTotals(String date) {
        DayTotals totals = new DayTotals();
        for (FoodEntry entry : getEntries(date)) {
            totals.add(entry);
        }
        return totals;
    }

    /** Cherche une ligne du journal (null si elle n'existe pas). */
    public FoodEntry getEntry(int id) {
        for (FoodEntry entry : getAll()) {
            if (entry.getId() == id) {
                return entry;
            }
        }
        return null;
    }

    // ----- Modifier : on lit tout, on change la liste, on enregistre tout -----

    public void add(int foodId, String date, int meal, int grams) {
        ArrayList<FoodEntry> entries = getAll();
        entries.add(new FoodEntry(nextId(entries), foodId, date, meal, grams));
        saveAll(entries);
    }

    /** Modifier = supprimer l'ancienne ligne puis ajouter la nouvelle. */
    public void update(int id, int meal, int grams) {
        FoodEntry old = getEntry(id);
        delete(id);
        add(old.getFood().getId(), old.getDate(), meal, grams);
    }

    public void delete(int id) {
        ArrayList<FoodEntry> entries = getAll();
        entries.removeIf(entry -> entry.getId() == id);
        saveAll(entries);
    }

    /** Remplace le journal par 7 jours de démonstration (quantités différentes chaque jour). */
    public void reset() {
        ArrayList<FoodEntry> entries = new ArrayList<>();
        for (int daysAgo = 6; daysAgo >= 0; daysAgo--) {
            String date = LocalDate.now().minusDays(daysAgo).toString();
            for (int[] row : DEMO) {
                if (daysAgo == 0 && row[1] >= 2) continue;   // aujourd'hui : pas encore de dîner ni de snacks
                int grams = row[2] * (8 + daysAgo) / 10;
                entries.add(new FoodEntry(nextId(entries), row[0], date, row[1], grams));
            }
        }
        saveAll(entries);
    }

    /** Nouvel identifiant unique : le plus grand + 1. */
    private int nextId(ArrayList<FoodEntry> entries) {
        int max = 0;
        for (FoodEntry entry : entries) {
            max = Math.max(max, entry.getId());
        }
        return max + 1;
    }
}
