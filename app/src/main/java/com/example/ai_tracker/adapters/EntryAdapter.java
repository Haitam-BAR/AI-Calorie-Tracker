/*
 * Projet : AI Calorie Tracker
 * Fichier : EntryAdapter.java
 * Description : Lignes du journal.
 * Responsable : Nour Labriki
 */
package com.example.ai_tracker.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.example.ai_tracker.R;
import com.example.ai_tracker.models.FoodEntry;

import java.util.ArrayList;

/** Transforme chaque aliment mangé en une ligne de la ListView (écran Journal). */
public class EntryAdapter extends ArrayAdapter<FoodEntry> {

    private final String[] mealNames;

    public EntryAdapter(Context context, ArrayList<FoodEntry> entries) {
        super(context, R.layout.item_row, entries);
        mealNames = context.getResources().getStringArray(R.array.meals);
    }

    @NonNull
    @Override
    public View getView(int position, View row, @NonNull ViewGroup parent) {
        if (row == null) {
            row = LayoutInflater.from(getContext()).inflate(R.layout.item_row, parent, false);
        }
        FoodEntry entry = getItem(position);

        TextView emoji = row.findViewById(R.id.text_emoji);
        TextView name = row.findViewById(R.id.text_name);
        TextView details = row.findViewById(R.id.text_details);
        TextView calories = row.findViewById(R.id.text_calories);

        emoji.setText(entry.getFood().getEmoji());
        name.setText(entry.getFood().getName());
        details.setText(getContext().getString(R.string.food_details, mealNames[entry.getMeal()], entry.getGrams()));
        calories.setText(getContext().getString(R.string.kcal, entry.getCalories()));
        return row;
    }
}
