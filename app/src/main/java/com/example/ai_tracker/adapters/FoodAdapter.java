/*
 * Projet : AI Calorie Tracker
 * Fichier : FoodAdapter.java
 * Description : ArrayAdapter affichant les aliments de la base dans la ListView de recherche.
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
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
import com.example.ai_tracker.utils.FormatUtils;

import java.util.List;

/**
 * Adapter personnalisé : chaque ligne affiche l'emoji, le nom, la portion de
 * référence, les macronutriments et les calories de cette portion.
 * Utilise le patron ViewHolder pour recycler les vues.
 */
public class FoodAdapter extends ArrayAdapter<Food> {

    private final LayoutInflater inflater;

    public FoodAdapter(@NonNull Context context, @NonNull List<Food> foods) {
        super(context, R.layout.item_food, foods);
        inflater = LayoutInflater.from(context);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_food, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Food food = getItem(position);
        if (food != null) {
            double g = food.getServingGrams();
            holder.emoji.setText(food.getEmoji());
            holder.name.setText(food.getName());
            holder.serving.setText(getContext().getString(R.string.food_serving,
                    food.getServingLabel(), FormatUtils.number(g)));
            holder.protein.setText(getContext().getString(R.string.macro_p_short, FormatUtils.number(food.proteinFor(g))));
            holder.carbs.setText(getContext().getString(R.string.macro_c_short, FormatUtils.number(food.carbsFor(g))));
            holder.fat.setText(getContext().getString(R.string.macro_f_short, FormatUtils.number(food.fatFor(g))));
            holder.kcal.setText(FormatUtils.kcal(food.caloriesFor(g)));
        }
        return convertView;
    }

    /** Références vers les vues d'une ligne (évite les findViewById répétés). */
    private static class ViewHolder {
        final TextView emoji, name, serving, protein, carbs, fat, kcal;

        ViewHolder(View v) {
            emoji = v.findViewById(R.id.food_emoji);
            name = v.findViewById(R.id.food_name);
            serving = v.findViewById(R.id.food_serving);
            protein = v.findViewById(R.id.food_protein);
            carbs = v.findViewById(R.id.food_carbs);
            fat = v.findViewById(R.id.food_fat);
            kcal = v.findViewById(R.id.food_kcal);
        }
    }
}
