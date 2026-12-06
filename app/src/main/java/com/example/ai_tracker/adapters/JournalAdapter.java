/*
 * Projet : AI Calorie Tracker
 * Fichier : JournalAdapter.java
 * Description : ArrayAdapter multi-types du journal (en-têtes de repas, aliments, états vides).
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
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.example.ai_tracker.R;
import com.example.ai_tracker.models.EntrySource;
import com.example.ai_tracker.models.FoodEntry;
import com.example.ai_tracker.models.Meal;
import com.example.ai_tracker.models.MealType;
import com.example.ai_tracker.models.NutritionTotals;
import com.example.ai_tracker.utils.FormatUtils;
import com.example.ai_tracker.utils.UiUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Une seule ListView affiche les quatre repas : chaque repas est rendu comme une
 * "carte" composée d'une ligne d'en-tête, de ses aliments et d'un bas arrondi.
 * L'adapter gère donc plusieurs types de lignes (getViewTypeCount).
 */
public class JournalAdapter extends ArrayAdapter<JournalAdapter.Row> {

    public static final int TYPE_HEADER = 0;
    public static final int TYPE_FOOD = 1;
    public static final int TYPE_EMPTY_MEAL = 2;
    public static final int TYPE_EMPTY_DAY = 3;

    /** Actions déclenchées depuis une ligne, gérées par JournalActivity. */
    public interface Listener {
        void onAddToMeal(MealType mealType);

        void onEntryClick(FoodEntry entry);

        void onEntryMore(View anchor, FoodEntry entry);
    }

    /** Élément de la liste. */
    public static class Row {
        final int type;
        final Meal meal;
        final FoodEntry entry;
        final boolean first;
        final boolean last;

        private Row(int type, Meal meal, FoodEntry entry, boolean first, boolean last) {
            this.type = type;
            this.meal = meal;
            this.entry = entry;
            this.first = first;
            this.last = last;
        }

        public FoodEntry getEntry() { return entry; }
    }

    private final LayoutInflater inflater;
    private final Listener listener;
    private final int groupSpacing;

    public JournalAdapter(@NonNull Context context, @NonNull List<Row> rows, Listener listener) {
        super(context, 0, rows);
        this.inflater = LayoutInflater.from(context);
        this.listener = listener;
        this.groupSpacing = UiUtils.dp(context, 14);
    }

    /** Transforme les repas d'une journée en lignes affichables. */
    public static ArrayList<Row> buildRows(List<Meal> meals) {
        ArrayList<Row> rows = new ArrayList<>();
        boolean dayEmpty = true;
        for (Meal m : meals) if (!m.isEmpty()) dayEmpty = false;
        if (dayEmpty) rows.add(new Row(TYPE_EMPTY_DAY, null, null, true, true));

        for (Meal meal : meals) {
            rows.add(new Row(TYPE_HEADER, meal, null, true, false));
            List<FoodEntry> entries = meal.getEntries();
            if (entries.isEmpty()) {
                rows.add(new Row(TYPE_EMPTY_MEAL, meal, null, false, true));
            } else {
                for (int i = 0; i < entries.size(); i++) {
                    rows.add(new Row(TYPE_FOOD, meal, entries.get(i), i == 0, i == entries.size() - 1));
                }
            }
        }
        return rows;
    }

    @Override
    public int getViewTypeCount() {
        return 4;
    }

    @Override
    public int getItemViewType(int position) {
        Row row = getItem(position);
        return row == null ? TYPE_HEADER : row.type;
    }

    /** Seules les lignes d'aliments sont cliquables dans leur ensemble. */
    @Override
    public boolean isEnabled(int position) {
        return getItemViewType(position) == TYPE_FOOD;
    }

    @Override
    public boolean areAllItemsEnabled() {
        return false;
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        Row row = getItem(position);
        switch (getItemViewType(position)) {
            case TYPE_EMPTY_DAY:
                return emptyDayView(convertView, parent);
            case TYPE_EMPTY_MEAL:
                return emptyMealView(convertView, parent);
            case TYPE_FOOD:
                return foodView(row, convertView, parent);
            case TYPE_HEADER:
            default:
                return headerView(row, convertView, parent);
        }
    }

    // ---------------------------------------------------------------------

    private View headerView(Row row, View convertView, ViewGroup parent) {
        View v = convertView != null ? convertView
                : inflater.inflate(R.layout.item_journal_header, parent, false);
        MealType type = row.meal.getType();
        NutritionTotals totals = row.meal.getTotals();
        int count = row.meal.getEntries().size();

        UiUtils.tintBackground(v.findViewById(R.id.header_icon_bg), type.getSoftColorRes());
        ((ImageView) v.findViewById(R.id.header_icon)).setImageResource(type.getIconRes());
        ((TextView) v.findViewById(R.id.header_name)).setText(type.getLabelRes());

        String details;
        if (count == 0) {
            details = getContext().getString(R.string.meal_empty_hint);
        } else {
            String items = count == 1 ? getContext().getString(R.string.meal_item_count_one)
                    : getContext().getString(R.string.meal_items_count, count);
            details = getContext().getString(R.string.meal_header_details, items, FormatUtils.grams(totals.getProtein()));
        }
        ((TextView) v.findViewById(R.id.header_details)).setText(details);
        ((TextView) v.findViewById(R.id.header_kcal)).setText(
                getContext().getString(R.string.kcal_unit_value, FormatUtils.kcal(totals.getCalories())));

        ImageButton add = v.findViewById(R.id.header_add);
        add.setContentDescription(getContext().getString(R.string.add_to_meal,
                getContext().getString(type.getLabelRes())));
        add.setOnClickListener(b -> listener.onAddToMeal(type));
        return v;
    }

    private View foodView(Row row, View convertView, ViewGroup parent) {
        View v = convertView != null ? convertView
                : inflater.inflate(R.layout.item_journal_food, parent, false);
        FoodEntry e = row.entry;
        NutritionTotals n = e.getNutrition();

        ((TextView) v.findViewById(R.id.food_emoji)).setText(e.getFood().getEmoji());
        ((TextView) v.findViewById(R.id.food_name)).setText(e.getFood().getName());
        ((TextView) v.findViewById(R.id.food_details)).setText(getContext().getString(
                R.string.entry_details, FormatUtils.grams(e.getGrams()),
                FormatUtils.number(n.getProtein()), FormatUtils.number(n.getCarbs()),
                FormatUtils.number(n.getFat())));
        ((TextView) v.findViewById(R.id.food_kcal)).setText(FormatUtils.kcal(n.getCalories()));
        v.findViewById(R.id.food_badge).setVisibility(
                e.getSource() == EntrySource.SCANNER ? View.VISIBLE : View.GONE);

        // Forme de la "carte" : séparateur et coins arrondis en bas pour le dernier élément
        v.findViewById(R.id.food_divider).setVisibility(row.first ? View.INVISIBLE : View.VISIBLE);
        v.findViewById(R.id.food_container).setBackgroundResource(
                row.last ? R.drawable.bg_group_bottom : R.drawable.bg_group_middle);
        v.setPadding(v.getPaddingLeft(), 0, v.getPaddingRight(), row.last ? groupSpacing : 0);

        v.findViewById(R.id.food_row).setOnClickListener(b -> listener.onEntryClick(e));
        v.findViewById(R.id.food_row).setOnLongClickListener(b -> {
            listener.onEntryMore(v.findViewById(R.id.food_more), e);
            return true;
        });
        v.findViewById(R.id.food_more).setOnClickListener(b -> listener.onEntryMore(b, e));
        return v;
    }

    private View emptyMealView(View convertView, ViewGroup parent) {
        View v = convertView != null ? convertView
                : inflater.inflate(R.layout.item_journal_empty_meal, parent, false);
        v.setPadding(v.getPaddingLeft(), 0, v.getPaddingRight(), groupSpacing);
        return v;
    }

    private View emptyDayView(View convertView, ViewGroup parent) {
        View v = convertView != null ? convertView
                : inflater.inflate(R.layout.item_journal_empty_day, parent, false);
        v.findViewById(R.id.button_empty_add).setOnClickListener(b -> listener.onAddToMeal(null));
        return v;
    }
}
