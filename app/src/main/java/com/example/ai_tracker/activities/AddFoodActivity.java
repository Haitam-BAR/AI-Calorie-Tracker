/*
 * Projet : AI Calorie Tracker
 * Fichier : AddFoodActivity.java
 * Description : Recherche et sélection d'un aliment (recherche, catégories, tri, ListView).
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
 */
package com.example.ai_tracker.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.PopupMenu;

import com.example.ai_tracker.R;
import com.example.ai_tracker.adapters.FoodAdapter;
import com.example.ai_tracker.managers.FoodDatabase;
import com.example.ai_tracker.models.Food;
import com.example.ai_tracker.models.FoodCategory;
import com.example.ai_tracker.models.MealType;
import com.example.ai_tracker.utils.Constants;
import com.example.ai_tracker.utils.DateUtils;
import com.example.ai_tracker.utils.UiUtils;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;

/**
 * Écran de recherche. Le repas et la date ciblés sont reçus par Intent
 * (getStringExtra) puis transmis à FoodDetailActivity (putExtra).
 */
public class AddFoodActivity extends BaseActivity {

    private static final String STATE_CATEGORY = "state_category";
    private static final String STATE_SORT = "state_sort";

    private static final int SORT_NAME = 0;
    private static final int SORT_CALORIES = 1;
    private static final int SORT_PROTEIN = 2;

    private MealType mealType;
    private String dateKey;
    private FoodCategory selectedCategory;   // null = toutes
    private int sortMode = SORT_NAME;

    private EditText editSearch;
    private TextView textResults;
    private ViewGroup chipGroup;
    private FoodAdapter adapter;
    private final ArrayList<Food> displayed = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_food);
        setupScreen(R.string.title_add_food, false);

        // Données reçues par Intent
        Intent intent = getIntent();
        mealType = MealType.fromName(intent.getStringExtra(Constants.EXTRA_MEAL_TYPE),
                MealType.suggestForHour(Calendar.getInstance().get(Calendar.HOUR_OF_DAY)));
        dateKey = intent.getStringExtra(Constants.EXTRA_DATE);
        if (dateKey == null) dateKey = DateUtils.todayKey();

        if (savedInstanceState != null) {
            String cat = savedInstanceState.getString(STATE_CATEGORY);
            selectedCategory = cat == null ? null : FoodCategory.valueOf(cat);
            sortMode = savedInstanceState.getInt(STATE_SORT, SORT_NAME);
        }

        editSearch = findViewById(R.id.edit_search);
        textResults = findViewById(R.id.text_results);
        chipGroup = findViewById(R.id.chip_group);

        TextView context = findViewById(R.id.text_context);
        String dayLabel = DateUtils.isToday(dateKey) ? getString(R.string.today) : DateUtils.formatShort(dateKey);
        context.setText(getString(R.string.adding_to, getString(mealType.getLabelRes()), dayLabel));

        ListView list = findViewById(R.id.list_foods);
        adapter = new FoodAdapter(this, displayed);
        list.setAdapter(adapter);
        list.setEmptyView(findViewById(R.id.empty_search));
        list.setOnItemClickListener((parent, view, position, id) -> openDetail(adapter.getItem(position)));

        if (savedInstanceState == null) {
            String query = intent.getStringExtra(Constants.EXTRA_QUERY);
            if (query != null) editSearch.setText(query);
        }

        setupSearch();
        setupChips();
        findViewById(R.id.button_sort).setOnClickListener(this::showSortMenu);
        applyFilters();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_CATEGORY, selectedCategory == null ? null : selectedCategory.name());
        outState.putInt(STATE_SORT, sortMode);
    }

    @Override
    protected int getSelectedNavId() {
        return R.id.nav_add;
    }

    private void setupSearch() {
        editSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });
        editSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                UiUtils.hideKeyboard(this);
                return true;
            }
            return false;
        });
    }

    /** Puces de catégories déclarées en XML ; le tag contient le nom de la catégorie. */
    private void setupChips() {
        for (int i = 0; i < chipGroup.getChildCount(); i++) {
            View chip = chipGroup.getChildAt(i);
            String tag = (String) chip.getTag();
            FoodCategory category = "ALL".equals(tag) ? null : FoodCategory.valueOf(tag);
            chip.setSelected(category == selectedCategory);
            chip.setOnClickListener(v -> {
                selectedCategory = category;
                for (int j = 0; j < chipGroup.getChildCount(); j++) {
                    chipGroup.getChildAt(j).setSelected(chipGroup.getChildAt(j) == v);
                }
                applyFilters();
            });
        }
    }

    /** PopupMenu de tri associé au bouton à droite de la recherche. */
    private void showSortMenu(View anchor) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenuInflater().inflate(R.menu.popup_sort, popup.getMenu());
        int checkedId = sortMode == SORT_CALORIES ? R.id.sort_calories
                : sortMode == SORT_PROTEIN ? R.id.sort_protein : R.id.sort_name;
        popup.getMenu().findItem(checkedId).setChecked(true);
        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.sort_calories) sortMode = SORT_CALORIES;
            else if (id == R.id.sort_protein) sortMode = SORT_PROTEIN;
            else sortMode = SORT_NAME;
            applyFilters();
            return true;
        });
        popup.show();
    }

    /** Recherche + catégorie + tri, puis mise à jour de l'ArrayAdapter. */
    private void applyFilters() {
        ArrayList<Food> result = FoodDatabase.search(editSearch.getText().toString(), selectedCategory);
        Comparator<Food> comparator;
        if (sortMode == SORT_CALORIES) {
            comparator = (a, b) -> Double.compare(a.getCaloriesPer100g(), b.getCaloriesPer100g());
        } else if (sortMode == SORT_PROTEIN) {
            comparator = (a, b) -> Double.compare(b.getProteinPer100g(), a.getProteinPer100g());
        } else {
            comparator = (a, b) -> a.getName().compareToIgnoreCase(b.getName());
        }
        Collections.sort(result, comparator);

        adapter.clear();
        adapter.addAll(result);
        adapter.notifyDataSetChanged();
        textResults.setText(getString(R.string.results_count, result.size()));
    }

    /** Ouvre l'écran de détail : transmission de l'aliment, du repas et de la date. */
    private void openDetail(Food food) {
        if (food == null) return;
        Intent intent = new Intent(this, FoodDetailActivity.class);
        intent.putExtra(Constants.EXTRA_FOOD_ID, food.getId());
        intent.putExtra(Constants.EXTRA_MEAL_TYPE, mealType.name());
        intent.putExtra(Constants.EXTRA_DATE, dateKey);
        startActivity(intent);
    }
}
