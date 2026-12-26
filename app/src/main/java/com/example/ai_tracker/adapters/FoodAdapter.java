/*
 * Projet : AI Calorie Tracker
 * Fichier : FoodAdapter.java
 * Description : Lignes de la liste des aliments.
 * Responsable : Maha Elhouta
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
import com.example.ai_tracker.models.Food;

import java.util.ArrayList;

/** Transforme chaque aliment en une ligne de la ListView (écran Add Food). */
public class FoodAdapter extends ArrayAdapter<Food> {

    public FoodAdapter(Context context, ArrayList<Food> foods) {
        super(context, R.layout.item_row, foods);
    }

    /** Appelée par la ListView pour chaque ligne visible. */
    @NonNull
    @Override
    public View getView(int position, View row, @NonNull ViewGroup parent) {
        if (row == null) {   // sinon on réutilise une ancienne ligne
            row = LayoutInflater.from(getContext()).inflate(R.layout.item_row, parent, false);
        }
        Food food = getItem(position);
        int grams = food.getServingGrams();

        TextView emoji = row.findViewById(R.id.text_emoji);
        TextView name = row.findViewById(R.id.text_name);
        TextView details = row.findViewById(R.id.text_details);
        TextView calories = row.findViewById(R.id.text_calories);

        emoji.setText(food.getEmoji());
        name.setText(food.getName());
        details.setText(getContext().getString(R.string.food_details, food.getCategory(), grams));
        calories.setText(getContext().getString(R.string.kcal, food.getCalories(grams)));
        return row;
    }
}
